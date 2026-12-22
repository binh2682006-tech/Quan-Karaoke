package com.anh10.karaoke.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Dòng hóa đơn đã hoàn tất trong bảng lịch sử MH09.
 */
public record InvoiceResponse(
        String maHoaDon,
        LocalDate ngayLap,
        LocalTime gioVao,
        LocalTime gioRa,
        BigDecimal soGioLamTron,
        String maPhong,
        String tenPhong,
        String tenKhach,
        String hangThanhVien,
        BigDecimal tongThanhToan,
        String phuongThuc,
        String maGiaoDich,
        String nhanVienLap,
        Integer diemCong,
        String trangThai
) {
}
