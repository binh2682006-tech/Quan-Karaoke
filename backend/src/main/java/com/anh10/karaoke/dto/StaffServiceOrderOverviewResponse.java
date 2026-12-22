package com.anh10.karaoke.dto;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.List;

/**
 * Dữ liệu tổng quan màn hình MH08 của Nhân viên:
 * đơn chờ xác nhận, thực đơn kèm cảnh báo tồn kho theo TS10,
 * phòng đang hát và lịch sử phiếu gọi món.
 */
public record StaffServiceOrderOverviewResponse(
        List<ServiceOrderResponse> donChoXacNhan,
        List<MenuItem> thucDon,
        List<ActiveRoom> phongDangHat,
        List<ServiceOrderResponse> lichSuPhieuGoi,
        int nguongTonThap
) {

    public record MenuItem(
            String maDichVu,
            String tenDichVu,
            String maNhomDV,
            String tenNhomDV,
            BigDecimal donGiaBan,
            Integer soLuongTon,
            String trangThai,
            String maCanhBao,
            String nhanCanhBao
    ) {
    }

    public record ActiveRoom(
            String maPhong,
            String tenPhong,
            String maPhienCode,
            String tenKhach,
            LocalTime gioVao,
            LocalTime gioRaDuKien
    ) {
    }
}
