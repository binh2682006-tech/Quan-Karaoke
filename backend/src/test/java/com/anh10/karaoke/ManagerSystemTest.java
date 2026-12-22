package com.anh10.karaoke;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ManagerSystemTest {

    @Autowired
    private MockMvc mockMvc;

    private String login(String user, String pass) throws Exception {
        String body = "{\"username\":\"" + user + "\",\"password\":\"" + pass + "\",\"portal\":\"INTERNAL\"}";
        MvcResult r = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk()).andReturn();
        Matcher m = Pattern.compile("\"token\":\"([^\"]+)\"").matcher(r.getResponse().getContentAsString());
        m.find();
        return m.group(1);
    }

    @Test
    void khoaTaiKhoanThuHoiPhienTucThiVaCapNhatThamSo() throws Exception {
        String qlToken = login("quanly", "123456");
        String nv2Token = login("nhanvien2", "123456");

        // Không được tự khóa chính mình (TK01)
        mockMvc.perform(patch("/api/quan-ly/tai-khoan/TK01/khoa-mo")
                        .header("Authorization", "Bearer " + qlToken))
                .andExpect(status().isBadRequest());

        // Tạo trùng tên đăng nhập (RB01) -> 400
        mockMvc.perform(post("/api/quan-ly/tai-khoan")
                        .header("Authorization", "Bearer " + qlToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"maNV\":\"NV99\",\"hoTen\":\"Trùng\",\"tenDangNhap\":\"nhanvien\",\"matKhau\":\"123456\",\"vaiTro\":\"NHAN_VIEN\"}"))
                .andExpect(status().isBadRequest());

        // Khóa nhanvien2 (TK03) -> token đang sống của nhanvien2 lập tức bị 401
        mockMvc.perform(patch("/api/quan-ly/tai-khoan/TK03/khoa-mo")
                        .header("Authorization", "Bearer " + qlToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.trangThai").value("Đã khóa"));

        mockMvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + nv2Token))
                .andExpect(status().isUnauthorized());

        // Cập nhật TS10 và kiểm tra nhật ký ghi lại
        mockMvc.perform(put("/api/quan-ly/tham-so")
                        .header("Authorization", "Bearer " + qlToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"maTS\":\"TS10\",\"giaTri\":8}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.giaTri").value(8));

        mockMvc.perform(get("/api/quan-ly/nhat-ky")
                        .header("Authorization", "Bearer " + qlToken)
                        .param("hanhDong", "CAP_NHAT_THAM_SO"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].maDoiTuong").value("TS10"));
    }
}
