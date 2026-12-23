package com.anh10.karaoke;

import com.anh10.karaoke.entity.KhachHang;
import com.anh10.karaoke.entity.PhienPhong;
import com.anh10.karaoke.entity.PhieuDatPhong;
import com.anh10.karaoke.entity.PhongHat;
import com.anh10.karaoke.entity.ThongBao;
import com.anh10.karaoke.repository.KhachHangRepository;
import com.anh10.karaoke.repository.MasterRepositories.PhongHatRepository;
import com.anh10.karaoke.repository.PhienPhongRepository;
import com.anh10.karaoke.repository.PhieuDatPhongRepository;
import com.anh10.karaoke.repository.ThongBaoRepository;
import com.anh10.karaoke.service.ThongBaoService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.hamcrest.Matchers.matchesPattern;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class SoDoPhongTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PhongHatRepository phongHatRepository;

    @Autowired
    private PhienPhongRepository phienPhongRepository;

    @Autowired
    private PhieuDatPhongRepository phieuDatPhongRepository;

    @Autowired
    private KhachHangRepository khachHangRepository;

    @Autowired
    private ThongBaoRepository thongBaoRepository;

    private final Pattern tokenPattern = Pattern.compile("\"token\":\"([^\"]+)\"");

    @AfterEach
    void donDepPhongP03() {
        // Trả P03 về Trống và xóa các phiên phát sinh trong lúc test
        Optional<PhienPhong> phienP03 = phienPhongRepository.findByPhongHat_MaPhongAndDangMoTrue("P03");
        phienP03.ifPresent(phienPhongRepository::delete);
        phongHatRepository.findById("P03").ifPresent(p -> {
            p.setTrangThai("Trống");
            phongHatRepository.save(p);
        });
        for (String maPhieu : List.of("DP-9501", "DP-9502", "DP-9503", "DP-9504")) {
            phieuDatPhongRepository.findById(maPhieu).ifPresent(phieuDatPhongRepository::delete);
        }
        List<ThongBao> thongBaoMoPhong = thongBaoRepository.findAll().stream()
                .filter(tb -> ThongBaoService.PHONG_DANG_HAT.equals(tb.getLoaiSuKien()))
                .toList();
        if (!thongBaoMoPhong.isEmpty()) {
            thongBaoRepository.deleteAll(thongBaoMoPhong);
        }
    }

    private String login(String username, String portal) throws Exception {
        String body = "{\"username\":\"" + username + "\",\"password\":\"123456\",\"portal\":\"" + portal + "\"}";
        MvcResult res = mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andReturn();
        Matcher m = tokenPattern.matcher(res.getResponse().getContentAsString());
        assertTrue(m.find(), "Không lấy được token cho " + username);
        return m.group(1);
    }

    @Test
    void chuyenPhongDangHatSangTrongBiChan400() throws Exception {
        String token = login("nhanvien", "INTERNAL");

        mockMvc.perform(patch("/api/so-do-phong/P05/trang-thai")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"trangThaiMoi\":\"Trống\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("chưa thanh toán")));

        PhongHat p05 = phongHatRepository.findById("P05").orElseThrow();
        assertEquals("Đang hát", p05.getTrangThai());
    }

    @Test
    void chuyenPhongBaoTriThangSangDangHatBiChan400() throws Exception {
        String token = login("nhanvien", "INTERNAL");

        mockMvc.perform(patch("/api/so-do-phong/L02/trang-thai")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"trangThaiMoi\":\"Đang hát\",\"tenKhach\":\"Khách vãng lai\",\"gioVao\":\"19:00\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("Bảo trì")));

        PhongHat l02 = phongHatRepository.findById("L02").orElseThrow();
        assertEquals("Bảo trì", l02.getTrangThai());
        assertTrue(phienPhongRepository.findByPhongHat_MaPhongAndDangMoTrue("L02").isEmpty());
    }

    @Test
    void nhanKhachVaoPhongP03SinhPhienCoMaP03VaDoiTrangThai() throws Exception {
        String token = login("nhanvien", "INTERNAL");

        mockMvc.perform(patch("/api/so-do-phong/P03/trang-thai")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"trangThaiMoi\":\"Đang hát\",\"tenKhach\":\"Khách vãng lai\",\"gioVao\":\"19:00\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.trangThai").value("Đang hát"))
                .andExpect(jsonPath("$.phienHienTai.maPhienCode").value(matchesPattern("P03-\\d{4}")))
                .andExpect(jsonPath("$.phienHienTai.tenKhach").value("Khách vãng lai"));

        PhongHat p03 = phongHatRepository.findById("P03").orElseThrow();
        assertEquals("Đang hát", p03.getTrangThai());

        PhienPhong phien = phienPhongRepository.findByPhongHat_MaPhongAndDangMoTrue("P03").orElseThrow();
        assertTrue(phien.getMaPhienCode().matches("P03-\\d{4}"), "Mã phiên phải có dạng P03-xxxx");
        assertEquals(Boolean.TRUE, phien.getDangMo());
        assertEquals("P03", phien.getPhongHat().getMaPhong());
    }

    @Test
    void nhanPhongTuPhieuDatBaoKhachMaPhienVaGanChuPhong() throws Exception {
        KhachHang khach = khachHangRepository.findById("TV-0345").orElseThrow();
        PhongHat p03 = phongHatRepository.findById("P03").orElseThrow();
        PhieuDatPhong phieu = new PhieuDatPhong();
        phieu.setMaPhieuDat("DP-9501");
        phieu.setNgayLap(LocalDateTime.now());
        phieu.setKenhDat("Online");
        LocalDateTime mocBatDau = LocalDateTime.now().withSecond(0).withNano(0).minusMinutes(10);
        LocalDateTime mocKetThuc = mocBatDau.plusHours(2);
        phieu.setTrangThai("Đã xác nhận");
        phieu.setNgayHat(mocBatDau.toLocalDate());
        phieu.setGioBatDau(mocBatDau.toLocalTime());
        phieu.setGioKetThuc(mocKetThuc.toLocalTime());
        phieu.setSoNguoi(6);
        phieu.setTienCoc(BigDecimal.ZERO);
        phieu.setXacNhanQua("SMS");
        phieu.setPhongHat(p03);
        phieu.setKhachHang(khach);
        phieu.setNhanVienXacNhan(null);
        phieuDatPhongRepository.save(phieu);

        String token = login("nhanvien", "INTERNAL");
        MvcResult res = mockMvc.perform(patch("/api/so-do-phong/P03/trang-thai")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"trangThaiMoi\":\"Đang hát\",\"maPhieuDat\":\"DP-9501\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.trangThai").value("Đang hát"))
                .andExpect(jsonPath("$.phienHienTai.maPhieuDat").value("DP-9501"))
                .andExpect(jsonPath("$.phienHienTai.maKH").value("TV-0345"))
                .andExpect(jsonPath("$.phienHienTai.maPhienCode").value(matchesPattern("P03-\\d{4}")))
                .andReturn();

        String body = res.getResponse().getContentAsString();
        Matcher m = Pattern.compile("\"maPhienCode\":\"([^\"]+)\"").matcher(body);
        assertTrue(m.find(), "Không lấy được mã phiên");
        String maPhienCode = m.group(1);

        assertEquals("Đã nhận phòng",
                phieuDatPhongRepository.findById("DP-9501").orElseThrow().getTrangThai());
        PhienPhong phien = phienPhongRepository
                .findByPhongHat_MaPhongAndDangMoTrue("P03").orElseThrow();
        assertEquals("TV-0345", phien.getKhachHang().getMaKH());
        assertTrue(phien.getNgayVao() != null, "Phiên phải lưu ngày vào thực tế");

        List<ThongBao> choKhach = thongBaoRepository.findAll().stream()
                .filter(tb -> ThongBaoService.PHONG_DANG_HAT.equals(tb.getLoaiSuKien()))
                .filter(tb -> maPhienCode.equals(tb.getMaThamChieu()))
                .toList();
        assertEquals(1, choKhach.size(), "Khách phải nhận 1 thông báo mở phòng");
        assertEquals("TK05", choKhach.get(0).getTaiKhoanNhan().getMaTaiKhoan());
        assertTrue(choKhach.get(0).getNoiDung().contains(maPhienCode),
                "Thông báo phải kèm Mã phiên phòng");
    }

    private void taoPhieuDaXacNhan(String maPhieu, LocalDateTime batDau, LocalDateTime ketThuc) {
        KhachHang khach = khachHangRepository.findById("TV-0345").orElseThrow();
        PhongHat p03 = phongHatRepository.findById("P03").orElseThrow();
        phieuDatPhongRepository.findById(maPhieu).ifPresent(phieuDatPhongRepository::delete);
        PhieuDatPhong phieu = new PhieuDatPhong();
        phieu.setMaPhieuDat(maPhieu);
        phieu.setNgayLap(LocalDateTime.now());
        phieu.setKenhDat("Tại quầy");
        phieu.setTrangThai("Đã xác nhận");
        phieu.setNgayHat(batDau.toLocalDate());
        phieu.setGioBatDau(batDau.toLocalTime());
        phieu.setGioKetThuc(ketThuc.toLocalTime());
        phieu.setSoNguoi(4);
        phieu.setTienCoc(BigDecimal.ZERO);
        phieu.setXacNhanQua("SMS");
        phieu.setPhongHat(p03);
        phieu.setKhachHang(khach);
        phieu.setNhanVienXacNhan(null);
        phieuDatPhongRepository.save(phieu);
    }

    @Test
    void nhanPhongSomHon60PhutBiChan400() throws Exception {
        LocalDateTime batDau = LocalDateTime.now().withSecond(0).withNano(0).plusHours(2);
        taoPhieuDaXacNhan("DP-9502", batDau, batDau.plusHours(2));
        String token = login("nhanvien", "INTERNAL");

        mockMvc.perform(patch("/api/so-do-phong/P03/trang-thai")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"trangThaiMoi\":\"Đang hát\",\"maPhieuDat\":\"DP-9502\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("sớm tối đa 60 phút")));

        assertEquals("Đã xác nhận", phieuDatPhongRepository.findById("DP-9502").orElseThrow().getTrangThai());
        assertTrue(phienPhongRepository.findByPhongHat_MaPhongAndDangMoTrue("P03").isEmpty());
    }

    @Test
    void nhanPhongQuaGioKetThucBiChan400() throws Exception {
        LocalDateTime ketThuc = LocalDateTime.now().withSecond(0).withNano(0).minusHours(1);
        taoPhieuDaXacNhan("DP-9503", ketThuc.minusHours(2), ketThuc);
        String token = login("nhanvien", "INTERNAL");

        mockMvc.perform(patch("/api/so-do-phong/P03/trang-thai")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"trangThaiMoi\":\"Đang hát\",\"maPhieuDat\":\"DP-9503\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("quá giờ nhận phòng")));

        assertTrue(phienPhongRepository.findByPhongHat_MaPhongAndDangMoTrue("P03").isEmpty());
    }

    @Test
    void nhanPhongSomTrong60PhutDuocPhep() throws Exception {
        LocalDateTime batDau = LocalDateTime.now().withSecond(0).withNano(0).plusMinutes(30);
        taoPhieuDaXacNhan("DP-9504", batDau, batDau.plusHours(2));
        String token = login("nhanvien", "INTERNAL");

        mockMvc.perform(patch("/api/so-do-phong/P03/trang-thai")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"trangThaiMoi\":\"Đang hát\",\"maPhieuDat\":\"DP-9504\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.trangThai").value("Đang hát"));

        assertEquals("Đã nhận phòng", phieuDatPhongRepository.findById("DP-9504").orElseThrow().getTrangThai());
    }

    @Test
    void quanLyDuocXemSoDo200NhungCapNhatTrangThaiBiChan403() throws Exception {
        String token = login("quanly", "INTERNAL");

        mockMvc.perform(get("/api/so-do-phong")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tongPhong").value(10))
                .andExpect(jsonPath("$.danhSachPhong.length()").value(10));

        mockMvc.perform(patch("/api/so-do-phong/P02/trang-thai")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"trangThaiMoi\":\"Trống\"}"))
                .andExpect(status().isForbidden());
    }
}
