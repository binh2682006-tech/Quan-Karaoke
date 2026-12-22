package com.anh10.karaoke.controller;

import com.anh10.karaoke.config.AuthFilter;
import com.anh10.karaoke.dto.AuthResponse;
import com.anh10.karaoke.dto.CreateStaffAccountRequest;
import com.anh10.karaoke.dto.ThamSoUpdateDto;
import com.anh10.karaoke.entity.ThamSo;
import com.anh10.karaoke.security.RequireRoles;
import com.anh10.karaoke.service.QuanLyHeThongService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/quan-ly")
@RequireRoles({"QUAN_LY"})
public class QuanLyHeThongController {

    private final QuanLyHeThongService quanLyHeThongService;

    public QuanLyHeThongController(QuanLyHeThongService quanLyHeThongService) {
        this.quanLyHeThongService = quanLyHeThongService;
    }

    @GetMapping("/tai-khoan")
    public List<Map<String, Object>> danhSachTaiKhoan(@RequestParam(value = "role", required = false) String role) {
        return quanLyHeThongService.danhSachTaiKhoan(role);
    }

    @PostMapping("/tai-khoan")
    public Map<String, Object> taoTaiKhoan(@Valid @RequestBody CreateStaffAccountRequest req,
                                           HttpServletRequest request) {
        return quanLyHeThongService.taoTaiKhoanNhanSu(req, user(request));
    }

    @PatchMapping("/tai-khoan/{maTK}/khoa-mo")
    public Map<String, Object> khoaMo(@PathVariable("maTK") String maTK, HttpServletRequest request) {
        return quanLyHeThongService.khoaMoTaiKhoan(maTK, user(request));
    }

    @PatchMapping("/tai-khoan/{maTK}/cap-lai-mk")
    public Map<String, Object> capLaiMk(@PathVariable("maTK") String maTK,
                                        @RequestBody(required = false) Map<String, String> body,
                                        HttpServletRequest request) {
        String matKhauMoi = body != null ? body.get("matKhauMoi") : null;
        return quanLyHeThongService.capLaiMatKhau(maTK, matKhauMoi, user(request));
    }

    @GetMapping("/tham-so")
    public List<ThamSo> danhSachThamSo() {
        return quanLyHeThongService.danhSachThamSo();
    }

    @PutMapping("/tham-so")
    public ThamSo capNhatThamSo(@Valid @RequestBody ThamSoUpdateDto req, HttpServletRequest request) {
        return quanLyHeThongService.capNhatThamSo(req, user(request));
    }

    @GetMapping("/nhat-ky")
    public List<Map<String, Object>> danhSachNhatKy(@RequestParam(value = "hanhDong", required = false) String hanhDong) {
        return quanLyHeThongService.danhSachNhatKy(hanhDong);
    }

    private AuthResponse user(HttpServletRequest request) {
        return (AuthResponse) request.getAttribute(AuthFilter.CURRENT_USER_ATTR);
    }
}
