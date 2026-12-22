package com.anh10.karaoke;

import com.anh10.karaoke.entity.PhieuDatPhong;
import com.anh10.karaoke.entity.ThongBao;
import com.anh10.karaoke.repository.NhatKyRepository;
import com.anh10.karaoke.repository.PhieuDatPhongRepository;
import com.anh10.karaoke.repository.ThongBaoRepository;
import com.anh10.karaoke.scheduler.BookingHoldExpiryScheduler;
import com.anh10.karaoke.service.NhanVienDatPhongService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.hamcrest.Matchers.hasItem;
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
class BookingApprovalAndScheduleTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PhieuDatPhongRepository phieuDatPhongRepository;

    @Autowired
    private ThongBaoRepository thongBaoRepository;

    @Autowired
    private NhatKyRepository nhatKyRepository;

    @Autowired
    private BookingHoldExpiryScheduler scheduler;

    private final Pattern tokenPattern = Pattern.compile("\"token\":\"([^\"]+)\"");
    private final LocalDate ngayTuongLai = LocalDate.now().plusDays(5);

    @BeforeEach
    void cleanUp() {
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
        assertTrue(m.find(), "Không lấy được token cho " + username);
        return m.group(1);
    }

    private String customerBookingBody(String maPhong, int soNguoi, String ngayHat,
                                       String gioBatDau, String gioKetThuc) {
        return "{\"maPhong\":\"" + maPhong + "\",\"soNguoi\":" + soNguoi
                + ",\"ngayHat\":\"" + ngayHat + "\""
                + ",\"gioBatDau\":\"" + gioBatDau + "\",\"gioKetThuc\":\"" + gioKetThuc + "\""
                + ",\"xacNhanQua\":\"SMS\",\"ghiChu\":\"Khách đặt online\"}";
    }

    private String staffBookingBody(String maPhong, int soNguoi, String ngayHat,
                                    String gioBatDau, String gioKetThuc) {
        return "{\"maPhong\":\"" + maPhong + "\",\"ngayHat\":\"" + ngayHat + "\""
                + ",\"gioBatDau\":\"" + gioBatDau + "\",\"gioKetThuc\":\"" + gioKetThuc + "\""
                + ",\"soNguoi\":" + soNguoi + ",\"soDienThoai\":\"0988123456\""
                + ",\"hoTenKhach\":\"Mai Giang Đông Gun\",\"tienCoc\":100000"
                + ",\"xacNhanQua\":\"SMS\",\"ghiChu\":\"Khách quen\"}";
    }

    private String taoPhieuKhachOnline(String customerToken, String maPhong, String ngayHat,
                                       String gioBatDau, String gioKetThuc) throws Exception {
        MvcResult res = mockMvc.perform(post("/api/khach/dat-phong")
                        .header("Authorization", "Bearer " + customerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(customerBookingBody(maPhong, 6, ngayHat, gioBatDau, gioKetThuc)))
                .andExpect(status().isOk())
                .andReturn();
        Matcher m = Pattern.compile("\"maPhieuDat\":\"([^\"]+)\"").matcher(res.getResponse().getContentAsString());
        assertTrue(m.find(), "Không lấy được mã phiếu");
        return m.group(1);
    }

    @Test
    void nhanVienDuyetPhieuOnlineGanMaNvVaBaoKhach() throws Exception {
        String customerToken = login("0988123456", "CUSTOMER");
        String maPhieu = taoPhieuKhachOnline(customerToken, "VIP01", ngayTuongLai.toString(), "19:30", "22:00");

        String staffToken = login("nhanvien", "INTERNAL");

        mockMvc.perform(get("/api/nhan-vien/dat-phong/cho-xac-nhan")
                        .header("Authorization", "Bearer " + staffToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].maPhieuDat").value(maPhieu))
                .andExpect(jsonPath("$[0].trangThai").value("Chờ xác nhận"))
                .andExpect(jsonPath("$[0].phongKhaDung").value(true));

        mockMvc.perform(patch("/api/nhan-vien/dat-phong/" + maPhieu + "/xac-nhan")
                        .header("Authorization", "Bearer " + staffToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.trangThai").value("Đã xác nhận"))
                .andExpect(jsonPath("$.maNhanVienXacNhan").value("NV02"));

        PhieuDatPhong phieu = phieuDatPhongRepository.findById(maPhieu).orElseThrow();
        assertEquals("Đã xác nhận", phieu.getTrangThai());
        assertNotNull(phieu.getNhanVienXacNhan(), "RB21: phiếu đã xác nhận phải có nhân viên xác nhận");
        assertEquals("NV02", phieu.getNhanVienXacNhan().getMaNV());

        List<ThongBao> choKhach = thongBaoRepository.findAll().stream()
                .filter(tb -> NhanVienDatPhongService.SU_KIEN_KET_QUA_DAT_PHONG.equals(tb.getLoaiSuKien()))
                .filter(tb -> "TK05".equals(tb.getTaiKhoanNhan().getMaTaiKhoan()))
                .toList();
        assertTrue(choKhach.stream().anyMatch(tb -> maPhieu.equals(tb.getMaThamChieu())),
                "Khách phải nhận thông báo xác nhận phiếu");

        // Duyệt lại lần nữa bị chặn 400
        mockMvc.perform(patch("/api/nhan-vien/dat-phong/" + maPhieu + "/xac-nhan")
                        .header("Authorization", "Bearer " + staffToken))
                .andExpect(status().isBadRequest());
    }

    @Test
    void lichDatSapTheoNgayHatVaGioBatDauTangDan() throws Exception {
        String staffToken = login("nhanvien", "INTERNAL");
        String ngay = LocalDate.now().plusDays(3).toString();

        mockMvc.perform(post("/api/nhan-vien/dat-phong")
                        .header("Authorization", "Bearer " + staffToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(staffBookingBody("P03", 6, ngay, "19:30", "22:00")))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/nhan-vien/dat-phong")
                        .header("Authorization", "Bearer " + staffToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(staffBookingBody("P01", 4, ngay, "15:00", "17:00")))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/nhan-vien/dat-phong/lich-dat")
                        .header("Authorization", "Bearer " + staffToken)
                        .param("ngayHat", ngay))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].gioBatDau").value("15:00:00"))
                .andExpect(jsonPath("$[1].gioBatDau").value("19:30:00"))
                .andExpect(jsonPath("$[*].maPhong", hasItem("P01")))
                .andExpect(jsonPath("$[*].maPhong", hasItem("P03")));
    }

    @Test
    void nhanVienHuyPhieuGiaiPhongKhungGioVaBaoKhach() throws Exception {
        String customerToken = login("0988123456", "CUSTOMER");
        String maPhieu = taoPhieuKhachOnline(customerToken, "VIP01", ngayTuongLai.toString(), "18:00", "20:00");
        String staffToken = login("nhanvien", "INTERNAL");

        mockMvc.perform(patch("/api/nhan-vien/dat-phong/" + maPhieu + "/huy")
                        .header("Authorization", "Bearer " + staffToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"lyDo\":\"Khách gọi báo bận\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.trangThai").value("Đã hủy"));

        PhieuDatPhong phieu = phieuDatPhongRepository.findById(maPhieu).orElseThrow();
        assertEquals("Đã hủy", phieu.getTrangThai());
        assertTrue(phieu.getGhiChu() != null && phieu.getGhiChu().contains("Khách gọi báo bận"));

        // Khung giờ được giải phóng: lưới phòng VIP01 khả dụng trở lại
        mockMvc.perform(get("/api/nhan-vien/dat-phong/luoi-trang-thai")
                        .header("Authorization", "Bearer " + staffToken)
                        .param("ngayHat", ngayTuongLai.toString())
                        .param("gioBatDau", "18:00")
                        .param("gioKetThuc", "20:00")
                        .param("soNguoi", "6"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.maPhong=='VIP01')].khaDung", hasItem(true)));
    }

    @Test
    void schedulerTuDongHuyPhieuQua15PhutGiuPhong() throws Exception {
        String staffToken = login("nhanvien", "INTERNAL");
        String homNay = LocalDate.now().toString();

        mockMvc.perform(post("/api/nhan-vien/dat-phong")
                        .header("Authorization", "Bearer " + staffToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(staffBookingBody("P03", 6, homNay, "00:00", "01:00")))
                .andExpect(status().isOk());

        PhieuDatPhong truoc = phieuDatPhongRepository.findAll().get(0);
        assertEquals("Đã xác nhận", truoc.getTrangThai());

        scheduler.quetPhieuTreHan(LocalDateTime.now());

        PhieuDatPhong sau = phieuDatPhongRepository.findById(truoc.getMaPhieuDat()).orElseThrow();
        assertEquals("Đã hủy", sau.getTrangThai());
        assertTrue(sau.getGhiChu() != null && sau.getGhiChu().contains("tự động hủy"));

        assertTrue(nhatKyRepository.findAll().stream()
                        .anyMatch(nk -> "TU_DONG_HUY_PHIEU".equals(nk.getHanhDong())
                                && truoc.getMaPhieuDat().equals(nk.getMaDoiTuong())),
                "Phải ghi nhật ký tự động hủy phiếu");
    }
}
