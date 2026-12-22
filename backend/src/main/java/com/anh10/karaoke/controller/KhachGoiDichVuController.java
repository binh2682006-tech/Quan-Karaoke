package com.anh10.karaoke.controller;

import com.anh10.karaoke.config.AuthFilter;
import com.anh10.karaoke.dto.ActiveSessionResponse;
import com.anh10.karaoke.dto.AuthResponse;
import com.anh10.karaoke.dto.CustomerServiceOrderRequest;
import com.anh10.karaoke.dto.JoinSessionRequest;
import com.anh10.karaoke.dto.ServiceOrderResponse;
import com.anh10.karaoke.dto.SessionInfoDto;
import com.anh10.karaoke.exception.ApiException;
import com.anh10.karaoke.security.RequireRoles;
import com.anh10.karaoke.service.KhachGoiDichVuService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST Controller MH04 dành riêng cho Khách hàng:
 * kiểm tra phiên phòng hiện tại, tham gia phiên bằng mã phòng & gửi đơn gọi dịch vụ.
 */
@RestController
@RequireRoles({"KHACH_HANG"})
public class KhachGoiDichVuController {

    private final KhachGoiDichVuService khachGoiDichVuService;

    public KhachGoiDichVuController(KhachGoiDichVuService khachGoiDichVuService) {
        this.khachGoiDichVuService = khachGoiDichVuService;
    }

    @GetMapping("/api/khach/goi-dich-vu/phien-hien-tai")
    public ActiveSessionResponse phienHienTai(
            @RequestParam(required = false) String maPhienCode,
            HttpServletRequest request) {
        return khachGoiDichVuService.layPhienHienTai(maPhienCode, currentUser(request));
    }

    @PostMapping("/api/khach/goi-dich-vu/tham-gia-phien")
    public SessionInfoDto thamGiaPhien(@Valid @RequestBody JoinSessionRequest req,
                                       HttpServletRequest request) {
        return khachGoiDichVuService.thamGiaPhien(req.getMaPhienCode(), currentUser(request));
    }

    @PostMapping("/api/khach/goi-dich-vu")
    public ServiceOrderResponse goiDichVu(@Valid @RequestBody CustomerServiceOrderRequest req,
                                          HttpServletRequest request) {
        return khachGoiDichVuService.goiDichVu(req, currentUser(request));
    }

    private AuthResponse currentUser(HttpServletRequest request) {
        AuthResponse currentUser = (AuthResponse) request.getAttribute(AuthFilter.CURRENT_USER_ATTR);
        if (currentUser == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Bạn cần đăng nhập để gọi dịch vụ.");
        }
        return currentUser;
    }
}
