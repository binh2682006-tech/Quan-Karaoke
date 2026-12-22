package com.anh10.karaoke.controller;

import com.anh10.karaoke.config.AuthFilter;
import com.anh10.karaoke.dto.AuthResponse;
import com.anh10.karaoke.dto.CustomerRegisterRequest;
import com.anh10.karaoke.dto.LoginRequest;
import com.anh10.karaoke.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest req) {
        return authService.dangNhap(req);
    }

    @PostMapping("/register")
    public AuthResponse register(@Valid @RequestBody CustomerRegisterRequest req) {
        return authService.dangKyKhachHang(req);
    }

    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout(HttpServletRequest request) {
        String token = (String) request.getAttribute(AuthFilter.TOKEN_ATTR);
        authService.dangXuat(token);
        return ResponseEntity.ok(Map.of("message", "Đăng xuất thành công."));
    }

    @GetMapping("/me")
    public AuthResponse me(HttpServletRequest request) {
        String token = (String) request.getAttribute(AuthFilter.TOKEN_ATTR);
        return authService.layThongTinPhienHienTai(token);
    }
}
