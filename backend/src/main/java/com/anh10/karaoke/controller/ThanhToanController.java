package com.anh10.karaoke.controller;

import com.anh10.karaoke.config.AuthFilter;
import com.anh10.karaoke.dto.AuthResponse;
import com.anh10.karaoke.dto.BillPreviewRequest;
import com.anh10.karaoke.dto.BillPreviewResponse;
import com.anh10.karaoke.dto.BillingOverviewResponse;
import com.anh10.karaoke.dto.CheckoutConfirmRequest;
import com.anh10.karaoke.dto.CheckoutResponse;
import com.anh10.karaoke.dto.InvoiceResponse;
import com.anh10.karaoke.exception.ApiException;
import com.anh10.karaoke.security.RequireRoles;
import com.anh10.karaoke.service.BillingCalculationService;
import com.anh10.karaoke.service.HoaDonCheckoutService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * REST Controller MH09 phần tính tiền (Phần 14) & chốt hóa đơn (Phần 16) –
 * chỉ Nhân viên (chặn Quản lý 403, RB13, RB14).
 */
@RestController
@RequireRoles({"NHAN_VIEN"})
public class ThanhToanController {

    private final BillingCalculationService billingCalculationService;
    private final HoaDonCheckoutService hoaDonCheckoutService;

    public ThanhToanController(BillingCalculationService billingCalculationService,
                               HoaDonCheckoutService hoaDonCheckoutService) {
        this.billingCalculationService = billingCalculationService;
        this.hoaDonCheckoutService = hoaDonCheckoutService;
    }

    @GetMapping("/api/nhan-vien/thanh-toan/phong-dang-hat")
    public BillingOverviewResponse layPhongDangHat() {
        return billingCalculationService.layTongQuan();
    }

    @PostMapping("/api/nhan-vien/thanh-toan/tam-tinh")
    public BillPreviewResponse tinhTamTinh(@Valid @RequestBody BillPreviewRequest req,
                                            HttpServletRequest request) {
        return billingCalculationService.tinhTamTinh(req, currentUser(request));
    }

    @PostMapping("/api/nhan-vien/thanh-toan/hoan-tat")
    public CheckoutResponse hoanTat(@Valid @RequestBody CheckoutConfirmRequest req,
                                    HttpServletRequest request) {
        return hoaDonCheckoutService.hoanTatThanhToan(req, currentUser(request));
    }

    @GetMapping("/api/nhan-vien/hoa-don/lich-su")
    public List<InvoiceResponse> lichSuHoaDon() {
        return hoaDonCheckoutService.layLichSuHoaDon();
    }

    @GetMapping("/api/nhan-vien/hoa-don/{maHD}/pdf")
    public ResponseEntity<byte[]> xuatPdf(@PathVariable String maHD) {
        byte[] pdf = hoaDonCheckoutService.xuatHoaDonPdf(maHD);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(ContentDisposition.attachment()
                .filename("HoaDon-" + maHD + ".pdf", StandardCharsets.UTF_8)
                .build());
        return new ResponseEntity<>(pdf, headers, HttpStatus.OK);
    }

    private AuthResponse currentUser(HttpServletRequest request) {
        AuthResponse currentUser = (AuthResponse) request.getAttribute(AuthFilter.CURRENT_USER_ATTR);
        if (currentUser == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Bạn cần đăng nhập để thao tác thanh toán.");
        }
        return currentUser;
    }
}
