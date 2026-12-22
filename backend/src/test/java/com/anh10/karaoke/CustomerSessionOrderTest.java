package com.anh10.karaoke;

import com.anh10.karaoke.entity.PhienPhong;
import com.anh10.karaoke.entity.ThongBao;
import com.anh10.karaoke.repository.ChiTietGoiDichVuRepository;
import com.anh10.karaoke.repository.ChiTietKhieuNaiRepository;
import com.anh10.karaoke.repository.KhieuNaiRepository;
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

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class CustomerSessionOrderTest {

    private static final String MA_PHIEN_DA_DONG = "P05-9999";

    @Autowired
    private MockMvc mockMvc;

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

    @Autowired
    private DichVuRepository dichVuRepository;

    @Autowired
    private KhieuNaiRepository khieuNaiRepository;

    @Autowired
    private ChiTietKhieuNaiRepository chiTietKhieuNaiRepository;

    private final Pattern tokenPattern = Pattern.compile("\"token\":\"([^\"]+)\"");

    private PhienPhong phienDaDongRef;

    @BeforeEach
    void cleanUp() {
        chiTietKhieuNaiRepository.deleteAll();
        khieuNaiRepository.deleteAll();
        chiTietGoiDichVuRepository.deleteAll();
        phieuGoiDichVuRepository.deleteAll();
        thongBaoRepository.deleteAll();
    }

    @AfterEach
    void donPhienDaDong() {
        if (phienDaDongRef != null) {
            phienPhongRepository.deleteById(phienDaDongRef.getMaPhienPhong());
            phienDaDongRef = null;
        }
    }

    private String login(String username) throws Exception {
        String body = "{\"username\":\"" + username + "\",\"password\":\"123456\",\"portal\":\"CUSTOMER\"}";
        MvcResult res = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andReturn();
        Matcher m = tokenPattern.matcher(res.getResponse().getContentAsString());
        assertTrue(m.find(), "Không lấy được token khách hàng " + username);
        return m.group(1);
    }

    private String orderBody(String maPhong, String maPhienCode, String itemsJson) {
        String codePart = maPhienCode == null ? "" : ",\"maPhienCode\":\"" + maPhienCode + "\"";
        return "{\"maPhong\":\"" + maPhong + "\"" + codePart + ",\"items\":" + itemsJson + "}";
    }

    @Test
    void khachKhongCoPhongGoiMonKhongMaPhienBiChan403() throws Exception {
        String token = login("0934555666");

        mockMvc.perform(post("/api/khach/goi-dich-vu")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(orderBody("P05", null, "[{\"maDichVu\":\"DV01\",\"soLuong\":1}]")))
                .andExpect(status().isForbidden());

        assertEquals(0, phieuGoiDichVuRepository.count());
    }

    @Test
    void nhapSaiMaPhienHoacMaPhongDaThanhToanBiChan400() throws Exception {
        String token = login("0934555666");

        // Sai mã phiên
        mockMvc.perform(post("/api/khach/goi-dich-vu/tham-gia-phien")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"maPhienCode\":\"P05-0000\"}"))
                .andExpect(status().isBadRequest());

        // Phiên đã đóng (phòng đã thanh toán)
        PhienPhong daDong = new PhienPhong();
        daDong.setPhongHat(phongHatRepository.findById("P05").orElseThrow());
        daDong.setTenKhach("Khách cũ");
        daDong.setMaPhienCode(MA_PHIEN_DA_DONG);
        daDong.setGioVao(LocalTime.of(15, 0));
        daDong.setTienCoc(BigDecimal.ZERO);
        daDong.setDangMo(false);
        phienDaDongRef = phienPhongRepository.save(daDong);

        mockMvc.perform(post("/api/khach/goi-dich-vu/tham-gia-phien")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"maPhienCode\":\"" + MA_PHIEN_DA_DONG + "\"}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/khach/goi-dich-vu")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(orderBody("P05", MA_PHIEN_DA_DONG,
                                "[{\"maDichVu\":\"DV01\",\"soLuong\":1}]")))
                .andExpect(status().isBadRequest());

        assertEquals(0, phieuGoiDichVuRepository.count());
    }

    @Test
    void nhapDungMaPhienGoiQuaTonKhoBiChan400() throws Exception {
        String token = login("0934555666");

        // DV07 chỉ còn tồn 3
        mockMvc.perform(post("/api/khach/goi-dich-vu")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(orderBody("P05", "P05-8421",
                                "[{\"maDichVu\":\"DV07\",\"soLuong\":4}]")))
                .andExpect(status().isBadRequest());

        // Món ngừng bán (DV10) cũng bị chặn RB11
        mockMvc.perform(post("/api/khach/goi-dich-vu")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(orderBody("P05", "P05-8421",
                                "[{\"maDichVu\":\"DV10\",\"soLuong\":1}]")))
                .andExpect(status().isBadRequest());

        assertEquals(0, phieuGoiDichVuRepository.count());
    }

    @Test
    void nhapDungMaPhienGoiHopLeTaoDonChoXacNhanVaThongBao() throws Exception {
        String token = login("0934555666");

        mockMvc.perform(post("/api/khach/goi-dich-vu/tham-gia-phien")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"maPhienCode\":\"p05-8421\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.maPhong").value("P05"))
                .andExpect(jsonPath("$.maPhienCode").value("P05-8421"))
                .andExpect(jsonPath("$.laChuPhong").value(false));

        int tonDv01Truoc = dichVuRepository.findById("DV01").orElseThrow().getSoLuongTon();

        mockMvc.perform(post("/api/khach/goi-dich-vu")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(orderBody("P05", "P05-8421",
                                "[{\"maDichVu\":\"DV01\",\"soLuong\":2},{\"maDichVu\":\"DV02\",\"soLuong\":1}]")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.maPhieuGoi").value(org.hamcrest.Matchers.matchesPattern("DV-\\d{4}")))
                .andExpect(jsonPath("$.kenhGoi").value("Online"))
                .andExpect(jsonPath("$.trangThai").value("Chờ xác nhận"))
                .andExpect(jsonPath("$.maPhong").value("P05"))
                .andExpect(jsonPath("$.maPhienCode").value("P05-8421"))
                .andExpect(jsonPath("$.items.length()").value(2))
                .andExpect(jsonPath("$.tongTien").value(65000));

        String maPhieuGoi = phieuGoiDichVuRepository.findAll().get(0).getMaPhieuGoi();
        assertEquals(2, chiTietGoiDichVuRepository.findByPhieuGoiDichVu_MaPhieuGoi(maPhieuGoi).size());

        // Chưa trừ kho cho tới khi Nhân viên xác nhận giao
        assertEquals(tonDv01Truoc, dichVuRepository.findById("DV01").orElseThrow().getSoLuongTon());

        List<ThongBao> thongBao = thongBaoRepository.findAll().stream()
                .filter(tb -> ThongBaoService.GOI_MON_MOI.equals(tb.getLoaiSuKien()))
                .filter(tb -> maPhieuGoi.equals(tb.getMaThamChieu()))
                .toList();
        assertEquals(2, thongBao.size(), "Phải gửi thông báo cho 2 tài khoản Nhân viên đang hoạt động");
        assertTrue(thongBao.stream().allMatch(tb -> "NHAN_VIEN".equals(tb.getTaiKhoanNhan().getNhomNguoiDung().getMaVaiTro())));
    }

    @Test
    void chuPhongGoiMonKhongCanNhapMaPhien() throws Exception {
        // 0988123456 là TV-0345, chủ phòng P05 đang hát
        String token = login("0988123456");

        mockMvc.perform(post("/api/khach/goi-dich-vu")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(orderBody("P05", null,
                                "[{\"maDichVu\":\"DV01\",\"soLuong\":2},{\"maDichVu\":\"DV02\",\"soLuong\":1}]")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.kenhGoi").value("Online"))
                .andExpect(jsonPath("$.trangThai").value("Chờ xác nhận"))
                .andExpect(jsonPath("$.maPhong").value("P05"))
                .andExpect(jsonPath("$.maPhienCode").value("P05-8421"))
                .andExpect(jsonPath("$.tongTien").value(65000));

        assertEquals(1, phieuGoiDichVuRepository.count());
    }
}
