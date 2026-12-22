package com.anh10.karaoke;

import com.anh10.karaoke.config.DataSeeder;
import com.anh10.karaoke.repository.MasterRepositories.DichVuRepository;
import com.anh10.karaoke.repository.MasterRepositories.HangThanhVienRepository;
import com.anh10.karaoke.repository.MasterRepositories.KhungGioRepository;
import com.anh10.karaoke.repository.MasterRepositories.LoaiPhongRepository;
import com.anh10.karaoke.repository.MasterRepositories.NhaCungCapRepository;
import com.anh10.karaoke.repository.MasterRepositories.NhomDichVuRepository;
import com.anh10.karaoke.repository.MasterRepositories.NhomNguoiDungRepository;
import com.anh10.karaoke.repository.MasterRepositories.PhongHatRepository;
import com.anh10.karaoke.repository.MasterRepositories.ThamSoRepository;
import com.anh10.karaoke.repository.MasterRepositories.UuDaiRepository;
import com.anh10.karaoke.service.ThamSoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class DataSeederTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private DataSeeder dataSeeder;

    @Autowired
    private LoaiPhongRepository loaiPhongRepository;

    @Autowired
    private KhungGioRepository khungGioRepository;

    @Autowired
    private PhongHatRepository phongHatRepository;

    @Autowired
    private NhomDichVuRepository nhomDichVuRepository;

    @Autowired
    private DichVuRepository dichVuRepository;

    @Autowired
    private HangThanhVienRepository hangThanhVienRepository;

    @Autowired
    private UuDaiRepository uuDaiRepository;

    @Autowired
    private NhaCungCapRepository nhaCungCapRepository;

    @Autowired
    private ThamSoRepository thamSoRepository;

    @Autowired
    private NhomNguoiDungRepository nhomNguoiDungRepository;

    @Autowired
    private ThamSoService thamSoService;

    @Test
    void seedDuDuLieuDanhMucChuan() {
        assertEquals(4, loaiPhongRepository.count());
        assertEquals(3, khungGioRepository.count());
        assertEquals(10, phongHatRepository.count());
        assertEquals(3, nhomDichVuRepository.count());
        assertEquals(10, dichVuRepository.count());
        assertEquals(4, nhaCungCapRepository.count());
        assertEquals(4, uuDaiRepository.count());
        assertEquals(3, hangThanhVienRepository.count());
        assertEquals(10, thamSoRepository.count());
        assertEquals(3, nhomNguoiDungRepository.count());

        assertEquals(0, new BigDecimal("15").compareTo(thamSoService.getDecimal("TS01")));
        assertEquals(0, new BigDecimal("5").compareTo(thamSoService.getDecimal("TS10")));
        assertEquals(15, thamSoService.getInt("TS02"));
        assertEquals(0, new BigDecimal("1.20").compareTo(thamSoService.getDecimal("TS03")));

        assertEquals("Bảo trì", phongHatRepository.findById("L02").orElseThrow().getTrangThai());
        assertEquals(0, dichVuRepository.findById("DV09").orElseThrow().getSoLuongTon());
        assertEquals(3, dichVuRepository.findById("DV07").orElseThrow().getSoLuongTon());
    }

    @Test
    void chayLaiSeederKhongPhatSinhBanGhiTrung() {
        long soLoaiPhong = loaiPhongRepository.count();
        long soPhong = phongHatRepository.count();
        long soDichVu = dichVuRepository.count();
        long soThamSo = thamSoRepository.count();

        dataSeeder.seed();
        dataSeeder.seed();

        assertEquals(soLoaiPhong, loaiPhongRepository.count());
        assertEquals(soPhong, phongHatRepository.count());
        assertEquals(soDichVu, dichVuRepository.count());
        assertEquals(soThamSo, thamSoRepository.count());
    }

    @Test
    void apiDanhMucLoaiPhongTraDu4Loai() throws Exception {
        mockMvc.perform(get("/api/danh-muc/loai-phong"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(4))
                .andExpect(jsonPath("$[?(@.maLoaiPhong == 'LP_VIP')].tenLoaiPhong").value("VIP"));
    }

    @Test
    void apiDanhMucKhungGioVaUuDaiHoatDong() throws Exception {
        mockMvc.perform(get("/api/danh-muc/khung-gio"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3));

        mockMvc.perform(get("/api/danh-muc/uu-dai"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(4));
    }
}
