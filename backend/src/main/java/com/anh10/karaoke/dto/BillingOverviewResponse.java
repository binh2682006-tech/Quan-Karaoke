package com.anh10.karaoke.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Dữ liệu tổng quan MH09: danh sách phòng đang hát cần thanh toán kèm lựa chọn khung giờ & khuyến mãi.
 */
public record BillingOverviewResponse(
        List<PhongDangHat> phongDangHat,
        List<KhungGioOption> khungGio,
        List<UuDaiOption> uuDai
) {

    public record PhongDangHat(
            String maPhong,
            String tenPhong,
            String tenLoaiPhong,
            BigDecimal giaTheoGio,
            String maPhienCode,
            String maKH,
            String tenKhach,
            String hangThanhVien,
            BigDecimal tienCoc,
            String gioVao,
            String gioRaDuKien,
            String gioRaToiDa,
            String gioRaToiDaText,
            String ngayVao,
            boolean laKhachVangLai,
            String ngayHatDat,
            String gioDatKetThuc,
            boolean coKhieuNaiChoXuLy
    ) {
    }

    public record KhungGioOption(
            String maKhungGio,
            String tenKhungGio,
            BigDecimal heSoNhan
    ) {
    }

    public record UuDaiOption(
            String maUuDai,
            String tenUuDai,
            String loaiUuDai,
            BigDecimal giaTri,
            String trangThai,
            LocalDate ngayBatDau,
            LocalDate ngayKetThuc
    ) {
    }
}
