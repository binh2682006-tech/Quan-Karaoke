package com.anh10.karaoke.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

/**
 * Phiếu khiếu nại trả về cho MH10 và cho banner trạng thái ở MH09.
 */
public record ComplaintResponse(
        String maKN,
        LocalDateTime thoiGianGui,
        String maPhong,
        String tenPhong,
        String maPhienCode,
        String tenKhach,
        String noiDung,
        LocalTime deXuatGioRa,
        LocalTime gioRaDuyet,
        LocalTime gioRaHienTai,
        String trangThai,
        String phanHoiQuanLy,
        LocalDateTime thoiGianXuLy,
        String nguoiGui,
        String nguoiXuLy,
        List<Item> items
) {

    public record Item(
            Integer maCTKN,
            String maPhieuGoi,
            String maDichVu,
            String tenDichVu,
            Integer slCu,
            Integer slDeXuat,
            Integer slDuyet,
            BigDecimal donGia
    ) {
    }
}
