package com.anh10.karaoke;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class PublicTraCuuTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void traCuuCongKhaiKhongCanTokenTraDu10Phong4BangGiaVaChiMonDangBan() throws Exception {
        mockMvc.perform(get("/api/public/tra-cuu"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.thongKeNhanh.tongSoPhong").value(10))
                .andExpect(jsonPath("$.thongKeNhanh.soPhongTrong").value(5))
                .andExpect(jsonPath("$.thongKeNhanh.soPhongDangHat").value(3))
                .andExpect(jsonPath("$.thongKeNhanh.soMonDangBan").value(9))
                .andExpect(jsonPath("$.danhSachPhong.length()").value(10))
                .andExpect(jsonPath("$.danhSachPhong[*].maPhong", hasItem("VIP01")))
                .andExpect(jsonPath("$.bangGiaKhungGio.length()").value(4))
                .andExpect(jsonPath("$.bangGiaKhungGio[*].tenLoaiPhong", hasItem("VIP")))
                .andExpect(jsonPath("$.thucDonDichVu.length()").value(9))
                .andExpect(jsonPath("$.thucDonDichVu[*].maDichVu", not(hasItem("DV10"))))
                .andExpect(jsonPath("$.thucDonDichVu[*].tinhTrang", everyItem(org.hamcrest.Matchers.oneOf("Sẵn sàng", "Tạm hết"))));
    }

    @Test
    void locTheoTuKhoaVaNhomTrenThucDon() throws Exception {
        mockMvc.perform(get("/api/public/tra-cuu").param("keyword", "Heineken"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.thucDonDichVu.length()").value(1))
                .andExpect(jsonPath("$.thucDonDichVu[0].tenDichVu").value("Bia Heineken (lon)"))
                .andExpect(jsonPath("$.danhSachPhong.length()").value(0));

        mockMvc.perform(get("/api/public/tra-cuu").param("nhom", "DO_AN"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.thucDonDichVu[*].maNhomDV", everyItem(org.hamcrest.Matchers.is("DO_AN"))))
                .andExpect(jsonPath("$.thucDonDichVu[*].maDichVu", not(hasItem("DV10"))));
    }

    @Test
    void bangGiaNhanHeSoCaoDiemVaCuoiTuan() throws Exception {
        mockMvc.perform(get("/api/public/tra-cuu").param("keyword", "VIP"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bangGiaKhungGio.length()").value(1))
                .andExpect(jsonPath("$.bangGiaKhungGio[0].giaGioChuan").value(250000))
                .andExpect(jsonPath("$.bangGiaKhungGio[0].gioThuong").value(250000))
                .andExpect(jsonPath("$.bangGiaKhungGio[0].gioCaoDiem").value(300000))
                .andExpect(jsonPath("$.bangGiaKhungGio[0].cuoiTuan").value(337500));
    }

    @Test
    void chiTietPhongVaPhongKhongTonTai() throws Exception {
        mockMvc.perform(get("/api/public/phong/VIP01"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.maPhong").value("VIP01"))
                .andExpect(jsonPath("$.tenLoaiPhong").value("VIP"))
                .andExpect(jsonPath("$.sucChua").value(15));

        mockMvc.perform(get("/api/public/phong/KHONGCO"))
                .andExpect(status().isNotFound());
    }
}
