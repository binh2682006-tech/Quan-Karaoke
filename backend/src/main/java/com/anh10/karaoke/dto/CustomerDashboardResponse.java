package com.anh10.karaoke.dto;

import java.util.List;

/**
 * Dữ liệu tổng hợp cho trang Phiếu của tôi (MH05) của khách hàng.
 */
public record CustomerDashboardResponse(
        String maKH,
        String hoTen,
        String soDienThoai,
        String maHang,
        String tenHang,
        Integer phanTramUuDai,
        Integer diemTichLuy,
        List<SessionInfoDto> phienDangHatList,
        List<PhieuDatPhongDto> lichSuDatPhong,
        List<ServiceOrderResponse> lichSuGoiDichVu
) {
}
