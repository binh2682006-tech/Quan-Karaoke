package com.anh10.karaoke.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CreateStaffAccountRequest {

    @NotBlank(message = "Mã nhân viên không được để trống.")
    private String maNV;

    @NotBlank(message = "Họ tên không được để trống.")
    private String hoTen;

    private String soDienThoai;

    @NotBlank(message = "Tên đăng nhập không được để trống.")
    private String tenDangNhap;

    @NotBlank(message = "Mật khẩu không được để trống.")
    @Size(min = 6, message = "Mật khẩu phải có tối thiểu 6 ký tự.")
    private String matKhau;

    /** NHAN_VIEN | QUAN_LY */
    @NotBlank(message = "Vai trò không được để trống.")
    private String vaiTro;
}
