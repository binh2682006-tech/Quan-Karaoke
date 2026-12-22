package com.anh10.karaoke;

import com.anh10.karaoke.repository.PhieuDatPhongRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.hamcrest.Matchers.hasItem;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class StaffBookingGridTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PhieuDatPhongRepository phieuDatPhongRepository;

    private final Pattern tokenPattern = Pattern.compile("\"token\":\"([^\"]+)\"");

    private final LocalDate ngayHat = LocalDate.now().plusDays(5);

    @BeforeEach
    void cleanUp() {
        phieuDatPhongRepository.deleteAll();
    }

    private String login(String username, String portal) throws Exception {
        String body = "{\"username\":\"" + username + "\",\"password\":\"123456\",\"portal\":\"" + portal + "\"}";
        MvcResult res = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andReturn();
        Matcher m = tokenPattern.matcher(res.getResponse().getContentAsString());
        assertTrue(m.find(), "Không lấy được token cho " + username);
        return m.group(1);
    }

    private String staffBookingBody(String maPhong, String tienCoc) {
        return "{\"maPhong\":\"" + maPhong + "\",\"ngayHat\":\"" + ngayHat + "\""
                + ",\"gioBatDau\":\"19:30\",\"gioKetThuc\":\"22:00\",\"soNguoi\":10"
                + ",\"soDienThoai\":\"0988123456\",\"hoTenKhach\":\"Mai Giang Đông Gun\""
                + ",\"tienCoc\":" + tienCoc + ",\"xacNhanQua\":\"SMS\",\"ghiChu\":\"Khách quen\"}";
    }

    @Test
    void luoi10PhongTraDuPhongVoiL02MaintVaPhongTrungGioConflict() throws Exception {
        String token = login("nhanvien", "INTERNAL");

        // Nhân viên lập phiếu P03 khung 19:30-22:00 (Đã xác nhận)
        mockMvc.perform(post("/api/nhan-vien/dat-phong")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(staffBookingBody("P03", "150000")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.maPhieuDat").value(org.hamcrest.Matchers.matchesPattern("DP-\\d{4}")))
                .andExpect(jsonPath("$.kenhDat").value("Tại quầy"))
                .andExpect(jsonPath("$.trangThai").value("Đã xác nhận"))
                .andExpect(jsonPath("$.maNhanVienXacNhan").value("NV02"))
                .andExpect(jsonPath("$.maKH").value("TV-0345"));

        mockMvc.perform(get("/api/nhan-vien/dat-phong/luoi-trang-thai")
                        .header("Authorization", "Bearer " + token)
                        .param("ngayHat", ngayHat.toString())
                        .param("gioBatDau", "19:30")
                        .param("gioKetThuc", "22:00")
                        .param("soNguoi", "6"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(10))
                .andExpect(jsonPath("$[?(@.maPhong=='L02')].maMau", hasItem("MAINT")))
                .andExpect(jsonPath("$[?(@.maPhong=='P03')].maMau", hasItem("CONFLICT")))
                .andExpect(jsonPath("$[?(@.maPhong=='P03')].lyDoChiTiet", hasItem(org.hamcrest.Matchers.containsString("DP-"))))
                .andExpect(jsonPath("$[?(@.maPhong=='P01')].khaDung", hasItem(true)))
                .andExpect(jsonPath("$[?(@.maPhong=='P01')].maMau", hasItem("AVAIL")));
    }

    @Test
    void nhanVienLapPhieuVoiTienCocAmBiChan400() throws Exception {
        String token = login("nhanvien", "INTERNAL");

        mockMvc.perform(post("/api/nhan-vien/dat-phong")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(staffBookingBody("P01", "-50000")))
                .andExpect(status().isBadRequest());

        assertEquals(0, phieuDatPhongRepository.count());
    }

    @Test
    void quanLyGoiApiDatPhongVaTraCuuBiChan403() throws Exception {
        String token = login("quanly", "INTERNAL");

        mockMvc.perform(post("/api/nhan-vien/dat-phong")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(staffBookingBody("P01", "150000")))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/nhan-vien/dat-phong/luoi-trang-thai")
                        .header("Authorization", "Bearer " + token)
                        .param("ngayHat", ngayHat.toString())
                        .param("gioBatDau", "19:30")
                        .param("gioKetThuc", "22:00")
                        .param("soNguoi", "6"))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/nhan-vien/khach-hang/tra-cuu")
                        .header("Authorization", "Bearer " + token)
                        .param("sdt", "0988123456"))
                .andExpect(status().isForbidden());

        assertEquals(0, phieuDatPhongRepository.count());
    }

    @Test
    void nhanVienTraCuuKhachThanhVienTheoSoDienThoai() throws Exception {
        String token = login("nhanvien", "INTERNAL");

        mockMvc.perform(get("/api/nhan-vien/khach-hang/tra-cuu")
                        .header("Authorization", "Bearer " + token)
                        .param("sdt", "0988123456"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.maKH").value("TV-0345"))
                .andExpect(jsonPath("$.hoTen").value("Mai Giang Đông Gun"))
                .andExpect(jsonPath("$.tenHang").value("Vàng"))
                .andExpect(jsonPath("$.phanTramUuDai").value(10))
                .andExpect(jsonPath("$.diemTichLuy").value(185));
    }
}
