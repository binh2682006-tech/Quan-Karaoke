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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ManagerCatalogTest {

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
    void rb03Rb04Rb08VaChanNhanVien() throws Exception {
        String qlToken = login("quanly", "123456");
        String nvToken = login("nhanvien", "123456");

        // Nhân viên bị chặn 403
        mockMvc.perform(get("/api/quan-ly/phong").header("Authorization", "Bearer " + nvToken))
                .andExpect(status().isForbidden());

        // Trùng mã phòng P05 -> 400
        mockMvc.perform(post("/api/quan-ly/phong")
                        .header("Authorization", "Bearer " + qlToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"maPhong\":\"P05\",\"tenPhong\":\"Phòng trùng\",\"maLoaiPhong\":\"LP_THUONG\",\"sucChua\":10,\"giaTheoGio\":150000}"))
                .andExpect(status().isBadRequest());

        // Sức chứa = 0 (RB03) -> 400
        mockMvc.perform(post("/api/quan-ly/phong")
                        .header("Authorization", "Bearer " + qlToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"maPhong\":\"P99\",\"tenPhong\":\"Phòng 99\",\"maLoaiPhong\":\"LP_THUONG\",\"sucChua\":0,\"giaTheoGio\":150000}"))
                .andExpect(status().isBadRequest());

        // Thêm phòng hợp lệ -> 200
        mockMvc.perform(post("/api/quan-ly/phong")
                        .header("Authorization", "Bearer " + qlToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"maPhong\":\"VIP04\",\"tenPhong\":\"VIP 04\",\"maLoaiPhong\":\"LP_VIP\",\"sucChua\":18,\"giaTheoGio\":320000}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.maPhong").value("VIP04"));

        // Đổi trạng thái dịch vụ DV10
        mockMvc.perform(patch("/api/quan-ly/dich-vu/DV10/trang-thai")
                        .header("Authorization", "Bearer " + qlToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"trangThai\":\"Đang bán\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.trangThai").value("Đang bán"));
    }
}
