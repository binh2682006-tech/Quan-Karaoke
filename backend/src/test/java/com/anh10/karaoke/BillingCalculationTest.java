package com.anh10.karaoke;

import com.anh10.karaoke.config.DataSeeder;
import com.anh10.karaoke.entity.PhienPhong;
import com.anh10.karaoke.entity.PhieuGoiDichVu;
import com.anh10.karaoke.repository.PhienPhongRepository;
import com.anh10.karaoke.repository.PhieuGoiDichVuRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class BillingCalculationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private DataSeeder dataSeeder;

    @Autowired
    private PhieuGoiDichVuRepository phieuGoiDichVuRepository;

    @Autowired
    private PhienPhongRepository phienPhongRepository;

    private final Pattern tokenPattern = Pattern.compile("\"token\":\"([^\"]+)\"");

    private void datLaiPhienP05(LocalTime gioVao, LocalTime gioRaDuKien) {
        phienPhongRepository.findByMaPhienCodeIgnoreCase("P05-8421").ifPresent(p -> {
            p.setDangMo(true);
            p.setNgayVao(LocalDate.now());
            p.setGioVao(gioVao);
            p.setGioRaDuKien(gioRaDuKien);
            phienPhongRepository.save(p);
        });
    }

    @BeforeEach
    void setUp() {
        dataSeeder.seed();
        datLaiPhienP05(LocalTime.of(18, 30), LocalTime.of(21, 0));
        // Đơn DV-0008 của P05 phải ở trạng thái Chờ xác nhận để hóa đơn chuẩn chỉ gồm DV-0004 (125.000đ)
        phieuGoiDichVuRepository.findById("DV-0008").ifPresent(p -> {
            if (!"Chờ xác nhận".equals(p.getTrangThai())) {
                p.setTrangThai("Chờ xác nhận");
                p.setNhanVienXacNhan(null);
                phieuGoiDichVuRepository.save(p);
            }
        });
    }

    private String login(String username, String portal) throws Exception {
        String body = "{\"username\":\"" + username + "\",\"password\":\"123456\",\"portal\":\"" + portal + "\"}";
        MvcResult res = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andReturn();
        Matcher m = tokenPattern.matcher(res.getResponse().getContentAsString());
        assertTrue(m.find(), "Không lấy được token " + username);
        return m.group(1);
    }

    private String body(String maPhong, String gioVao, String gioRa, String maKhungGio, String maUuDai) {
        return "{\"maPhong\":\"" + maPhong + "\",\"gioVao\":\"" + gioVao + "\",\"gioRa\":\"" + gioRa
                + "\",\"maKhungGio\":\"" + maKhungGio + "\",\"maUuDai\":\"" + maUuDai + "\"}";
    }

    @Test
    void caChuanP05KhopBieuMau13VaRb14() throws Exception {
        String token = login("nhanvien", "INTERNAL");

        mockMvc.perform(post("/api/nhan-vien/thanh-toan/tam-tinh")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body("P05", "18:30", "21:00", "GIO_THUONG", "KM00")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.maPhong").value("P05"))
                .andExpect(jsonPath("$.tenKhach").value("Mai Giang Đông Gun"))
                .andExpect(jsonPath("$.hangThanhVien").value("Vàng"))
                .andExpect(jsonPath("$.soGioLamTron").value(2.5))
                .andExpect(jsonPath("$.donGiaGioApDung").value(150000))
                .andExpect(jsonPath("$.tienGioHat").value(375000))
                .andExpect(jsonPath("$.tienDichVu").value(125000))
                .andExpect(jsonPath("$.tamTinh").value(500000))
                .andExpect(jsonPath("$.giamThanhVien").value(50000))
                .andExpect(jsonPath("$.giamKhuyenMai").value(0))
                .andExpect(jsonPath("$.tienCoc").value(150000))
                .andExpect(jsonPath("$.tongThanhToan").value(300000))
                .andExpect(jsonPath("$.diemCongDuKien").value(30));
    }

    @Test
    void lamTronPhutTheoTs01Tu18h30Den19h50Ra1p5Gio() throws Exception {
        String token = login("nhanvien", "INTERNAL");

        mockMvc.perform(post("/api/nhan-vien/thanh-toan/tam-tinh")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body("P05", "18:30", "19:50", "GIO_THUONG", "KM00")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.soGioLamTron").value(1.5))
                .andExpect(jsonPath("$.donGiaGioApDung").value(150000))
                .andExpect(jsonPath("$.tienGioHat").value(225000));
    }

    @Test
    void caQuaNuaDem23h00Den00h30TinhDung1p5Gio() throws Exception {
        String token = login("nhanvien", "INTERNAL");
        datLaiPhienP05(LocalTime.of(23, 0), LocalTime.of(1, 0));
        try {
            mockMvc.perform(get("/api/nhan-vien/thanh-toan/phong-dang-hat")
                            .header("Authorization", "Bearer " + token))
                    .andExpect(status().isOk());
            mockMvc.perform(post("/api/nhan-vien/thanh-toan/tam-tinh")
                            .header("Authorization", "Bearer " + token)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body("P05", "23:00", "00:30", "GIO_THUONG", "KM00")))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.gioVao").value("23:00"))
                    .andExpect(jsonPath("$.gioRa").value("00:30"))
                    .andExpect(jsonPath("$.soGioLamTron").value(1.5))
                    .andExpect(jsonPath("$.tienGioHat").value(225000));
        } finally {
            datLaiPhienP05(LocalTime.of(18, 30), LocalTime.of(21, 0));
        }
    }

    @Test
    void gioRaDungMoc60PhutHopLeVaVuotBiChan400() throws Exception {
        String token = login("nhanvien", "INTERNAL");

        mockMvc.perform(post("/api/nhan-vien/thanh-toan/tam-tinh")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body("P05", "18:30", "22:00", "GIO_THUONG", "KM00")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.gioRa").value("22:00"))
                .andExpect(jsonPath("$.gioRaToiDa").value("22:00"));

        mockMvc.perform(post("/api/nhan-vien/thanh-toan/tam-tinh")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body("P05", "18:30", "22:01", "GIO_THUONG", "KM00")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("vượt quá mức tối đa")));
    }

    @Test
    void suaGioVaoKhiTinhTienBiChan400() throws Exception {
        String token = login("nhanvien", "INTERNAL");

        mockMvc.perform(post("/api/nhan-vien/thanh-toan/tam-tinh")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body("P05", "18:00", "19:50", "GIO_THUONG", "KM00")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("không được chỉnh sửa")));
    }

    @Test
    void phienVangLaiQuaDemGioRaToiDa02h00() throws Exception {
        String token = login("nhanvien", "INTERNAL");
        datLaiPhienP05(LocalTime.of(23, 0), LocalTime.of(1, 0));
        try {
            mockMvc.perform(post("/api/nhan-vien/thanh-toan/tam-tinh")
                            .header("Authorization", "Bearer " + token)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body("P05", "23:00", "02:00", "GIO_THUONG", "KM00")))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.gioRaToiDa").value("02:00"));

            mockMvc.perform(post("/api/nhan-vien/thanh-toan/tam-tinh")
                            .header("Authorization", "Bearer " + token)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body("P05", "23:00", "02:01", "GIO_THUONG", "KM00")))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("vượt quá mức tối đa")));
        } finally {
            datLaiPhienP05(LocalTime.of(18, 30), LocalTime.of(21, 0));
        }
    }

    @Test
    void apDungKhuyenMaiSinhNhatTru50kNghin() throws Exception {
        String token = login("nhanvien", "INTERNAL");

        mockMvc.perform(post("/api/nhan-vien/thanh-toan/tam-tinh")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body("P05", "18:30", "21:00", "GIO_THUONG", "KM-SN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.maUuDai").value("KM-SN"))
                .andExpect(jsonPath("$.giamKhuyenMai").value(50000))
                .andExpect(jsonPath("$.tongUuDai").value(100000))
                .andExpect(jsonPath("$.tongThanhToan").value(250000))
                .andExpect(jsonPath("$.diemCongDuKien").value(25));
    }

    @Test
    void khungGioCaoDiemApDungHeSo1p2() throws Exception {
        String token = login("nhanvien", "INTERNAL");

        mockMvc.perform(post("/api/nhan-vien/thanh-toan/tam-tinh")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body("P05", "18:30", "21:00", "CAO_DIEM", "KM00")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.maKhungGio").value("CAO_DIEM"))
                .andExpect(jsonPath("$.donGiaGioApDung").value(180000))
                .andExpect(jsonPath("$.tienGioHat").value(450000))
                .andExpect(jsonPath("$.tamTinh").value(575000));
    }

    @Test
    void quanLyGoiApiThanhToanBiChan403() throws Exception {
        String token = login("quanly", "INTERNAL");

        mockMvc.perform(get("/api/nhan-vien/thanh-toan/phong-dang-hat")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/nhan-vien/thanh-toan/tam-tinh")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body("P05", "18:30", "21:00", "GIO_THUONG", "KM00")))
                .andExpect(status().isForbidden());
    }
}
