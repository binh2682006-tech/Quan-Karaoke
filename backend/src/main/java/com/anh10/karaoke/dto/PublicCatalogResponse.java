package com.anh10.karaoke.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * Dữ liệu công khai cho trang chủ MH01 (Tra cứu lưới phòng, bảng giá khung giờ & thực đơn).
 */
public record PublicCatalogResponse(
        ThongKeNhanh thongKeNhanh,
        List<PhongDto> danhSachPhong,
        List<BangGiaDto> bangGiaKhungGio,
        List<MonDto> thucDonDichVu
) {

    public record ThongKeNhanh(
            long soPhongTrong,
            long soPhongDangHat,
            long tongSoPhong,
            long soMonDangBan
    ) {
    }

    public record PhongDto(
            String maPhong,
            String tenPhong,
            String maLoaiPhong,
            String tenLoaiPhong,
            String moTaSucChua,
            Integer sucChua,
            BigDecimal giaTheoGio,
            String trangThai
    ) {
    }

    public record BangGiaDto(
            String maLoaiPhong,
            String tenLoaiPhong,
            String moTaSucChua,
            BigDecimal giaGioChuan,
            BigDecimal gioThuong,
            BigDecimal gioCaoDiem,
            BigDecimal cuoiTuan
    ) {
    }

    public record MonDto(
            String maDichVu,
            String tenDichVu,
            String maNhomDV,
            String tenNhomDV,
            BigDecimal donGiaBan,
            boolean conHang,
            String tinhTrang
    ) {
    }
}
