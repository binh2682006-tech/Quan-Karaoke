package com.anh10.karaoke.dto;

import com.anh10.karaoke.entity.KhachHang;

/**
 * Kết quả tra cứu nhanh khách thành viên theo số điện thoại (MH07 - Tab 1).
 */
public record MemberLookupResponse(
        String maKH,
        String hoTen,
        String soDienThoai,
        String email,
        String tenHang,
        Integer phanTramUuDai,
        Integer diemTichLuy
) {

    public static MemberLookupResponse from(KhachHang kh) {
        return new MemberLookupResponse(
                kh.getMaKH(),
                kh.getHoTen(),
                kh.getSoDienThoai(),
                kh.getEmail(),
                kh.getHangThanhVien() == null ? "Thường" : kh.getHangThanhVien().getTenHang(),
                kh.getHangThanhVien() == null ? 0 : kh.getHangThanhVien().getPhanTramGiam(),
                kh.getDiemTichLuy() == null ? 0 : kh.getDiemTichLuy());
    }
}
