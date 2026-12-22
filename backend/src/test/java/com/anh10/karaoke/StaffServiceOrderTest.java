package com.anh10.karaoke;

import com.anh10.karaoke.config.DataSeeder;
import com.anh10.karaoke.entity.ChiTietGoiDichVu;
import com.anh10.karaoke.entity.DichVu;
import com.anh10.karaoke.entity.PhienPhong;
import com.anh10.karaoke.entity.PhieuGoiDichVu;
import com.anh10.karaoke.repository.ChiTietGoiDichVuRepository;
import com.anh10.karaoke.repository.MasterRepositories.DichVuRepository;
import com.anh10.karaoke.repository.MasterRepositories.PhongHatRepository;
import com.anh10.karaoke.repository.PhienPhongRepository;
import com.anh10.karaoke.repository.PhieuGoiDichVuRepository;
import com.anh10.karaoke.repository.ThongBaoRepository;
import com.anh10.karaoke.service.ThongBaoService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class StaffServiceOrderTest {

    private static final List<String> MA_PHIEU_MAU = List.of(
            "DV-0001", "DV-0002", "DV-0003", "DV-0004",
            "DV-0005", "DV-0006", "DV-0007", "DV-0008");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private DataSeeder dataSeeder;

    @Autowired
    private DichVuRepository dichVuRepository;

    @Autowired
    private PhieuGoiDichVuRepository phieuGoiDichVuRepository;

    @Autowired
    private ChiTietGoiDichVuRepository chiTietGoiDichVuRepository;

    @Autowired
    private PhienPhongRepository phienPhongRepository;

    @Autowired
    private PhongHatRepository phongHatRepository;

    @Autowired
    private ThongBaoRepository thongBaoRepository;

    private final Pattern tokenPattern = Pattern.compile("\"token\":\"([^\"]+)\"");

    private final Map<String, Integer> tonKhoGoc = new HashMap<>();

    @BeforeEach
    void setUp() {
        // Khôi phục dữ liệu mẫu nếu test trước đã xóa, sau đó dọn phiếu phát sinh và reset DV-0008
        dataSeeder.seed();
        for (PhieuGoiDichVu p : phieuGoiDichVuRepository.findAll()) {
            if (!MA_PHIEU_MAU.contains(p.getMaPhieuGoi())) {
                chiTietGoiDichVuRepository.deleteAll(
                        chiTietGoiDichVuRepository.findByPhieuGoiDichVu_MaPhieuGoi(p.getMaPhieuGoi()));
                phieuGoiDichVuRepository.delete(p);
            }
        }
        phieuGoiDichVuRepository.findById("DV-0008").ifPresent(p -> {
            p.setTrangThai("Chờ xác nhận");
            p.setNhanVienXacNhan(null);
            p.setGhiChu(null);
            phieuGoiDichVuRepository.save(p);
        });
        thongBaoRepository.deleteAll();

        tonKhoGoc.clear();
        for (DichVu dv : dichVuRepository.findAll()) {
            tonKhoGoc.put(dv.getMaDichVu(), dv.getSoLuongTon());
        }
    }

    @AfterEach
    void restoreStock() {
        Map<String, DichVu> hienTai = new LinkedHashMap<>();
        for (DichVu dv : dichVuRepository.findAll()) {
            hienTai.put(dv.getMaDichVu(), dv);
        }
        for (Map.Entry<String, Integer> entry : tonKhoGoc.entrySet()) {
            DichVu dv = hienTai.get(entry.getKey());
            if (dv != null) {
                dv.setSoLuongTon(entry.getValue());
                dichVuRepository.save(dv);
            }
        }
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

    private String orderBody(String maPhong, String itemsJson) {
        return "{\"maPhong\":\"" + maPhong + "\",\"items\":" + itemsJson + "}";
    }

    @Test
    void duyetDonDV0008TruDungSoLuongTon() throws Exception {
        String token = login("nhanvien", "INTERNAL");
        int tonDv04Truoc = dichVuRepository.findById("DV04").orElseThrow().getSoLuongTon();
        int tonDv08Truoc = dichVuRepository.findById("DV08").orElseThrow().getSoLuongTon();

        mockMvc.perform(patch("/api/nhan-vien/goi-dich-vu/DV-0008/xac-nhan")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.maPhieuGoi").value("DV-0008"))
                .andExpect(jsonPath("$.trangThai").value("Đã giao"))
                .andExpect(jsonPath("$.maPhong").value("P05"))
                .andExpect(jsonPath("$.items.length()").value(2));

        assertEquals(tonDv04Truoc - 4,
                dichVuRepository.findById("DV04").orElseThrow().getSoLuongTon());
        assertEquals(tonDv08Truoc - 1,
                dichVuRepository.findById("DV08").orElseThrow().getSoLuongTon());

        PhieuGoiDichVu phieu = phieuGoiDichVuRepository.findById("DV-0008").orElseThrow();
        assertEquals("Đã giao", phieu.getTrangThai());
        assertEquals("NV02", phieu.getNhanVienXacNhan().getMaNV());

        long thongBaoKhach = thongBaoRepository.findAll().stream()
                .filter(tb -> ThongBaoService.KQ_GOI_DICH_VU.equals(tb.getLoaiSuKien()))
                .filter(tb -> "DV-0008".equals(tb.getMaThamChieu()))
                .filter(tb -> "TK05".equals(tb.getTaiKhoanNhan().getMaTaiKhoan()))
                .count();
        assertEquals(1, thongBaoKhach, "Phải gửi thông báo kết quả cho khách phòng P05");
    }

    @Test
    void goiMonDV09HetHangBiChan400() throws Exception {
        String token = login("nhanvien", "INTERNAL");
        long soPhieuTruoc = phieuGoiDichVuRepository.count();

        mockMvc.perform(post("/api/nhan-vien/goi-dich-vu")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(orderBody("P05", "[{\"maDichVu\":\"DV09\",\"soLuong\":1}]")))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/nhan-vien/goi-dich-vu/kiem-tra-ton")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(orderBody("P05", "[{\"maDichVu\":\"DV09\",\"soLuong\":1}]")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.hopLe").value(false))
                .andExpect(jsonPath("$.chiTiet[0].maDichVu").value("DV09"))
                .andExpect(jsonPath("$.chiTiet[0].soLuongTon").value(0))
                .andExpect(jsonPath("$.chiTiet[0].duTon").value(false));

        assertEquals(soPhieuTruoc, phieuGoiDichVuRepository.count());
        assertEquals(0, dichVuRepository.findById("DV09").orElseThrow().getSoLuongTon());
    }

    @Test
    void lapPhieuChoPhongTrongBiChan400() throws Exception {
        String token = login("nhanvien", "INTERNAL");
        String maPhongTrong = phongHatRepository.findAll().stream()
                .filter(p -> "Trống".equals(p.getTrangThai()))
                .map(p -> p.getMaPhong())
                .findFirst()
                .orElseThrow();
        long soPhieuTruoc = phieuGoiDichVuRepository.count();
        int tonDv01Truoc = dichVuRepository.findById("DV01").orElseThrow().getSoLuongTon();

        mockMvc.perform(post("/api/nhan-vien/goi-dich-vu")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(orderBody(maPhongTrong, "[{\"maDichVu\":\"DV01\",\"soLuong\":1}]")))
                .andExpect(status().isBadRequest());

        assertEquals(soPhieuTruoc, phieuGoiDichVuRepository.count());
        assertEquals(tonDv01Truoc, dichVuRepository.findById("DV01").orElseThrow().getSoLuongTon());
    }

    @Test
    void quanLyGoiApiGoiDichVuBiChan403() throws Exception {
        String token = login("quanly", "INTERNAL");
        int tonDv04Truoc = dichVuRepository.findById("DV04").orElseThrow().getSoLuongTon();

        mockMvc.perform(get("/api/nhan-vien/goi-dich-vu/tong-quan")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());

        mockMvc.perform(patch("/api/nhan-vien/goi-dich-vu/DV-0008/xac-nhan")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());

        assertEquals("Chờ xác nhận",
                phieuGoiDichVuRepository.findById("DV-0008").orElseThrow().getTrangThai());
        assertEquals(tonDv04Truoc, dichVuRepository.findById("DV04").orElseThrow().getSoLuongTon());
    }

    @Test
    void lapPhieuTrucTiepChoPhongDangHatTruKhoVaTaoDonDaGiao() throws Exception {
        String token = login("nhanvien", "INTERNAL");

        String maPhong = phongHatRepository.findAll().stream()
                .filter(p -> "Đang hát".equals(p.getTrangThai()))
                .map(p -> p.getMaPhong())
                .findFirst()
                .orElse(null);
        assertNotNull(maPhong, "Cần có ít nhất 1 phòng đang hát để test");

        // Kiểm tra tồn: DV07 chỉ còn 3 -> gọi 5 phần báo lỗi
        mockMvc.perform(post("/api/nhan-vien/goi-dich-vu/kiem-tra-ton")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(orderBody(maPhong, "[{\"maDichVu\":\"DV07\",\"soLuong\":5}]")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.hopLe").value(false))
                .andExpect(jsonPath("$.chiTiet[0].duTon").value(false));

        int tonDv07Truoc = dichVuRepository.findById("DV07").orElseThrow().getSoLuongTon();

        mockMvc.perform(post("/api/nhan-vien/goi-dich-vu")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(orderBody(maPhong, "[{\"maDichVu\":\"DV07\",\"soLuong\":2}]")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.maPhieuGoi").value(org.hamcrest.Matchers.matchesPattern("DV-\\d{4}")))
                .andExpect(jsonPath("$.kenhGoi").value("Tại phòng"))
                .andExpect(jsonPath("$.trangThai").value("Đã giao"))
                .andExpect(jsonPath("$.maPhong").value(maPhong))
                .andExpect(jsonPath("$.items.length()").value(1))
                .andExpect(jsonPath("$.tongTien").value(170000));

        assertEquals(tonDv07Truoc - 2,
                dichVuRepository.findById("DV07").orElseThrow().getSoLuongTon());
    }
}
