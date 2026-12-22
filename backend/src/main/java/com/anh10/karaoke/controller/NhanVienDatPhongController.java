package com.anh10.karaoke.controller;

import com.anh10.karaoke.config.AuthFilter;
import com.anh10.karaoke.dto.AuthResponse;
import com.anh10.karaoke.dto.HuyPhieuRequest;
import com.anh10.karaoke.dto.MemberLookupResponse;
import com.anh10.karaoke.dto.PendingBookingDto;
import com.anh10.karaoke.dto.PhieuDatPhongDto;
import com.anh10.karaoke.dto.RoomSlotStatusDto;
import com.anh10.karaoke.dto.StaffBookingCreateRequest;
import com.anh10.karaoke.exception.ApiException;
import com.anh10.karaoke.security.RequireRoles;
import com.anh10.karaoke.service.NhanVienDatPhongService;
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
import java.util.List;

/**
 * REST Controller MH07 dành riêng cho Nhân viên (chặn Quản lý 403):
 * lưới trạng thái 10 phòng, tra cứu khách thành viên & lập phiếu đặt phòng.
 */
@RestController
@RequireRoles({"NHAN_VIEN"})
public class NhanVienDatPhongController {

    private final NhanVienDatPhongService nhanVienDatPhongService;

    public NhanVienDatPhongController(NhanVienDatPhongService nhanVienDatPhongService) {
        this.nhanVienDatPhongService = nhanVienDatPhongService;
    }

    @GetMapping("/api/nhan-vien/dat-phong/luoi-trang-thai")
    public List<RoomSlotStatusDto> layLuoiTrangThai(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate ngayHat,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime gioBatDau,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime gioKetThuc,
            @RequestParam(required = false) Integer soNguoi,
            @RequestParam(required = false) String loaiPhong) {
        return nhanVienDatPhongService.layLuoiTrangThai(ngayHat, gioBatDau, gioKetThuc, soNguoi, loaiPhong);
    }

    @GetMapping("/api/nhan-vien/khach-hang/tra-cuu")
    public MemberLookupResponse traCuuKhachHang(@RequestParam String sdt) {
        return nhanVienDatPhongService.traCuuKhachHang(sdt);
    }

    @PostMapping("/api/nhan-vien/dat-phong")
    public PhieuDatPhongDto datPhong(@Valid @RequestBody StaffBookingCreateRequest req,
                                     HttpServletRequest request) {
        AuthResponse currentUser = (AuthResponse) request.getAttribute(AuthFilter.CURRENT_USER_ATTR);
        if (currentUser == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Bạn cần đăng nhập để lập phiếu đặt phòng.");
        }
        return nhanVienDatPhongService.datPhong(req, currentUser);
    }

    @GetMapping("/api/nhan-vien/dat-phong/cho-xac-nhan")
    public List<PendingBookingDto> danhSachChoXacNhan() {
        return nhanVienDatPhongService.layDanhSachChoXacNhan();
    }

    @GetMapping("/api/nhan-vien/dat-phong/lich-dat")
    public List<PhieuDatPhongDto> lichDat(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate ngayHat,
            @RequestParam(required = false) String loaiPhong,
            @RequestParam(required = false) String trangThai) {
        return nhanVienDatPhongService.traCuuLichDatTheoNgayGio(ngayHat, loaiPhong, trangThai);
    }

    @PatchMapping("/api/nhan-vien/dat-phong/{maPhieu}/xac-nhan")
    public PhieuDatPhongDto xacNhan(@PathVariable String maPhieu, HttpServletRequest request) {
        AuthResponse currentUser = currentUser(request);
        return nhanVienDatPhongService.xacNhanPhieuOnline(maPhieu, currentUser);
    }

    @PatchMapping("/api/nhan-vien/dat-phong/{maPhieu}/huy")
    public PhieuDatPhongDto huyPhieu(@PathVariable String maPhieu,
                                     @RequestBody(required = false) HuyPhieuRequest req,
                                     HttpServletRequest request) {
        AuthResponse currentUser = currentUser(request);
        return nhanVienDatPhongService.huyPhieuDat(maPhieu, req == null ? null : req.getLyDo(), currentUser);
    }

    private AuthResponse currentUser(HttpServletRequest request) {
        AuthResponse currentUser = (AuthResponse) request.getAttribute(AuthFilter.CURRENT_USER_ATTR);
        if (currentUser == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Bạn cần đăng nhập để thao tác phiếu đặt phòng.");
        }
        return currentUser;
    }
}
