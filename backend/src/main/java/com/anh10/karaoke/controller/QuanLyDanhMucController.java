package com.anh10.karaoke.controller;

import com.anh10.karaoke.config.AuthFilter;
import com.anh10.karaoke.dto.AuthResponse;
import com.anh10.karaoke.dto.RoomUpsertRequest;
import com.anh10.karaoke.dto.ServiceUpsertRequest;
import com.anh10.karaoke.security.RequireRoles;
import com.anh10.karaoke.service.QuanLyDanhMucService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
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
public class QuanLyDanhMucController {

    private final QuanLyDanhMucService quanLyDanhMucService;

    public QuanLyDanhMucController(QuanLyDanhMucService quanLyDanhMucService) {
        this.quanLyDanhMucService = quanLyDanhMucService;
    }

    @GetMapping("/phong")
    public List<Map<String, Object>> danhSachPhong(@RequestParam(value = "q", required = false) String q) {
        return quanLyDanhMucService.danhSachPhong(q);
    }

    @PostMapping("/phong")
    public Map<String, Object> themPhong(@Valid @RequestBody RoomUpsertRequest req, HttpServletRequest request) {
        return quanLyDanhMucService.themPhong(req, user(request));
    }

    @PutMapping("/phong/{maPhong}")
    public Map<String, Object> suaPhong(@PathVariable("maPhong") String maPhong,
                                        @Valid @RequestBody RoomUpsertRequest req,
                                        HttpServletRequest request) {
        return quanLyDanhMucService.suaPhong(maPhong, req, user(request));
    }

    @DeleteMapping("/phong/{maPhong}")
    public Map<String, Object> xoaPhong(@PathVariable("maPhong") String maPhong, HttpServletRequest request) {
        return quanLyDanhMucService.xoaPhong(maPhong, user(request));
    }

    @GetMapping("/dich-vu")
    public List<Map<String, Object>> danhSachDichVu(@RequestParam(value = "nhom", required = false) String nhom) {
        return quanLyDanhMucService.danhSachDichVu(nhom);
    }

    @PostMapping("/dich-vu")
    public Map<String, Object> themDichVu(@Valid @RequestBody ServiceUpsertRequest req, HttpServletRequest request) {
        return quanLyDanhMucService.themDichVu(req, user(request));
    }

    @PutMapping("/dich-vu/{maDV}")
    public Map<String, Object> suaDichVu(@PathVariable("maDV") String maDV,
                                         @Valid @RequestBody ServiceUpsertRequest req,
                                         HttpServletRequest request) {
        return quanLyDanhMucService.suaDichVu(maDV, req, user(request));
    }

    @PatchMapping("/dich-vu/{maDV}/trang-thai")
    public Map<String, Object> doiTrangThaiDichVu(@PathVariable("maDV") String maDV,
                                                  @RequestBody(required = false) Map<String, String> body,
                                                  HttpServletRequest request) {
        String trangThai = body != null ? body.get("trangThai") : null;
        return quanLyDanhMucService.doiTrangThaiDichVu(maDV, trangThai, user(request));
    }

    @DeleteMapping("/dich-vu/{maDV}")
    public Map<String, Object> xoaDichVu(@PathVariable("maDV") String maDV, HttpServletRequest request) {
        return quanLyDanhMucService.xoaDichVu(maDV, user(request));
    }

    private AuthResponse user(HttpServletRequest request) {
        return (AuthResponse) request.getAttribute(AuthFilter.CURRENT_USER_ATTR);
    }
}
