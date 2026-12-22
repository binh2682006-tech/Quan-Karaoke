package com.anh10.karaoke;

import com.anh10.karaoke.repository.KhachHangRepository;
import com.anh10.karaoke.repository.TaiKhoanRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class CustomerRegisterTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private KhachHangRepository khachHangRepository;

    @Autowired
    private TaiKhoanRepository taiKhoanRepository;

    private String body(String phone, String name, String email, String password) {
        return "{\"soDienThoai\":\"" + phone + "\",\"hoTen\":\"" + name
                + "\",\"email\":\"" + email + "\",\"matKhau\":\"" + password + "\"}";
    }

    @Test
    void dangKySdtMoiSinhMaTvVaTraToken() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body("0905111222", "Nguyễn Văn Test", "test@gmail.com", "123456")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.role").value("KHACH_HANG"))
                .andExpect(jsonPath("$.maKH").value(org.hamcrest.Matchers.matchesPattern("TV-\\d{4}")))
                .andExpect(jsonPath("$.hoTen").value("Nguyễn Văn Test"))
                .andExpect(jsonPath("$.hangThanhVien").value("Thường"))
                .andExpect(jsonPath("$.diemTichLuy").value(0))
                .andExpect(jsonPath("$.defaultHome").value("/"));

        assertTrue(khachHangRepository.existsBySoDienThoai("0905111222"));
        assertTrue(taiKhoanRepository.existsByTenDangNhap("0905111222"));
    }

    @Test
    void dangKyTrungSdtDaCoTaiKhoanBiChan400() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body("0988123456", "Mai Giang Đông Gun", "", "123456")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    @Test
    void khachVangLaiDaCoHoSoDuocKeThuaDiemTichLuyCu() throws Exception {
        // TV-0254 Phạm Quốc Bảo (Bạc, 74 điểm) có hồ sơ KHACHHANG nhưng chưa có TAIKHOAN
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body("0977444333", "Tên Khác", "", "123456")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.maKH").value("TV-0254"))
                .andExpect(jsonPath("$.hoTen").value("Phạm Quốc Bảo"))
                .andExpect(jsonPath("$.hangThanhVien").value("Bạc"))
                .andExpect(jsonPath("$.diemTichLuy").value(74));
    }

    @Test
    void dangKySdtSaiDinhDangHoacMatKhauNganBiChan400() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body("12345", "Khách Lỗi", "", "123456")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.soDienThoai").isNotEmpty());

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body("0909123456", "Khách Lỗi", "", "123")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.matKhau").isNotEmpty());
    }
}
