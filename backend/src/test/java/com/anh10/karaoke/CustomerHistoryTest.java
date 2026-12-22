package com.anh10.karaoke;

import com.anh10.karaoke.config.DataSeeder;
import com.anh10.karaoke.entity.KhachHang;
import com.anh10.karaoke.entity.PhieuDatPhong;
import com.anh10.karaoke.entity.PhongHat;
import com.anh10.karaoke.repository.KhachHangRepository;
import com.anh10.karaoke.repository.MasterRepositories.PhongHatRepository;
import com.anh10.karaoke.repository.PhieuDatPhongRepository;
import com.anh10.karaoke.repository.ThongBaoRepository;
import com.anh10.karaoke.service.NhanVienDatPhongService;
import org.junit.jupiter.api.BeforeEach;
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
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.hamcrest.Matchers.hasItem;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class CustomerHistoryTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private DataSeeder dataSeeder;

    @Autowired
    private PhieuDatPhongRepository phieuDatPhongRepository;

    @Autowired
    private PhongHatRepository phongHatRepository;

    @Autowired
    private KhachHangRepository khachHangRepository;

    @Autowired
    private ThongBaoRepository thongBaoRepository;

    private final Pattern tokenPattern = Pattern.compile("\"token\":\"([^\"]+)\"");

    @BeforeEach
    void setUp() {
        dataSeeder.seed();
        phieuDatPhongRepository.deleteAll();
        thongBaoRepository.deleteAll();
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

    private PhieuDatPhong taoPhieu(String maPhieu, String maKH, String maPhong,
                                   String trangThai, String gioBatDau, String gioKetThuc) {
        PhongHat phong = phongHatRepository.findById(maPhong).orElseThrow();
        KhachHang khach = khachHangRepository.findById(maKH).orElseThrow();
        PhieuDatPhong p = new PhieuDatPhong();
        p.setMaPhieuDat(maPhieu);
        p.setNgayLap(LocalDateTime.now());
        p.setKenhDat("Online");
        p.setTrangThai(trangThai);
        p.setNgayHat(LocalDate.now().plusDays(3));
        p.setGioBatDau(LocalTime.parse(gioBatDau));
        p.setGioKetThuc(LocalTime.parse(gioKetThuc));
        p.setSoNguoi(8);
        p.setTienCoc(BigDecimal.ZERO);
        p.setXacNhanQua("SMS");
        p.setGhiChu(null);
        p.setPhongHat(phong);
        p.setKhachHang(khach);
        p.setNhanVienXacNhan(null);
        return phieuDatPhongRepository.save(p);
    }

    @Test
    void khachXemDungDuLieuCuaMinhKhongLanPhieuKhachKhac() throws Exception {
        taoPhieu("DP-9001", "TV-0345", "P03", "Chờ xác nhận", "19:00", "21:00");
        taoPhieu("DP-9002", "TV-0102", "P04", "Chờ xác nhận", "19:00", "21:00");
        taoPhieu("DP-9003", "TV-0345", "P03", "Đã nhận phòng", "17:00", "19:00");

        String token = login("0988123456", "CUSTOMER");

        MvcResult res = mockMvc.perform(get("/api/khach/ho-so-giao-dich")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.maKH").value("TV-0345"))
                .andExpect(jsonPath("$.tenHang").value("Vàng"))
                .andExpect(jsonPath("$.phanTramUuDai").value(10))
                .andExpect(jsonPath("$.diemTichLuy").value(185))
                .andExpect(jsonPath("$.phienDangHatList[*].maPhienCode", hasItem("P05-8421")))
                .andExpect(jsonPath("$.lichSuDatPhong.length()").value(2))
                .andExpect(jsonPath("$.lichSuDatPhong[*].maKH", hasItem("TV-0345")))
                .andExpect(jsonPath("$.lichSuGoiDichVu[*].maPhieuGoi", hasItem("DV-0008")))
                .andReturn();

        String body = res.getResponse().getContentAsString();
        assertFalse(body.contains("TV-0102"), "Không được lẫn dữ liệu khách khác");
        assertFalse(body.contains("DP-9002"), "Không được lẫn phiếu khách khác");
    }

    @Test
    void khachHuyPhieuChoXacNhanThanhCong() throws Exception {
        taoPhieu("DP-9011", "TV-0345", "P03", "Chờ xác nhận", "19:00", "21:00");
        String token = login("0988123456", "CUSTOMER");

        mockMvc.perform(patch("/api/khach/dat-phong/DP-9011/huy")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.maPhieuDat").value("DP-9011"))
                .andExpect(jsonPath("$.trangThai").value("Đã hủy"));

        PhieuDatPhong phieu = phieuDatPhongRepository.findById("DP-9011").orElseThrow();
        assertEquals("Đã hủy", phieu.getTrangThai());
        assertTrue(phieu.getGhiChu() != null && phieu.getGhiChu().contains("Khách tự hủy"));

        long thongBao = thongBaoRepository.findAll().stream()
                .filter(tb -> NhanVienDatPhongService.SU_KIEN_KET_QUA_DAT_PHONG.equals(tb.getLoaiSuKien()))
                .filter(tb -> "DP-9011".equals(tb.getMaThamChieu()))
                .count();
        assertEquals(2, thongBao, "Phải báo cho 2 tài khoản Nhân viên đang hoạt động");
    }

    @Test
    void khachKhongHuyDuocPhieuDaNhanPhongHoacPhieuNguoiKhac() throws Exception {
        taoPhieu("DP-9021", "TV-0345", "P03", "Đã nhận phòng", "17:00", "19:00");
        taoPhieu("DP-9022", "TV-0102", "P04", "Chờ xác nhận", "19:00", "21:00");
        String token = login("0988123456", "CUSTOMER");

        // Phiếu đã nhận phòng -> chặn 400
        mockMvc.perform(patch("/api/khach/dat-phong/DP-9021/huy")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isBadRequest());
        assertEquals("Đã nhận phòng",
                phieuDatPhongRepository.findById("DP-9021").orElseThrow().getTrangThai());

        // Phiếu của khách khác -> chặn 403
        mockMvc.perform(patch("/api/khach/dat-phong/DP-9022/huy")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
        assertEquals("Chờ xác nhận",
                phieuDatPhongRepository.findById("DP-9022").orElseThrow().getTrangThai());
    }

    @Test
    void nhanVienGoiHoSoKhachBiChan403() throws Exception {
        String token = login("nhanvien", "INTERNAL");
        mockMvc.perform(get("/api/khach/ho-so-giao-dich")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }
}
