package com.anh10.karaoke.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoginRequest {

    @NotBlank(message = "Tên đăng nhập không được để trống")
    private String username;

    @NotBlank(message = "Mật khẩu không được để trống")
    private String password;

    /** CUSTOMER (tab Khách hàng) hoặc INTERNAL (tab Nội bộ) */
    @Pattern(regexp = "CUSTOMER|INTERNAL", message = "Cổng đăng nhập phải là CUSTOMER hoặc INTERNAL")
    private String portal = "INTERNAL";
}
