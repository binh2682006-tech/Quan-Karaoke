package com.anh10.karaoke.dto;

import com.anh10.karaoke.entity.PhienPhong;

import java.math.BigDecimal;
import java.time.LocalTime;

/**
 * Thông tin một phiên phòng đang mở mà khách được phép gọi dịch vụ.
 */
public record SessionInfoDto(
        Integer maPhienPhong,
        String maPhienCode,
        String maPhong,
        String tenPhong,
        String tenKhach,
        boolean laChuPhong,
        LocalTime gioVao,
        LocalTime gioRaDuKien,
        BigDecimal tienCoc
) {

    public static SessionInfoDto from(PhienPhong phien, String maKH) {
        String chuPhong = phien.getKhachHang() == null ? null : phien.getKhachHang().getMaKH();
        return new SessionInfoDto(
                phien.getMaPhienPhong(),
                phien.getMaPhienCode(),
                phien.getPhongHat() == null ? null : phien.getPhongHat().getMaPhong(),
                phien.getPhongHat() == null ? null : phien.getPhongHat().getTenPhong(),
                phien.getTenKhach(),
                maKH != null && maKH.equals(chuPhong),
                phien.getGioVao(),
                phien.getGioRaDuKien(),
                phien.getTienCoc()
        );
    }
}
