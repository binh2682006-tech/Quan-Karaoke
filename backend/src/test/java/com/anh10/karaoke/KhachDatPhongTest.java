package com.anh10.karaoke;

import com.anh10.karaoke.entity.PhieuDatPhong;
import com.anh10.karaoke.entity.ThongBao;
import com.anh10.karaoke.repository.PhieuDatPhongRepository;
import com.anh10.karaoke.repository.ThongBaoRepository;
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

import static org.hamcrest.Matchers.hasItem;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class KhachDatPhongTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private PhieuDatPhongRepository phieuDatPhongRepository;

    @Autowired
    private ThongBaoRepository thongBaoRepository;

    private final Pattern tokenPattern = Pattern.compile("\"token\":\"([^\"]+)\"");

    private final LocalDate ngayHat = LocalDate.now().plusDays(7);

    @BeforeEach
    void cleanUp() {
        phieuDatPhongRepository.deleteAll();
        thongBaoRepository.deleteAll();
    }

    private String loginCustomer() throws Exception {
        String body = "{\"username\":\"0988123456\",\"password\":\"123456\",\"portal\":\"CUSTOMER\"}";
        MvcResult res = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andReturn();
        Matcher m = tokenPattern.matcher(res.getResponse().getContentAsString());
        assertTrue(m.find(), "Không lấy được token khách hàng");
        return m.group(1);
    }

    private String bookingBody(String maPhong, int soNguoi, String gioBatDau, String gioKetThuc) {
        return bookingBodyForDate(maPhong, soNguoi, ngayHat, gioBatDau, gioKetThuc);
    }

    private String bookingBodyForDate(String maPhong, int soNguoi, LocalDate ngay,
                                      String gioBatDau, String gioKetThuc) {
        return "{\"maPhong\":\"" + maPhong + "\",\"soNguoi\":" + soNguoi
                + ",\"ngayHat\":\"" + ngay + "\""
                + ",\"gioBatDau\":\"" + gioBatDau + "\""
                + ",\"gioKetThuc\":\"" + gioKetThuc + "\""
                + ",\"xacNhanQua\":\"SMS\",\"ghiChu\":\"Trang trí sinh nhật\"}";
    }

    @Test
    void gioKetThucKhongSauGioBatDauBiChan400() throws Exception {
        String token = loginCustomer();

        mockMvc.perform(get("/api/dat-phong/kiem-tra-trong")
                        .header("Authorization", "Bearer " + token)
                        .param("loaiPhong", "Thường")
                        .param("soNguoi", "6")
                        .param("ngayHat", ngayHat.toString())
                        .param("gioBatDau", "22:00")
                        .param("gioKetThuc", "19:30"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/khach/dat-phong")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingBody("P03", 6, "22:00", "19:30")))
                .andExpect(status().isBadRequest());

        assertEquals(0, phieuDatPhongRepository.count());
    }

    @Test
    void soNguoiVuotSucChuaPhongNhoBiChan400() throws Exception {
        String token = loginCustomer();

        mockMvc.perform(post("/api/khach/dat-phong")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingBody("P01", 12, "19:30", "22:00")))
                .andExpect(status().isBadRequest());

        assertEquals(0, phieuDatPhongRepository.count());
    }

    @Test
    void datTrungKhungGioCuaPhongDaGiuBiChan400() throws Exception {
        String token = loginCustomer();

        mockMvc.perform(post("/api/khach/dat-phong")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingBody("P03", 8, "19:30", "22:00")))
                .andExpect(status().isOk());

        // Giao cắt khung giờ 19:30-22:00 -> bị chặn RB07
        mockMvc.perform(post("/api/khach/dat-phong")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingBody("P03", 8, "20:00", "21:00")))
                .andExpect(status().isBadRequest());

        // Kết thúc đúng lúc bắt đầu phiếu trước -> không giao cắt, hợp lệ
        mockMvc.perform(post("/api/khach/dat-phong")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingBody("P03", 8, "22:00", "23:00")))
                .andExpect(status().isOk());

        assertEquals(2, phieuDatPhongRepository.count());
    }

    @Test
    void datKhungGioKhuyaVaQuaDemDuocChapNhanVaChanTrungLichNgayKe() throws Exception {
        String token = loginCustomer();

        // Khung giờ khuya trong ngày 00:30 - 02:30
        mockMvc.perform(post("/api/khach/dat-phong")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingBody("P04", 6, "00:30", "02:30")))
                .andExpect(status().isOk());

        // Khung giờ qua nửa đêm 22:00 - 01:00 (+1 ngày) → thời lượng 3 giờ
        mockMvc.perform(get("/api/dat-phong/kiem-tra-trong")
                        .header("Authorization", "Bearer " + token)
                        .param("loaiPhong", "Thường")
                        .param("soNguoi", "6")
                        .param("ngayHat", ngayHat.toString())
                        .param("gioBatDau", "22:00")
                        .param("gioKetThuc", "01:00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.thoiLuongGio").value(3.0))
                .andExpect(jsonPath("$.danhSachPhongTrong[*].maPhong", hasItem("P03")));

        mockMvc.perform(post("/api/khach/dat-phong")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingBody("P03", 6, "22:00", "01:00")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.gioBatDau").value("22:00:00"))
                .andExpect(jsonPath("$.gioKetThuc").value("01:00:00"));

        // Phần sau nửa đêm của phiếu qua đêm cũng bị chặn trùng lịch ở ngày kế tiếp
        mockMvc.perform(post("/api/khach/dat-phong")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingBodyForDate("P03", 6, ngayHat.plusDays(1), "00:30", "02:30")))
                .andExpect(status().isBadRequest());

        // Quá 12 giờ/phiên (21:00 -> 10:00 = 13 giờ) bị chặn
        mockMvc.perform(post("/api/khach/dat-phong")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingBody("P01", 4, "21:00", "10:00")))
                .andExpect(status().isBadRequest());

        assertEquals(2, phieuDatPhongRepository.count());
        phieuDatPhongRepository.deleteAll();
    }

    @Test
    void datPhongHopLeTaoPhieuOnlineChoXacNhanVaThongBaoNhanVien() throws Exception {
        String token = loginCustomer();

        mockMvc.perform(get("/api/dat-phong/kiem-tra-trong")
                        .header("Authorization", "Bearer " + token)
                        .param("loaiPhong", "VIP")
                        .param("soNguoi", "10")
                        .param("ngayHat", ngayHat.toString())
                        .param("gioBatDau", "19:30")
                        .param("gioKetThuc", "22:00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tongPhongTrong").value(3))
                .andExpect(jsonPath("$.danhSachPhongTrong[*].maPhong", hasItem("VIP01")))
                .andExpect(jsonPath("$.thoiLuongGio").value(2.5));

        MvcResult res = mockMvc.perform(post("/api/khach/dat-phong")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingBody("VIP01", 10, "19:30", "22:00")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.maPhieuDat").value(org.hamcrest.Matchers.matchesPattern("DP-\\d{4}")))
                .andExpect(jsonPath("$.kenhDat").value("Online"))
                .andExpect(jsonPath("$.trangThai").value("Chờ xác nhận"))
                .andExpect(jsonPath("$.maKH").value("TV-0345"))
                .andExpect(jsonPath("$.maPhong").value("VIP01"))
                .andExpect(jsonPath("$.tienCoc").value(0))
                .andReturn();

        String maPhieu = phieuDatPhongRepository.findAll().get(0).getMaPhieuDat();
        assertNotNull(maPhieu);
        assertTrue(res.getResponse().getContentAsString().contains(maPhieu));

        List<ThongBao> thongBao = thongBaoRepository.findAll().stream()
                .filter(tb -> ThongBaoService.DAT_PHONG_MOI.equals(tb.getLoaiSuKien()))
                .filter(tb -> maPhieu.equals(tb.getMaThamChieu()))
                .toList();
        assertEquals(2, thongBao.size(), "Phải gửi thông báo cho 2 tài khoản Nhân viên đang hoạt động");
        assertTrue(thongBao.stream().allMatch(tb -> "NHAN_VIEN".equals(tb.getTaiKhoanNhan().getNhomNguoiDung().getMaVaiTro())));

        PhieuDatPhong phieu = phieuDatPhongRepository.findById(maPhieu).orElseThrow();
        assertEquals("Online", phieu.getKenhDat());
        assertEquals("Chờ xác nhận", phieu.getTrangThai());
        assertTrue(phieu.getNhanVienXacNhan() == null);
    }
}
