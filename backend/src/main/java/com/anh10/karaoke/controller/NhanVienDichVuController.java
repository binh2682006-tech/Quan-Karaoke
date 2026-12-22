package com.anh10.karaoke.controller;

import com.anh10.karaoke.config.AuthFilter;
import com.anh10.karaoke.dto.AuthResponse;
import com.anh10.karaoke.dto.HuyPhieuRequest;
import com.anh10.karaoke.dto.ServiceOrderResponse;
import com.anh10.karaoke.dto.StaffServiceOrderOverviewResponse;
import com.anh10.karaoke.dto.StaffServiceOrderRequest;
import com.anh10.karaoke.dto.StockCheckResponse;
import com.anh10.karaoke.exception.ApiException;
import com.anh10.karaoke.security.RequireRoles;
import com.anh10.karaoke.service.NhanVienDichVuService;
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
 * REST Controller MH08 dành riêng cho Nhân viên (chặn Quản lý 403):
 * duyệt / từ chối đơn gọi món online, kiểm tra tồn kho và lập phiếu gọi món trực tiếp.
 */
@RestController
@RequireRoles({"NHAN_VIEN"})
public class NhanVienDichVuController {

    private final NhanVienDichVuService nhanVienDichVuService;

    public NhanVienDichVuController(NhanVienDichVuService nhanVienDichVuService) {
        this.nhanVienDichVuService = nhanVienDichVuService;
    }

    @GetMapping("/api/nhan-vien/goi-dich-vu/tong-quan")
    public StaffServiceOrderOverviewResponse layTongQuan() {
        return nhanVienDichVuService.layTongQuan();
    }

    @PostMapping("/api/nhan-vien/goi-dich-vu/kiem-tra-ton")
    public StockCheckResponse kiemTraTon(@RequestBody StaffServiceOrderRequest req) {
        return nhanVienDichVuService.kiemTraTon(req);
    }

    @PostMapping("/api/nhan-vien/goi-dich-vu")
    public ServiceOrderResponse lapPhieuTrucTiep(@Valid @RequestBody StaffServiceOrderRequest req,
                                                 HttpServletRequest request) {
        return nhanVienDichVuService.lapPhieuTrucTiep(req, currentUser(request));
    }

    @PatchMapping("/api/nhan-vien/goi-dich-vu/{maPhieu}/xac-nhan")
    public ServiceOrderResponse xacNhan(@PathVariable String maPhieu, HttpServletRequest request) {
        return nhanVienDichVuService.xacNhanDonOnline(maPhieu, currentUser(request));
    }

    @PatchMapping("/api/nhan-vien/goi-dich-vu/{maPhieu}/tu-choi")
    public ServiceOrderResponse tuChoi(@PathVariable String maPhieu,
                                       @RequestBody(required = false) HuyPhieuRequest req,
                                       HttpServletRequest request) {
        return nhanVienDichVuService.tuChoiDonOnline(
                maPhieu, req == null ? null : req.getLyDo(), currentUser(request));
    }

    private AuthResponse currentUser(HttpServletRequest request) {
        AuthResponse currentUser = (AuthResponse) request.getAttribute(AuthFilter.CURRENT_USER_ATTR);
        if (currentUser == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Bạn cần đăng nhập để thao tác phiếu gọi dịch vụ.");
        }
        return currentUser;
    }
}
