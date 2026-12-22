package com.anh10.karaoke.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Kết quả chốt thanh toán & giải phóng phòng (MH09).
 */
public record CheckoutResponse(
        String maHoaDon,
        String maPhong,
        String maPhienCode,
        LocalDate ngayLap,
        String gioVao,
        String gioRa,
        BigDecimal soGioLamTron,
        BigDecimal tienGioHat,
        BigDecimal tienDichVu,
        BigDecimal tienUuDai,
        BigDecimal tienCoc,
        BigDecimal tongThanhToan,
        Integer diemCong,
        String phuongThuc,
        String maGiaoDich,
        String tenKhach,
        String hangThanhVienTruoc,
        String hangThanhVienMoi,
        Integer diemTichLuyMoi,
        boolean nangHang,
        String trangThai
) {
}
