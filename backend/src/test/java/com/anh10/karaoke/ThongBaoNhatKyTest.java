package com.anh10.karaoke;

import com.anh10.karaoke.entity.NhatKy;
import com.anh10.karaoke.entity.ThongBao;
import com.anh10.karaoke.dto.AuthResponse;
import com.anh10.karaoke.repository.KhieuNaiRepository;
import com.anh10.karaoke.repository.NhatKyRepository;
import com.anh10.karaoke.repository.PhieuDatPhongRepository;
import com.anh10.karaoke.repository.PhieuGoiDichVuRepository;
import com.anh10.karaoke.repository.PhieuNhapHangRepository;
import com.anh10.karaoke.repository.ThongBaoRepository;
import com.anh10.karaoke.service.NhatKyService;
import com.anh10.karaoke.service.ThongBaoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ThongBaoNhatKyTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ThongBaoService thongBaoService;

    @Autowired
    private NhatKyService nhatKyService;

    @Autowired
    private ThongBaoRepository thongBaoRepository;

    @Autowired
    private NhatKyRepository nhatKyRepository;

    @Autowired
    private PhieuDatPhongRepository phieuDatPhongRepository;

    @Autowired
    private PhieuGoiDichVuRepository phieuGoiDichVuRepository;

    @Autowired
    private KhieuNaiRepository khieuNaiRepository;

    @Autowired
    private PhieuNhapHangRepository phieuNhapHangRepository;

    private final Pattern tokenPattern = Pattern.compile("\"token\":\"([^\"]+)\"");

    @BeforeEach
    void cleanUp() {
        thongBaoRepository.deleteAll();
        nhatKyRepository.deleteAll();
    }

    private String loginToken(String username, String portal) throws Exception {
        String body = "{\"username\":\"" + username + "\",\"password\":\"123456\",\"portal\":\"" + portal + "\"}";
        MvcResult res = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andReturn();
        Matcher m = tokenPattern.matcher(res.getResponse().getContentAsString());
        assertTrue(m.find(), "Không lấy được token");
        return m.group(1);
    }

    @Test
    void guiChoVaiTroQuanLyChiTaiKhoanQuanLyNhanDuoc() throws Exception {
        List<ThongBao> daGui = thongBaoService.guiChoVaiTro(
                "QUAN_LY", ThongBaoService.KHIEU_NAI_MOI, "Có khiếu nại hóa đơn mới cần thẩm định", "KN-001");
        assertEquals(1, daGui.size());
        assertEquals("TK01", daGui.get(0).getTaiKhoanNhan().getMaTaiKhoan());

        // Nhân viên không nhận được thông báo của Quản lý
        String staffToken = loginToken("nhanvien", "INTERNAL");
        MvcResult staffRes = mockMvc.perform(get("/api/thong-bao")
                        .header("Authorization", "Bearer " + staffToken))
                .andExpect(status().isOk())
                .andReturn();
        String staffBody = staffRes.getResponse().getContentAsString();
        assertFalse(staffBody.contains("KN-001"), "Nhân viên không được nhận thông báo gửi riêng vai trò Quản lý");

        // Quản lý nhận đúng thông báo
        String managerToken = loginToken("quanly", "INTERNAL");
        MvcResult managerRes = mockMvc.perform(get("/api/thong-bao")
                        .header("Authorization", "Bearer " + managerToken))
                .andExpect(status().isOk())
                .andReturn();
        String managerBody = managerRes.getResponse().getContentAsString();
        assertTrue(managerBody.contains("KN-001"));
        assertTrue(managerBody.contains("KHIEU_NAI_MOI"));
    }

    @Test
    void dongBoDemBadgeTuDuLieuNghiepVuVaDanhDauDaDoc() throws Exception {
        phieuDatPhongRepository.deleteAll();

        // Khách gửi yêu cầu đặt phòng mới -> sinh 1 phiếu Chờ xác nhận + thông báo cho Nhân viên
        String customerToken = loginToken("0988123456", "CUSTOMER");
        String ngay = LocalDate.now().plusDays(10).toString();
        String bookingBody = "{\"maPhong\":\"P01\",\"soNguoi\":6,\"ngayHat\":\"" + ngay + "\""
                + ",\"gioBatDau\":\"08:00\",\"gioKetThuc\":\"10:00\""
                + ",\"xacNhanQua\":\"SMS\",\"ghiChu\":\"Test badge\"}";
        MvcResult bookingRes = mockMvc.perform(post("/api/khach/dat-phong")
                        .header("Authorization", "Bearer " + customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingBody))
                .andExpect(status().isOk())
                .andReturn();
        Matcher matcher = Pattern.compile("\"maPhieuDat\":\"([^\"]+)\"")
                .matcher(bookingRes.getResponse().getContentAsString());
        assertTrue(matcher.find(), "Không lấy được mã phiếu");
        String maPhieu = matcher.group(1);

        long expectedOrders = phieuGoiDichVuRepository.countByTrangThai("Chờ xác nhận");
        long expectedComplaints = khieuNaiRepository.countByTrangThai("Chờ xử lý");
        long expectedImports = phieuNhapHangRepository.countByTrangThai("Chờ duyệt");

        String token = loginToken("nhanvien", "INTERNAL");
        mockMvc.perform(get("/api/thong-bao/dong-bo")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.unreadCount").value(1))
                .andExpect(jsonPath("$.badges.length()").value(4))
                .andExpect(jsonPath("$.badges.pendingBookings").value(1))
                .andExpect(jsonPath("$.badges.pendingOrders").value((int) expectedOrders))
                .andExpect(jsonPath("$.badges.pendingComplaints").value((int) expectedComplaints))
                .andExpect(jsonPath("$.badges.pendingImports").value((int) expectedImports))
                .andExpect(jsonPath("$.lastEventTimestamp").isNotEmpty());

        // Đánh dấu tất cả đã đọc -> chấm đỏ KHÔNG đổi vì phiếu vẫn Chờ xác nhận
        mockMvc.perform(patch("/api/thong-bao/read-all")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/thong-bao/dong-bo")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.unreadCount").value(0))
                .andExpect(jsonPath("$.badges.pendingBookings").value(1));

        // Nhân viên xác nhận phiếu -> chấm đỏ về 0 và thông báo chờ duyệt được dọn
        mockMvc.perform(patch("/api/nhan-vien/dat-phong/" + maPhieu + "/xac-nhan")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/thong-bao/dong-bo")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.badges.pendingBookings").value(0));
        assertTrue(thongBaoRepository.findAll().stream()
                        .filter(tb -> ThongBaoService.DAT_PHONG_MOI.equals(tb.getLoaiSuKien()))
                        .filter(tb -> maPhieu.equals(tb.getMaThamChieu()))
                        .allMatch(tb -> Boolean.TRUE.equals(tb.getDaDoc())),
                "Thông báo chờ duyệt phải được đánh dấu đã đọc sau khi xác nhận");

        phieuDatPhongRepository.deleteAll();
        thongBaoRepository.deleteAll();
    }

    @Test
    void khongTheDanhDauThongBaoCuaNguoiKhac() throws Exception {
        ThongBao tb = thongBaoService.guiChoTaiKhoan(
                "TK01", ThongBaoService.KHIEU_NAI_MOI, "Khiếu nại chờ duyệt", "KN-999");

        String staffToken = loginToken("nhanvien", "INTERNAL");
        mockMvc.perform(patch("/api/thong-bao/" + tb.getMaTB() + "/read")
                        .header("Authorization", "Bearer " + staffToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void nhatKyLuuDungDauVetKiemToan() {
        AuthResponse quanLy = AuthResponse.builder()
                .maTaiKhoan("TK01")
                .role("QUAN_LY")
                .hoTen("Nguyễn Xuân Huy")
                .build();

        NhatKy nk = nhatKyService.ghi(quanLy, "DUYET_KHIEU_NAI", "KHIEU_NAI", "KN-005",
                "Chấp nhận điều chỉnh số lượng món và hoàn tồn kho");

        assertNotNull(nk.getMaNK());
        assertEquals("DUYET_KHIEU_NAI", nk.getHanhDong());
        assertEquals("KHIEU_NAI", nk.getDoiTuong());
        assertEquals("KN-005", nk.getMaDoiTuong());
        assertNotNull(nk.getThoiGian());

        List<NhatKy> ketQua = nhatKyService.traCuu("TK01", "DUYET", null, null);
        assertTrue(ketQua.stream().anyMatch(k -> "KN-005".equals(k.getMaDoiTuong())));
    }
}
