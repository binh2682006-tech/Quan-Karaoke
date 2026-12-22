package com.anh10.karaoke.controller;

import com.anh10.karaoke.dto.PublicCatalogResponse;
import com.anh10.karaoke.dto.PublicCatalogResponse.PhongDto;
import com.anh10.karaoke.service.TraCuuService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST Controller công khai cho trang chủ MH01 (không yêu cầu token đăng nhập).
 */
@RestController
@RequestMapping("/api/public")
public class PublicTraCuuController {

    private final TraCuuService traCuuService;

    public PublicTraCuuController(TraCuuService traCuuService) {
        this.traCuuService = traCuuService;
    }

    @GetMapping("/tra-cuu")
    public PublicCatalogResponse traCuu(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String nhom) {
        return traCuuService.traCuu(keyword, nhom);
    }

    @GetMapping("/phong/{maPhong}")
    public PhongDto chiTietPhong(@PathVariable String maPhong) {
        return traCuuService.layChiTietPhong(maPhong);
    }
}
