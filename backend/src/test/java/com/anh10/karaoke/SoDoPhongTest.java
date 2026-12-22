package com.anh10.karaoke;

import com.anh10.karaoke.entity.PhienPhong;
import com.anh10.karaoke.entity.PhongHat;
import com.anh10.karaoke.repository.MasterRepositories.PhongHatRepository;
import com.anh10.karaoke.repository.PhienPhongRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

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
