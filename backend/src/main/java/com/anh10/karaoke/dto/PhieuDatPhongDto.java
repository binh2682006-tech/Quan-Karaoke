package com.anh10.karaoke.dto;

import com.anh10.karaoke.entity.PhieuDatPhong;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Thông tin phiếu đặt phòng trả về cho khách hàng.
 */
public record PhieuDatPhongDto(
        String maPhieuDat,
        LocalDateTime ngayLap,
        String kenhDat,
        String trangThai,
        LocalDate ngayHat,
        LocalTime gioBatDau,
        LocalTime gioKetThuc,
        Integer soNguoi,
        BigDecimal tienCoc,
        String xacNhanQua,
        String ghiChu,
        String maPhong,
        String tenPhong,
        String maKH,
        String tenKhachHang,
        String soDienThoai,
        String maNhanVienXacNhan
) {

    public static PhieuDatPhongDto from(PhieuDatPhong p) {
        return new PhieuDatPhongDto(
                p.getMaPhieuDat(),
                p.getNgayLap(),
                p.getKenhDat(),
                p.getTrangThai(),
                p.getNgayHat(),
                p.getGioBatDau(),
                p.getGioKetThuc(),
                p.getSoNguoi(),
                p.getTienCoc(),
                p.getXacNhanQua(),
                p.getGhiChu(),
                p.getPhongHat() == null ? null : p.getPhongHat().getMaPhong(),
                p.getPhongHat() == null ? null : p.getPhongHat().getTenPhong(),
                p.getKhachHang() == null ? null : p.getKhachHang().getMaKH(),
                p.getKhachHang() == null ? null : p.getKhachHang().getHoTen(),
                p.getKhachHang() == null ? null : p.getKhachHang().getSoDienThoai(),
                p.getNhanVienXacNhan() == null ? null : p.getNhanVienXacNhan().getMaNV()
        );
    }
}
