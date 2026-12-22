package com.anh10.karaoke;

import com.anh10.karaoke.repository.TaiKhoanRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AuthFlowTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TaiKhoanRepository taiKhoanRepository;

    private final Pattern tokenPattern = Pattern.compile("\"token\":\"([^\"]+)\"");

    private String loginBody(String username, String password, String portal) {
        return "{\"username\":\"" + username + "\",\"password\":\"" + password
                + "\",\"portal\":\"" + portal + "\"}";
    }

    @Test
    void dangNhapDungTraTokenVaAnMatKhauHash() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody("quanly", "123456", "INTERNAL")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.role").value("QUAN_LY"))
                .andExpect(jsonPath("$.hoTen").value("Nguyễn Xuân Huy"))
                .andExpect(jsonPath("$.defaultHome").value("/quan-ly-khieu-nai"))
                .andReturn();

        String body = result.getResponse().getContentAsString();
        assertFalse(body.contains("matKhauHash"), "Response không được chứa matKhauHash");
        assertFalse(body.contains("$2a$"), "Response không được chứa chuỗi băm BCrypt");
        assertTrue(taiKhoanRepository.findByTenDangNhap("quanly").orElseThrow()
                .getMatKhauHash().startsWith("$2"));
    }

    @Test
    void taiKhoanDaKhoaDangNhapBiChan403() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody("nhanvien3", "123456", "INTERNAL")))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    @Test
    void khachHangDangNhapCongNoiBoBiTuChoi400() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody("0988123456", "123456", "INTERNAL")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody("quanly", "123456", "CUSTOMER")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void saiMatKhauTra401() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody("quanly", "sai-mat-khau", "INTERNAL")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void goiMeThieuTokenTra401() throws Exception {
        mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    void dangNhapMeLogoutRoiMeTra401() throws Exception {
        MvcResult loginRes = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody("nhanvien", "123456", "INTERNAL")))
                .andExpect(status().isOk())
                .andReturn();

        String body = loginRes.getResponse().getContentAsString();
        Matcher matcher = tokenPattern.matcher(body);
        assertTrue(matcher.find(), "Không tìm thấy token trong phản hồi");
        String token = matcher.group(1);
        assertNotNull(token);

        mockMvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("nhanvien"))
                .andExpect(jsonPath("$.role").value("NHAN_VIEN"));

        mockMvc.perform(post("/api/auth/logout").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void khachHangDangNhapCongKhachNhanThongTinHangVaDiem() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginBody("0988123456", "123456", "CUSTOMER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("KHACH_HANG"))
                .andExpect(jsonPath("$.maKH").value("TV-0345"))
                .andExpect(jsonPath("$.hangThanhVien").value("Vàng"))
                .andExpect(jsonPath("$.diemTichLuy").value(185));

        assertEquals("Mai Giang Đông Gun",
                taiKhoanRepository.findByTenDangNhap("0988123456").orElseThrow().getKhachHang().getHoTen());
    }
}
