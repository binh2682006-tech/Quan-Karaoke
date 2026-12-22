package com.anh10.karaoke.dto;

import com.anh10.karaoke.entity.TaiKhoan;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Phản hồi xác thực an toàn — không bao giờ chứa matKhauHash.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthResponse {

    private String token;
    private String maTaiKhoan;
    private String maNV;
    private String maKH;
    private String hoTen;
    private String username;
    private String role;
    private String hangThanhVien;
    private Integer diemTichLuy;
    private String defaultHome;

    public static String defaultHomeFor(String role) {
        if ("QUAN_LY".equals(role)) {
            return "/quan-ly-khieu-nai";
        }
        if ("NHAN_VIEN".equals(role)) {
            return "/so-do-phong";
        }
        return "/";
    }

    public static AuthResponse from(TaiKhoan tk, String token) {
        String role = tk.getNhomNguoiDung() != null ? tk.getNhomNguoiDung().getMaVaiTro() : null;
        String maNV = tk.getNhanVien() != null ? tk.getNhanVien().getMaNV() : null;
        String maKH = tk.getKhachHang() != null ? tk.getKhachHang().getMaKH() : null;

        String hoTen = null;
        if (tk.getNhanVien() != null) {
            hoTen = tk.getNhanVien().getHoTen();
        } else if (tk.getKhachHang() != null) {
            hoTen = tk.getKhachHang().getHoTen();
        }

        String hangThanhVien = null;
        Integer diemTichLuy = null;
        if (tk.getKhachHang() != null) {
            if (tk.getKhachHang().getHangThanhVien() != null) {
                hangThanhVien = tk.getKhachHang().getHangThanhVien().getTenHang();
            }
            diemTichLuy = tk.getKhachHang().getDiemTichLuy();
        }

        return AuthResponse.builder()
                .token(token)
                .maTaiKhoan(tk.getMaTaiKhoan())
                .maNV(maNV)
                .maKH(maKH)
                .hoTen(hoTen)
                .username(tk.getTenDangNhap())
                .role(role)
                .hangThanhVien(hangThanhVien)
                .diemTichLuy(diemTichLuy)
                .defaultHome(defaultHomeFor(role))
                .build();
    }
}
