package com.anh10.karaoke.controller;

import com.anh10.karaoke.config.AuthFilter;
import com.anh10.karaoke.dto.ApproveImportRequestDto;
import com.anh10.karaoke.dto.AuthResponse;
import com.anh10.karaoke.dto.CreateImportRequestDto;
import com.anh10.karaoke.dto.ImportSlipResponse;
import com.anh10.karaoke.security.RequireRoles;
import com.anh10.karaoke.service.NhapKhoWorkflowService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class NhapKhoController {

    private final NhapKhoWorkflowService nhapKhoWorkflowService;

    public NhapKhoController(NhapKhoWorkflowService nhapKhoWorkflowService) {
        this.nhapKhoWorkflowService = nhapKhoWorkflowService;
    }

    @GetMapping("/api/nhan-vien/nhap-hang")
    @RequireRoles({"NHAN_VIEN"})
    public Map<String, Object> tongQuanNhanVien() {
        return nhapKhoWorkflowService.layTongQuanNhanVien();
    }

    @PostMapping("/api/nhan-vien/nhap-hang/yeu-cau")
    @RequireRoles({"NHAN_VIEN"})
    public ImportSlipResponse lapYeuCau(@Valid @RequestBody CreateImportRequestDto req,
                                        HttpServletRequest request) {
        AuthResponse user = (AuthResponse) request.getAttribute(AuthFilter.CURRENT_USER_ATTR);
        return nhapKhoWorkflowService.nhanVienLapYeuCau(req, user);
    }

    @GetMapping("/api/quan-ly/nhap-hang")
    @RequireRoles({"QUAN_LY"})
    public Map<String, Object> tongQuanQuanLy() {
        return nhapKhoWorkflowService.layTongQuanQuanLy();
    }

    @PatchMapping("/api/quan-ly/nhap-hang/{maPhieu}/quyet-dinh")
    @RequireRoles({"QUAN_LY"})
    public ImportSlipResponse quyetDinh(@PathVariable("maPhieu") String maPhieu,
                                        @Valid @RequestBody ApproveImportRequestDto req,
                                        HttpServletRequest request) {
        AuthResponse user = (AuthResponse) request.getAttribute(AuthFilter.CURRENT_USER_ATTR);
        return nhapKhoWorkflowService.quanLyQuyetDinhPhieu(maPhieu, req, user);
    }
}
