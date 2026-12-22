package com.anh10.karaoke.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Phiếu gọi dịch vụ vừa được khách gửi (MH04).
 */
public record ServiceOrderResponse(
        String maPhieuGoi,
        String kenhGoi,
        LocalDateTime thoiGianGoi,
        String trangThai,
        String maPhong,
        String maPhienCode,
        String maKH,
        String tenKhach,
        String ghiChu,
        List<Item> items,
        BigDecimal tongTien
) {

    public record Item(
            String maDichVu,
            String tenDichVu,
            Integer soLuong,
            BigDecimal donGia,
            BigDecimal thanhTien
    ) {
    }
}
