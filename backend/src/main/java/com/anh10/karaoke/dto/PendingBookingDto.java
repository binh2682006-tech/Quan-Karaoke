package com.anh10.karaoke.dto;

import com.anh10.karaoke.entity.PhieuDatPhong;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Phiếu đặt phòng trực tuyến đang chờ Nhân viên xác nhận (MH07 - Tab 2),
 * kèm kết quả kiểm tra tình trạng phòng cho đúng khung giờ của phiếu.
 */
public record PendingBookingDto(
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
        boolean phongKhaDung,
        String canhBao
) {

    public static PendingBookingDto from(PhieuDatPhong p, String canhBao) {
        return new PendingBookingDto(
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
                canhBao == null,
                canhBao
        );
    }
}
