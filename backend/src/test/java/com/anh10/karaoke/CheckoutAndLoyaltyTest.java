package com.anh10.karaoke;

import com.anh10.karaoke.config.DataSeeder;
import com.anh10.karaoke.entity.ChiTietGoiDichVu;
import com.anh10.karaoke.entity.ChiTietHoaDon;
import com.anh10.karaoke.entity.ChiTietKhieuNai;
import com.anh10.karaoke.entity.DichVu;
import com.anh10.karaoke.entity.HangThanhVien;
import com.anh10.karaoke.entity.HoaDon;
import com.anh10.karaoke.entity.KhachHang;
import com.anh10.karaoke.entity.KhieuNai;
import com.anh10.karaoke.entity.PhienPhong;
import com.anh10.karaoke.entity.PhieuGoiDichVu;
import com.anh10.karaoke.entity.ThanhToan;
import com.anh10.karaoke.repository.ChiTietGoiDichVuRepository;
import com.anh10.karaoke.repository.ChiTietHoaDonRepository;
import com.anh10.karaoke.repository.ChiTietKhieuNaiRepository;
import com.anh10.karaoke.repository.HoaDonRepository;
import com.anh10.karaoke.repository.KhachHangRepository;
import com.anh10.karaoke.repository.KhieuNaiRepository;
import com.anh10.karaoke.repository.MasterRepositories.HangThanhVienRepository;
import com.anh10.karaoke.repository.MasterRepositories.PhongHatRepository;
import com.anh10.karaoke.repository.MasterRepositories.DichVuRepository;
import com.anh10.karaoke.repository.PhienPhongRepository;
import com.anh10.karaoke.repository.PhieuGoiDichVuRepository;
import com.anh10.karaoke.repository.ThanhToanRepository;
import org.junit.jupiter.api.AfterEach;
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
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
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
class CheckoutAndLoyaltyTest {

    private static final List<String> MA_KN_MAU = List.of("KN-0001", "KN-0002", "KN-0003");
    private static final List<String> MA_HD_MAU = List.of(
            "HD-0011", "HD-0012", "HD-0013", "HD-0014",
            "HD-0015", "HD-0016", "HD-0017", "HD-0018");
    private static final Map<String, Integer> TON_KHO_GOC = new LinkedHashMap<>();

