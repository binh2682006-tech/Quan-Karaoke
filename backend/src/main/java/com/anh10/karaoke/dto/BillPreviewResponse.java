package com.anh10.karaoke.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Chi tiết tờ hóa đơn tạm tính (Biểu mẫu 1.3) trả về cho MH09.
 */
public record BillPreviewResponse(
        String maPhong,
        String tenPhong,
        String tenLoaiPhong,
        String maPhienCode,
        String maKH,
        String tenKhach,
        String hangThanhVien,
        Integer phanTramGiamHang,
        String gioVao,
        String gioRa,
        String gioRaToiDa,
        String gioRaToiDaText,
        String maKhungGio,
        String tenKhungGio,
        BigDecimal heSoKhungGio,
        BigDecimal soGioLamTron,
        BigDecimal donGiaGioApDung,
        BigDecimal tienGioHat,
        List<ServiceLine> dichVuChiTiet,
        BigDecimal tienDichVu,
        BigDecimal tamTinh,
        BigDecimal giamThanhVien,
        String maUuDai,
        String tenUuDai,
        BigDecimal giamKhuyenMai,
        BigDecimal tongUuDai,
        BigDecimal tienCoc,
        BigDecimal tongThanhToan,
        Integer diemCongDuKien,
        String trangThaiKhieuNai,
        boolean coKhieuNaiChoXuLy,
        String phanHoiQuanLyKhieuNai,
        String nhanVienLap,
        LocalDateTime thoiDiemTinh
) {

    public record ServiceLine(
            Integer maChiTietGoi,
            String maPhieuGoi,
            String maDichVu,
            String tenDichVu,
            Integer soLuong,
            BigDecimal donGia,
            BigDecimal thanhTien
    ) {
    }
}
