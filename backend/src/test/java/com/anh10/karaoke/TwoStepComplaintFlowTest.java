package com.anh10.karaoke;

import com.anh10.karaoke.config.DataSeeder;
import com.anh10.karaoke.entity.ChiTietGoiDichVu;
import com.anh10.karaoke.entity.ChiTietKhieuNai;
import com.anh10.karaoke.entity.DichVu;
import com.anh10.karaoke.entity.KhieuNai;
import com.anh10.karaoke.entity.PhienPhong;
import com.anh10.karaoke.repository.ChiTietGoiDichVuRepository;
import com.anh10.karaoke.repository.ChiTietKhieuNaiRepository;
import com.anh10.karaoke.repository.KhieuNaiRepository;
import com.anh10.karaoke.repository.MasterRepositories.DichVuRepository;
import com.anh10.karaoke.repository.MasterRepositories.PhongHatRepository;
import com.anh10.karaoke.repository.PhienPhongRepository;
import com.anh10.karaoke.repository.PhieuGoiDichVuRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalTime;
import java.util.ArrayList;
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
class TwoStepComplaintFlowTest {

    private static final List<String> MA_KN_MAU = List.of("KN-0001", "KN-0002", "KN-0003");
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
    private DichVuRepository dichVuRepository;

    @Autowired
    private ChiTietGoiDichVuRepository chiTietGoiDichVuRepository;

    @Autowired
    private PhieuGoiDichVuRepository phieuGoiDichVuRepository;

    @Autowired
    private PhienPhongRepository phienPhongRepository;

    @Autowired
    private PhongHatRepository phongHatRepository;

    private final Pattern tokenPattern = Pattern.compile("\"token\":\"([^\"]+)\"");

    @BeforeEach
    void setUp() {
        dataSeeder.seed();
        donKhieuNaiPhatSinh();
        khoiPhucDuLieuGoc();
    }

    @AfterEach
    void tearDown() {
        donKhieuNaiPhatSinh();
        khoiPhucDuLieuGoc();
    }

    private void donKhieuNaiPhatSinh() {
        for (KhieuNai kn : new ArrayList<>(khieuNaiRepository.findAll())) {
            if (!MA_KN_MAU.contains(kn.getMaKN())) {
                for (ChiTietKhieuNai ctk : new ArrayList<>(
                        chiTietKhieuNaiRepository.findByKhieuNai_MaKN(kn.getMaKN()))) {
                    chiTietKhieuNaiRepository.delete(ctk);
                }
                khieuNaiRepository.delete(kn);
            }
        }
    }

