package com.anh10.karaoke.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

/** Dữ liệu tổng hợp cho màn hình MH06 (sơ đồ phòng). */
public record SoDoPhongResponse(
        int tongPhong,
        int soTrong,
        int soDangHat,
        int soDangDon,
        int soBaoTri,
        LocalDateTime capNhatLuc,
        List<PhongItem> danhSachPhong
) {
    public record PhongItem(
            String maPhong,
            String tenPhong,
            String maLoaiPhong,
            String tenLoaiPhong,
            int sucChua,
            BigDecimal giaTheoGio,
            String trangThai,
            LocalDateTime capNhatLuc,
            PhienHienTai phienHienTai,
            List<LichDatSapToi> lichDatSapToi
    ) {
    }

    public record PhienHienTai(
            Integer maPhienPhong,
            String maPhienCode,
            String maPhieuDat,
            String maKH,
            String tenKhach,
            String hangThanhVien,
            String gioVao,
            String gioRaDuKien,
            String gioRaToiDa,
            BigDecimal tienCoc
    ) {
    }

    public record LichDatSapToi(
            String maPhieuDat,
            String tenKhach,
            String soDienThoai,
            String hangThanhVien,
            LocalDate ngayHat,
            LocalTime gioBatDau,
            LocalTime gioKetThuc,
            String trangThai,
            BigDecimal tienCoc
    ) {
    }
}
