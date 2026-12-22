package com.anh10.karaoke.controller;

import com.anh10.karaoke.config.AuthFilter;
import com.anh10.karaoke.dto.AuthResponse;
import com.anh10.karaoke.dto.SoDoPhongResponse;
import com.anh10.karaoke.dto.UpdateRoomStatusRequest;
import com.anh10.karaoke.exception.ApiException;
import com.anh10.karaoke.security.RequireRoles;
import com.anh10.karaoke.service.SoDoPhongService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST Controller MH06: Nhân viên & Quản lý xem sơ đồ phòng; chỉ Nhân viên cập nhật trạng thái.
 */
@RestController
public class SoDoPhongController {

    private final SoDoPhongService soDoPhongService;

    public SoDoPhongController(SoDoPhongService soDoPhongService) {
        this.soDoPhongService = soDoPhongService;
    }

    @GetMapping("/api/so-do-phong")
    @RequireRoles({"NHAN_VIEN", "QUAN_LY"})
    public SoDoPhongResponse laySoDoPhong() {
        return soDoPhongService.laySoDo();
    }

    @PatchMapping("/api/so-do-phong/{maPhong}/trang-thai")
    @RequireRoles({"NHAN_VIEN"})
    public SoDoPhongResponse.PhongItem capNhatTrangThai(@PathVariable String maPhong,
                                                        @Valid @RequestBody UpdateRoomStatusRequest req,
                                                        HttpServletRequest request) {
        AuthResponse currentUser = (AuthResponse) request.getAttribute(AuthFilter.CURRENT_USER_ATTR);
        if (currentUser == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Bạn cần đăng nhập để cập nhật trạng thái phòng.");
        }
        return soDoPhongService.capNhatTrangThai(maPhong, req, currentUser);
    }
}