    private void khoiPhucDuLieuGoc() {
        // Khôi phục tồn kho seed
        for (Map.Entry<String, Integer> e : TON_KHO_GOC.entrySet()) {
            dichVuRepository.findById(e.getKey()).ifPresent(dv -> {
                dv.setSoLuongTon(e.getValue());
                dichVuRepository.save(dv);
            });
        }
        // Khôi phục số lượng phiếu DV-0005 (Bia Tiger ×6, Đĩa trái cây ×1)
        for (ChiTietGoiDichVu ct : chiTietGoiDichVuRepository
                .findByPhieuGoiDichVu_MaPhieuGoi("DV-0005")) {
            if (ct.getDichVu() == null) {
                continue;
            }
            int slGoc = "DV03".equals(ct.getDichVu().getMaDichVu()) ? 6 : 1;
            if (!Integer.valueOf(slGoc).equals(ct.getSoLuong())) {
                ct.setSoLuong(slGoc);
                ct.setThanhTien(ct.getDonGia().multiply(java.math.BigDecimal.valueOf(slGoc)));
                chiTietGoiDichVuRepository.save(ct);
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
        for (ChiTietKhieuNai ctk : chiTietKhieuNaiRepository.findByKhieuNai_MaKN("KN-0003")) {
            if (ctk.getChiTietGoiDichVu() == null && ctk.getDichVu() != null) {
                String maDV = ctk.getDichVu().getMaDichVu();
                chiTietGoiDichVuRepository.findByPhieuGoiDichVu_MaPhieuGoi("DV-0005").stream()
                        .filter(ct -> ct.getDichVu() != null
                                && maDV.equals(ct.getDichVu().getMaDichVu()))
                        .findFirst()
                        .ifPresent(ctk::setChiTietGoiDichVu);
            }
            if (ctk.getDichVu() != null) {
                ctk.setSlCu("DV03".equals(ctk.getDichVu().getMaDichVu()) ? 6 : 1);
            }
            ctk.setSlDuyet(null);
            chiTietKhieuNaiRepository.save(ctk);
        }
        // Khôi phục phiên & trạng thái phòng mẫu liên quan
        phienPhongRepository.findByMaPhienCodeIgnoreCase("P05-8421").ifPresent(p -> {
            p.setDangMo(true);
            p.setGioVao(LocalTime.of(18, 30));
            p.setGioRaDuKien(LocalTime.of(21, 0));
            p.setTienCoc(new java.math.BigDecimal("150000"));
            phienPhongRepository.save(p);
        });
        phienPhongRepository.findByMaPhienCodeIgnoreCase("VIP02-3915").ifPresent(p -> {
            p.setDangMo(true);
            p.setGioRaDuKien(LocalTime.of(21, 30));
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
        phieuGoiDichVuRepository.findById("DV-0004").ifPresent(p -> {
            p.setTrangThai("Đã giao");
            phieuGoiDichVuRepository.save(p);
        });
        phieuGoiDichVuRepository.findById("DV-0005").ifPresent(p -> {
            p.setTrangThai("Đã giao");
            phieuGoiDichVuRepository.save(p);
        });
        phieuGoiDichVuRepository.findById("DV-0008").ifPresent(p -> {
            p.setTrangThai("Chờ xác nhận");
            p.setNhanVienXacNhan(null);
            phieuGoiDichVuRepository.save(p);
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

    private Map<String, Integer> maCtkTheoDichVu(String maKN) {
        Map<String, Integer> map = new LinkedHashMap<>();
        for (ChiTietKhieuNai ctk : chiTietKhieuNaiRepository.findByKhieuNai_MaKN(maKN)) {
            if (ctk.getDichVu() != null) {
                map.put(ctk.getDichVu().getMaDichVu(), ctk.getMaCTKN());
            }
        }
        return map;
    }

    @Test
    void nhanVienGuiKhieuNaiKhongLamDoiTonKhoNgay() throws Exception {
        String token = login("nhanvien", "INTERNAL");
        List<ChiTietGoiDichVu> dongDv0004 = chiTietGoiDichVuRepository
                .findByPhieuGoiDichVu_MaPhieuGoi("DV-0004");
        ChiTietGoiDichVu dongNuocSuoi = dongDv0004.stream()
                .filter(ct -> ct.getDichVu() != null && "DV01".equals(ct.getDichVu().getMaDichVu()))
                .findFirst().orElseThrow();
        assertNotNull(dongNuocSuoi.getMaChiTietGoi());
        int tonDv01Truoc = dichVuRepository.findById("DV01").orElseThrow().getSoLuongTon();

        String body = "{\"maPhong\":\"P05\",\"noiDung\":\"Khách báo chỉ dùng 1 chai nước suối thay vì 2.\","
                + "\"deXuatGioRa\":\"21:00\",\"deXuatItems\":[{\"maChiTietGoi\":"
                + dongNuocSuoi.getMaChiTietGoi() + ",\"slDeXuat\":1}]}";

        mockMvc.perform(post("/api/nhan-vien/khieu-nai")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.maKN").value(org.hamcrest.Matchers.matchesPattern("KN-\\d{4}")))
                .andExpect(jsonPath("$.trangThai").value("Chờ xử lý"))
                .andExpect(jsonPath("$.items.length()").value(1))
                .andExpect(jsonPath("$.items[0].slCu").value(2))
                .andExpect(jsonPath("$.items[0].slDeXuat").value(1));

        // Tồn kho và phiếu gọi món chưa bị thay đổi
        assertEquals(tonDv01Truoc, dichVuRepository.findById("DV01").orElseThrow().getSoLuongTon());
        assertEquals(2, chiTietGoiDichVuRepository.findById(dongNuocSuoi.getMaChiTietGoi())
                .orElseThrow().getSoLuong());

        // Gửi trùng khiếu nại cho cùng phòng bị chặn
        mockMvc.perform(post("/api/nhan-vien/khieu-nai")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    void nhanVienGoiApiQuanLyXuLyKhieuNaiBiChan403() throws Exception {
        String token = login("nhanvien", "INTERNAL");

        mockMvc.perform(get("/api/quan-ly/khieu-nai")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());

        String body = "{\"chapNhan\":true,\"gioRaDuyet\":\"21:30\",\"phanHoiQuanLy\":\"Đồng ý\"}";
        mockMvc.perform(patch("/api/quan-ly/khieu-nai/KN-0003/xu-ly")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isForbidden());
    }

    @Test
    void quanLyChapNhanGiam6Xuong4HoanKho2LonBiaTiger() throws Exception {
        String token = login("quanly", "INTERNAL");
        Map<String, Integer> mapCtk = maCtkTheoDichVu("KN-0003");
        Integer ctkBiaTiger = mapCtk.get("DV03");
        Integer ctkTraiCay = mapCtk.get("DV06");
        assertNotNull(ctkBiaTiger);
        assertNotNull(ctkTraiCay);

        String body = "{\"chapNhan\":true,\"gioRaDuyet\":\"21:30\",\"duyetItems\":["
                + "{\"maCTKN\":" + ctkBiaTiger + ",\"slDuyet\":4},"
                + "{\"maCTKN\":" + ctkTraiCay + ",\"slDuyet\":1}],"
                + "\"phanHoiQuanLy\":\"Đã đối chiếu, đồng ý giảm còn 4 lon Bia Tiger.\"}";

        mockMvc.perform(patch("/api/quan-ly/khieu-nai/KN-0003/xu-ly")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.trangThai").value("Đã chấp nhận"))
                .andExpect(jsonPath("$.gioRaDuyet").value("21:30:00"));

        // Hoàn +2 lon Bia Tiger về kho, Đĩa trái cây giữ nguyên
        assertEquals(66, dichVuRepository.findById("DV03").orElseThrow().getSoLuongTon());
        assertEquals(7, dichVuRepository.findById("DV06").orElseThrow().getSoLuongTon());

        // Phiếu DV-0005 được cập nhật đúng số lượng mới
        List<ChiTietGoiDichVu> dongDv0005 = chiTietGoiDichVuRepository
                .findByPhieuGoiDichVu_MaPhieuGoi("DV-0005");
        ChiTietGoiDichVu biaTiger = dongDv0005.stream()
                .filter(ct -> ct.getDichVu() != null && "DV03".equals(ct.getDichVu().getMaDichVu()))
                .findFirst().orElseThrow();
        assertEquals(4, biaTiger.getSoLuong());
        assertEquals(0, new java.math.BigDecimal("80000").compareTo(biaTiger.getThanhTien()));

        // Tồn kho phiếu DV-0006 của VIP03 không bị ảnh hưởng
        assertEquals("Đã chấp nhận",
                khieuNaiRepository.findById("KN-0003").orElseThrow().getTrangThai());
    }

    @Test
    void quanLyTuChoiGiuNguyenTonKhoVaPhieuGoi() throws Exception {
        String token = login("quanly", "INTERNAL");
        Map<String, Integer> mapCtk = maCtkTheoDichVu("KN-0003");
        Integer ctkBiaTiger = mapCtk.get("DV03");

        String body = "{\"chapNhan\":false,\"phanHoiQuanLy\":\"Phiếu đã giao đủ 6 lon theo xác nhận của nhân viên.\","
                + "\"duyetItems\":[{\"maCTKN\":" + ctkBiaTiger + ",\"slDuyet\":4}]}";

        mockMvc.perform(patch("/api/quan-ly/khieu-nai/KN-0003/xu-ly")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.trangThai").value("Đã từ chối"));

        assertEquals(64, dichVuRepository.findById("DV03").orElseThrow().getSoLuongTon());
        assertEquals(7, dichVuRepository.findById("DV06").orElseThrow().getSoLuongTon());
        ChiTietGoiDichVu biaTiger = chiTietGoiDichVuRepository
                .findByPhieuGoiDichVu_MaPhieuGoi("DV-0005").stream()
                .filter(ct -> ct.getDichVu() != null && "DV03".equals(ct.getDichVu().getMaDichVu()))
                .findFirst().orElseThrow();
        assertEquals(6, biaTiger.getSoLuong());
    }
}
