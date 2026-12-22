package com.anh10.karaoke.controller;

import com.anh10.karaoke.config.AuthFilter;
import com.anh10.karaoke.dto.AuthResponse;
import com.anh10.karaoke.dto.ThongBaoDto;
import com.anh10.karaoke.exception.ApiException;
import com.anh10.karaoke.security.RequireRoles;
import com.anh10.karaoke.service.ThongBaoService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/thong-bao")
public class ThongBaoController {

    private final ThongBaoService thongBaoService;

    public ThongBaoController(ThongBaoService thongBaoService) {
        this.thongBaoService = thongBaoService;
    }

    /** Gói đồng bộ nhẹ cho HTTP Polling 4 giây: số chưa đọc, 4 badge Sidebar và mốc sự kiện mới nhất. */
    @GetMapping("/dong-bo")
    @RequireRoles({"KHACH_HANG", "NHAN_VIEN", "QUAN_LY"})
    public ThongBaoDto.DongBoDto dongBo(HttpServletRequest request) {
        return thongBaoService.layGoiDongBo(currentUser(request));
    }

    @GetMapping
    @RequireRoles({"KHACH_HANG", "NHAN_VIEN", "QUAN_LY"})
    public List<ThongBaoDto> danhSach(HttpServletRequest request) {
        return thongBaoService.layDanhSach(currentUser(request));
    }

    @PatchMapping("/{id}/read")
    @RequireRoles({"KHACH_HANG", "NHAN_VIEN", "QUAN_LY"})
    public Map<String, Object> danhDauDaDoc(@PathVariable("id") Integer id, HttpServletRequest request) {
        thongBaoService.danhDauDaDoc(id, currentUser(request));
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("message", "Đã đánh dấu thông báo là đã đọc.");
        res.put("maTB", id);
        return res;
    }

    @PatchMapping("/read-all")
    @RequireRoles({"KHACH_HANG", "NHAN_VIEN", "QUAN_LY"})
    public Map<String, Object> danhDauDaDocTatCa(HttpServletRequest request) {
        int soLuong = thongBaoService.danhDauDaDocTatCa(currentUser(request));
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("message", "Đã đánh dấu tất cả thông báo là đã đọc.");
        res.put("soLuong", soLuong);
        return res;
    }

    private AuthResponse currentUser(HttpServletRequest request) {
        AuthResponse currentUser = (AuthResponse) request.getAttribute(AuthFilter.CURRENT_USER_ATTR);
        if (currentUser == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Bạn cần đăng nhập để xem thông báo.");
        }
        return currentUser;
    }
}
