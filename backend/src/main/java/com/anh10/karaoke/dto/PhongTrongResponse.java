package com.anh10.karaoke.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * Kết quả kiểm tra phòng trống cho một khung giờ (UC KiemTraPhongTrong).
 * Trả cả danh sách phòng khả dụng lẫn lý do phòng không khả dụng.
 */
public record PhongTrongResponse(
        String loaiPhong,
        Integer soNguoi,
        LocalDate ngayHat,
        LocalTime gioBatDau,
        LocalTime gioKetThuc,
        BigDecimal thoiLuongGio,
        int tongPhongTrong,
        List<PhongKhaDung> danhSachPhongTrong,
        List<PhongKhongKhaDung> danhSachKhongKhaDung
) {

    public record PhongKhaDung(
            String maPhong,
            String tenPhong,
            String maLoaiPhong,
            String tenLoaiPhong,
            Integer sucChua,
            BigDecimal giaTheoGio,
            String trangThai,
            BigDecimal tienGioDuKien
    ) {
    }

    public record PhongKhongKhaDung(
            String maPhong,
            String tenPhong,
            String maLoaiPhong,
            String tenLoaiPhong,
            Integer sucChua,
            String trangThai,
            String lyDo
    ) {
    }
}
