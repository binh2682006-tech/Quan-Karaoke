package com.anh10.karaoke.controller;

import com.anh10.karaoke.config.AuthFilter;
import com.anh10.karaoke.dto.AuthResponse;
import com.anh10.karaoke.dto.CustomerBookingRequest;
import com.anh10.karaoke.dto.CustomerDashboardResponse;
import com.anh10.karaoke.dto.PhieuDatPhongDto;
import com.anh10.karaoke.dto.PhongTrongResponse;
import com.anh10.karaoke.exception.ApiException;
import com.anh10.karaoke.security.RequireRoles;
import com.anh10.karaoke.service.KhachDatPhongService;
import com.anh10.karaoke.service.PhongTrongService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * REST Controller cho MH03: kiểm tra phòng trống dùng chung & khách đặt phòng trực tuyến.
 */
@RestController
public class KhachDatPhongController {

    private final PhongTrongService phongTrongService;
    private final KhachDatPhongService khachDatPhongService;

    public KhachDatPhongController(PhongTrongService phongTrongService,
                                   KhachDatPhongService khachDatPhongService) {
        this.phongTrongService = phongTrongService;
        this.khachDatPhongService = khachDatPhongService;
    }

    @GetMapping("/api/dat-phong/kiem-tra-trong")
    public PhongTrongResponse kiemTraTrong(
            @RequestParam(required = false) String loaiPhong,
            @RequestParam(required = false) Integer soNguoi,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate ngayHat,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime gioBatDau,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime gioKetThuc) {
        return phongTrongService.kiemTra(loaiPhong, soNguoi, ngayHat, gioBatDau, gioKetThuc);
    }

    @PostMapping("/api/khach/dat-phong")
    @RequireRoles({"KHACH_HANG"})
    public PhieuDatPhongDto datPhong(@Valid @RequestBody CustomerBookingRequest req,
                                     HttpServletRequest request) {
        AuthResponse currentUser = (AuthResponse) request.getAttribute(AuthFilter.CURRENT_USER_ATTR);
        if (currentUser == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Bạn cần đăng nhập để đặt phòng.");
        }
        return khachDatPhongService.datPhong(req, currentUser);
    }

    @GetMapping("/api/khach/ho-so-giao-dich")
    @RequireRoles({"KHACH_HANG"})
    public CustomerDashboardResponse hoSoGiaoDich(HttpServletRequest request) {
        AuthResponse currentUser = (AuthResponse) request.getAttribute(AuthFilter.CURRENT_USER_ATTR);
        if (currentUser == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Bạn cần đăng nhập để xem phiếu của mình.");
        }
        return khachDatPhongService.layHoSoGiaoDichKhach(currentUser);
    }

    @PatchMapping("/api/khach/dat-phong/{maPhieu}/huy")
    @RequireRoles({"KHACH_HANG"})
    public PhieuDatPhongDto huyPhieuCho(@PathVariable String maPhieu, HttpServletRequest request) {
        AuthResponse currentUser = (AuthResponse) request.getAttribute(AuthFilter.CURRENT_USER_ATTR);
        if (currentUser == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Bạn cần đăng nhập để hủy phiếu.");
        }
        return khachDatPhongService.khachTuHuyPhieuCho(maPhieu, currentUser);
    }
}
