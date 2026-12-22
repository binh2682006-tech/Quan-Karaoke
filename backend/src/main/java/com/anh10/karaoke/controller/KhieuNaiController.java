package com.anh10.karaoke.controller;

import com.anh10.karaoke.config.AuthFilter;
import com.anh10.karaoke.dto.AuthResponse;
import com.anh10.karaoke.dto.ComplaintOverviewResponse;
import com.anh10.karaoke.dto.ComplaintResponse;
import com.anh10.karaoke.dto.CreateComplaintRequest;
import com.anh10.karaoke.dto.ResolveComplaintRequest;
import com.anh10.karaoke.exception.ApiException;
import com.anh10.karaoke.security.RequireRoles;
import com.anh10.karaoke.service.KhieuNaiService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controller luồng khiếu nại 2 bước (Phần 15):
 * Nhân viên gửi yêu cầu tại MH09; Quản lý thẩm định tại MH10.
 */
@RestController
public class KhieuNaiController {

    private final KhieuNaiService khieuNaiService;

    public KhieuNaiController(KhieuNaiService khieuNaiService) {
        this.khieuNaiService = khieuNaiService;
    }

    @PostMapping("/api/nhan-vien/khieu-nai")
    @RequireRoles({"NHAN_VIEN"})
    public ComplaintResponse nhanVienGui(@Valid @RequestBody CreateComplaintRequest req,
                                         HttpServletRequest request) {
        return khieuNaiService.nhanVienGuiKhieuNai(req, currentUser(request));
    }

    @GetMapping("/api/quan-ly/khieu-nai")
    @RequireRoles({"QUAN_LY"})
    public ComplaintOverviewResponse layTongQuan() {
        return khieuNaiService.layTongQuan();
    }

    @PatchMapping("/api/quan-ly/khieu-nai/{maKN}/xu-ly")
    @RequireRoles({"QUAN_LY"})
    public ComplaintResponse xuLy(@PathVariable String maKN,
                                  @Valid @RequestBody ResolveComplaintRequest req,
                                  HttpServletRequest request) {
        return khieuNaiService.quanLyXuLyKhieuNai(maKN, req, currentUser(request));
    }

    private AuthResponse currentUser(HttpServletRequest request) {
        AuthResponse currentUser = (AuthResponse) request.getAttribute(AuthFilter.CURRENT_USER_ATTR);
        if (currentUser == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Bạn cần đăng nhập để thao tác khiếu nại.");
        }
        return currentUser;
    }
}