    static {
        TON_KHO_GOC.put("DV01", 45);
        TON_KHO_GOC.put("DV02", 24);
        TON_KHO_GOC.put("DV03", 64);
        TON_KHO_GOC.put("DV04", 52);
        TON_KHO_GOC.put("DV05", 18);
        TON_KHO_GOC.put("DV06", 7);
        TON_KHO_GOC.put("DV07", 3);
        TON_KHO_GOC.put("DV08", 12);
        TON_KHO_GOC.put("DV09", 0);
        TON_KHO_GOC.put("DV10", 15);
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private DataSeeder dataSeeder;

    @Autowired
    private KhieuNaiRepository khieuNaiRepository;

    @Autowired
    private ChiTietKhieuNaiRepository chiTietKhieuNaiRepository;

    @Autowired
    private HoaDonRepository hoaDonRepository;

    @Autowired
    private ChiTietHoaDonRepository chiTietHoaDonRepository;

    @Autowired
    private ThanhToanRepository thanhToanRepository;

    @Autowired
    private PhienPhongRepository phienPhongRepository;

    @Autowired
    private PhongHatRepository phongHatRepository;

    @Autowired
    private PhieuGoiDichVuRepository phieuGoiDichVuRepository;

    @Autowired
    private ChiTietGoiDichVuRepository chiTietGoiDichVuRepository;

    @Autowired
    private KhachHangRepository khachHangRepository;

    @Autowired
    private HangThanhVienRepository hangThanhVienRepository;

    @Autowired
    private DichVuRepository dichVuRepository;

    private final Pattern tokenPattern = Pattern.compile("\"token\":\"([^\"]+)\"");

    @BeforeEach
    void setUp() {
        dataSeeder.seed();
        donDuLieuPhatSinh();
        khoiPhucDuLieuGoc();
    }

    @AfterEach
    void tearDown() {
        donDuLieuPhatSinh();
        khoiPhucDuLieuGoc();
    }

    private void donDuLieuPhatSinh() {
        for (KhieuNai kn : new ArrayList<>(khieuNaiRepository.findAll())) {
            if (!MA_KN_MAU.contains(kn.getMaKN())) {
                for (ChiTietKhieuNai ctk : new ArrayList<>(
                        chiTietKhieuNaiRepository.findByKhieuNai_MaKN(kn.getMaKN()))) {
                    chiTietKhieuNaiRepository.delete(ctk);
                }
                khieuNaiRepository.delete(kn);
            }
        }
        for (HoaDon hd : new ArrayList<>(hoaDonRepository.findAll())) {
            if (!MA_HD_MAU.contains(hd.getMaHoaDon())) {
                for (ThanhToan tt : new ArrayList<>(
                        thanhToanRepository.findByHoaDon_MaHoaDon(hd.getMaHoaDon()))) {
                    thanhToanRepository.delete(tt);
                }
                for (ChiTietHoaDon ct : new ArrayList<>(
                        chiTietHoaDonRepository.findByHoaDon_MaHoaDon(hd.getMaHoaDon()))) {
                    chiTietHoaDonRepository.delete(ct);
                }
                hoaDonRepository.delete(hd);
            }
        }
    }

    private void khoiPhucDuLieuGoc() {
        for (Map.Entry<String, Integer> e : TON_KHO_GOC.entrySet()) {
            dichVuRepository.findById(e.getKey()).ifPresent(dv -> {
                dv.setSoLuongTon(e.getValue());
                dichVuRepository.save(dv);
            });
        }

        // Khôi phục khách hàng mẫu
        HangThanhVien vang = hangThanhVienRepository.findById("VANG").orElseThrow();
        HangThanhVien bac = hangThanhVienRepository.findById("BAC").orElseThrow();
        HangThanhVien thuong = hangThanhVienRepository.findById("THUONG").orElseThrow();
        khachHangRepository.findById("TV-0345").ifPresent(kh -> {
            kh.setDiemTichLuy(185);
            kh.setHangThanhVien(vang);
            khachHangRepository.save(kh);
        });
        khachHangRepository.findById("TV-0102").ifPresent(kh -> {
            kh.setDiemTichLuy(92);
            kh.setHangThanhVien(bac);
            khachHangRepository.save(kh);
        });
        khachHangRepository.findById("TV-0088").ifPresent(kh -> {
            kh.setDiemTichLuy(35);
            kh.setHangThanhVien(thuong);
            khachHangRepository.save(kh);
        });

        // Khôi phục phiên & trạng thái phòng mẫu
        phienPhongRepository.findByMaPhienCodeIgnoreCase("P05-8421").ifPresent(p -> {
            p.setDangMo(true);
            p.setNgayVao(LocalDate.now());
            p.setGioVao(LocalTime.of(18, 30));
            p.setGioRaDuKien(LocalTime.of(21, 0));
            p.setTienCoc(new BigDecimal("150000"));
            phienPhongRepository.save(p);
        });
        phienPhongRepository.findByMaPhienCodeIgnoreCase("VIP02-3915").ifPresent(p -> {
            p.setDangMo(true);
            p.setNgayVao(LocalDate.now());
            p.setGioRaDuKien(LocalTime.of(21, 30));
            phienPhongRepository.save(p);
        });
        phienPhongRepository.findByMaPhienCodeIgnoreCase("VIP03-6204").ifPresent(p -> {
            p.setDangMo(true);
            p.setNgayVao(LocalDate.now());
            p.setGioRaDuKien(LocalTime.of(21, 45));
            phienPhongRepository.save(p);
        });
        phongHatRepository.findById("P05").ifPresent(p -> {
            p.setTrangThai("Đang hát");
            phongHatRepository.save(p);
        });
        phongHatRepository.findById("VIP02").ifPresent(p -> {
            p.setTrangThai("Đang hát");
            phongHatRepository.save(p);
        });
        phongHatRepository.findById("VIP03").ifPresent(p -> {
            p.setTrangThai("Đang hát");
            phongHatRepository.save(p);
        });

        // Khôi phục trạng thái phiếu gọi món mẫu
        phieuGoiDichVuRepository.findById("DV-0008").ifPresent(p -> {
            p.setTrangThai("Chờ xác nhận");
            p.setNhanVienXacNhan(null);
            phieuGoiDichVuRepository.save(p);
        });
        phieuGoiDichVuRepository.findById("DV-0004").ifPresent(p -> {
            p.setTrangThai("Đã giao");
            phieuGoiDichVuRepository.save(p);
        });
        phieuGoiDichVuRepository.findById("DV-0005").ifPresent(p -> {
            p.setTrangThai("Đã giao");
            phieuGoiDichVuRepository.save(p);
        });
        phieuGoiDichVuRepository.findById("DV-0006").ifPresent(p -> {
            p.setTrangThai("Đã giao");
            phieuGoiDichVuRepository.save(p);
        });
        for (ChiTietGoiDichVu ct : chiTietGoiDichVuRepository
                .findByPhieuGoiDichVu_MaPhieuGoi("DV-0005")) {
            if (ct.getDichVu() != null) {
                int slGoc = "DV03".equals(ct.getDichVu().getMaDichVu()) ? 6 : 1;
                if (!Integer.valueOf(slGoc).equals(ct.getSoLuong())) {
                    ct.setSoLuong(slGoc);
                    ct.setThanhTien(ct.getDonGia().multiply(BigDecimal.valueOf(slGoc)));
                    chiTietGoiDichVuRepository.save(ct);
                }
            }
        }

        // Khôi phục KN-0003 về Chờ xử lý
        khieuNaiRepository.findById("KN-0003").ifPresent(kn -> {
            kn.setTrangThai("Chờ xử lý");
            kn.setPhanHoiQuanLy(null);
            kn.setThoiGianXuLy(null);
            kn.setQuanLyXuLy(null);
            kn.setGioRaDuyet(null);
            khieuNaiRepository.save(kn);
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

    private String checkoutBody(String maPhong, String gioVao, String gioRa, String phuongThuc) {
        return "{\"maPhong\":\"" + maPhong + "\",\"gioVao\":\"" + gioVao + "\",\"gioRa\":\"" + gioRa
                + "\",\"maKhungGio\":\"GIO_THUONG\",\"maUuDai\":\"KM00\",\"phuongThuc\":\"" + phuongThuc
                + "\",\"maGiaoDich\":\"\"}";
    }

    @Test
    void chotPhongVip02DangCoKhieuNaiChoXuLyBiChan400() throws Exception {
        String token = login("nhanvien", "INTERNAL");

        mockMvc.perform(post("/api/nhan-vien/thanh-toan/hoan-tat")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(checkoutBody("VIP02", "19:00", "21:30", "Tiền mặt")))
                .andExpect(status().isBadRequest());

        assertTrue(phienPhongRepository.findByMaPhienCodeIgnoreCaseAndDangMoTrue("VIP02-3915").isPresent());
        assertEquals("Đang hát", phongHatRepository.findById("VIP02").orElseThrow().getTrangThai());
        assertFalse(hoaDonRepository.existsById("HD-0019"));
    }

    @Test
    void chotPhongP05ThanhCongSinhHd0019CongDiemDongPhienVaGiaiPhongPhong() throws Exception {
        String token = login("nhanvien", "INTERNAL");

        mockMvc.perform(post("/api/nhan-vien/thanh-toan/hoan-tat")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(checkoutBody("P05", "18:30", "21:00", "Chuyển khoản/QR")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.maHoaDon").value("HD-0019"))
                .andExpect(jsonPath("$.maPhong").value("P05"))
                .andExpect(jsonPath("$.tongThanhToan").value(300000))
                .andExpect(jsonPath("$.diemCong").value(30))
                .andExpect(jsonPath("$.hangThanhVienMoi").value("Vàng"))
                .andExpect(jsonPath("$.diemTichLuyMoi").value(215))
                .andExpect(jsonPath("$.trangThai").value("Đã thanh toán"));

        // Điểm khách Vàng TV-0345 tăng đúng +30
        KhachHang kh = khachHangRepository.findById("TV-0345").orElseThrow();
        assertEquals(215, kh.getDiemTichLuy());
        assertEquals("VANG", kh.getHangThanhVien().getMaHang());

        // Mã phiên P05-8421 bị vô hiệu hóa và phòng chuyển sang Đang dọn
        assertTrue(phienPhongRepository
                .findByMaPhienCodeIgnoreCaseAndDangMoTrue("P05-8421").isEmpty());
        assertEquals("Đang dọn", phongHatRepository.findById("P05").orElseThrow().getTrangThai());

        // Phiếu gọi món Đã giao chuyển sang Đã thanh toán
        assertEquals("Đã thanh toán",
                phieuGoiDichVuRepository.findById("DV-0004").orElseThrow().getTrangThai());

        // Phiếu chưa giao (Chờ xác nhận) tự động chuyển Đã hủy kèm ghi chú hệ thống
        PhieuGoiDichVu phieuCho = phieuGoiDichVuRepository.findById("DV-0008").orElseThrow();
        assertEquals("Đã hủy", phieuCho.getTrangThai());
        assertTrue(phieuCho.getGhiChu() != null
                && phieuCho.getGhiChu().contains("Tự động hủy do phòng đã thanh toán kết thúc phiên"));

        // Lưu đủ HOADON / CHITIETHOADON / THANHTOAN
        HoaDon hd = hoaDonRepository.findById("HD-0019").orElseThrow();
        assertEquals(0, new BigDecimal("300000").compareTo(hd.getTongTien()));
        assertEquals(0, new BigDecimal("375000").compareTo(hd.getTienGioHat()));
        assertEquals(0, new BigDecimal("125000").compareTo(hd.getTienDichVu()));
        assertEquals(0, new BigDecimal("50000").compareTo(hd.getTienUuDai()));
        assertEquals(0, new BigDecimal("150000").compareTo(hd.getTienCoc()));
        assertTrue(chiTietHoaDonRepository.findByHoaDon_MaHoaDon("HD-0019").size() >= 4);
        assertNotNull(thanhToanRepository.findByHoaDon_MaHoaDon("HD-0019").stream().findFirst().orElse(null));

        // Lịch sử hóa đơn trả về HD-0019 mới nhất
        mockMvc.perform(get("/api/nhan-vien/hoa-don/lich-su")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].maHoaDon").value("HD-0019"))
                .andExpect(jsonPath("$[0].maPhong").value("P05"))
                .andExpect(jsonPath("$[0].tongThanhToan").value(300000));

        // Xuất PDF hóa đơn thành công
        MvcResult pdfRes = mockMvc.perform(get("/api/nhan-vien/hoa-don/HD-0019/pdf")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn();
        byte[] pdf = pdfRes.getResponse().getContentAsByteArray();
        assertTrue(pdf.length > 500, "File PDF hóa đơn phải có nội dung");
        assertEquals("%PDF", new String(pdf, 0, 4));
    }

    @Test
    void chotThanhToanDungMoc60PhutDuocPhep() throws Exception {
        String token = login("nhanvien", "INTERNAL");

        // Phiên mẫu P05: 18:30 - 21:00 → giờ ra tối đa 22:00
        mockMvc.perform(post("/api/nhan-vien/thanh-toan/hoan-tat")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(checkoutBody("P05", "18:30", "22:00", "Tiền mặt")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.gioRa").value("22:00"))
                .andExpect(jsonPath("$.tongThanhToan").value(435000));
    }

    @Test
    void chotThanhToanVuot60PhutHoacSuaGioVaoBiChan400() throws Exception {
        String token = login("nhanvien", "INTERNAL");

        mockMvc.perform(post("/api/nhan-vien/thanh-toan/hoan-tat")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(checkoutBody("P05", "18:30", "22:01", "Tiền mặt")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("vượt quá mức tối đa")));

        mockMvc.perform(post("/api/nhan-vien/thanh-toan/hoan-tat")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(checkoutBody("P05", "18:00", "21:00", "Tiền mặt")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("không được chỉnh sửa")));

        assertFalse(hoaDonRepository.existsById("HD-0019"));
        assertTrue(phienPhongRepository.findByMaPhienCodeIgnoreCaseAndDangMoTrue("P05-8421").isPresent());
    }

    @Test
    void khach140DiemCongThemDiemTuDongNangTuBacLenVang() throws Exception {
        // Khách TV-0088 của phiên VIP03-6204: đặt 140 điểm hạng Bạc trước khi chốt
        KhachHang kh = khachHangRepository.findById("TV-0088").orElseThrow();
        kh.setDiemTichLuy(140);
        kh.setHangThanhVien(hangThanhVienRepository.findById("BAC").orElseThrow());
        khachHangRepository.save(kh);

        String token = login("nhanvien", "INTERNAL");

        MvcResult res = mockMvc.perform(post("/api/nhan-vien/thanh-toan/hoan-tat")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(checkoutBody("VIP03", "19:15", "21:45", "Tiền mặt")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.hangThanhVienTruoc").value("Bạc"))
                .andExpect(jsonPath("$.hangThanhVienMoi").value("Vàng"))
                .andExpect(jsonPath("$.nangHang").value(true))
                .andReturn();

        String content = res.getResponse().getContentAsString();
        Matcher m = Pattern.compile("\"diemTichLuyMoi\":(\\d+)").matcher(content);
        assertTrue(m.find());
        int diemMoi = Integer.parseInt(m.group(1));
        assertTrue(diemMoi >= 150);
        assertEquals(140 + 82, diemMoi);

        KhachHang khSau = khachHangRepository.findById("TV-0088").orElseThrow();
        assertEquals("VANG", khSau.getHangThanhVien().getMaHang());
        assertEquals(diemMoi, khSau.getDiemTichLuy());
    }

    @Test
    void quanLyGoiApiLapHoaDonBiChan403() throws Exception {
        String token = login("quanly", "INTERNAL");

        mockMvc.perform(post("/api/nhan-vien/thanh-toan/hoan-tat")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(checkoutBody("P05", "18:30", "21:00", "Tiền mặt")))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/nhan-vien/hoa-don/lich-su")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/nhan-vien/hoa-don/HD-0019/pdf")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }
}
