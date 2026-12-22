package com.anh10.karaoke.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record ImportSlipResponse(
        String maPhieuNhap,
        LocalDateTime ngayLap,
        String nhaCungCapTen,
        String maDonGiaoHang,
        String nguoiGiao,
        String doiChieu,
        String trangThai,
        String ghiChu,
        BigDecimal tongTienNhap,
        LocalDateTime thoiGianDuyet,
        String lyDoPhanHoi,
        String maNVLap,
        String tenNVLap,
        String maQLDuyet,
        String tenQLDuyet,
        List<ItemResponse> items
) {
    public record ItemResponse(
            Integer maChiTietNhap,
            String maDichVu,
            String tenDichVu,
            Integer soLuongTonHienTai,
            Integer soLuong,
            Integer tonSauDuyet,
            BigDecimal donGiaNhap,
            String chenhLech,
            BigDecimal thanhTien
    ) {
    }
}
