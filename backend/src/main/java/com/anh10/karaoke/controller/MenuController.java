package com.anh10.karaoke.controller;

import com.anh10.karaoke.config.AuthFilter;
import com.anh10.karaoke.dto.AuthResponse;
import com.anh10.karaoke.dto.MenuDto;
import com.anh10.karaoke.entity.ChucNang;
import com.anh10.karaoke.entity.PhanQuyen;
import com.anh10.karaoke.exception.ApiException;
import com.anh10.karaoke.repository.PhanQuyenRepository;
import com.anh10.karaoke.repository.TaiKhoanRepository;
import com.anh10.karaoke.security.RequireRoles;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/menu")
public class MenuController {

    private final PhanQuyenRepository phanQuyenRepository;
    private final TaiKhoanRepository taiKhoanRepository;

    public MenuController(PhanQuyenRepository phanQuyenRepository, TaiKhoanRepository taiKhoanRepository) {
        this.phanQuyenRepository = phanQuyenRepository;
        this.taiKhoanRepository = taiKhoanRepository;
    }

    @GetMapping("/me")
    @RequireRoles({"NHAN_VIEN", "QUAN_LY"})
    public MenuDto layMenuCuaToi(HttpServletRequest request) {
        AuthResponse currentUser = (AuthResponse) request.getAttribute(AuthFilter.CURRENT_USER_ATTR);
        if (currentUser == null || currentUser.getRole() == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Bạn cần đăng nhập để xem menu.");
        }
        String role = currentUser.getRole();

        Integer maNhom = taiKhoanRepository.findById(currentUser.getMaTaiKhoan())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Tài khoản không tồn tại."))
                .getNhomNguoiDung().getMaNhom();

        List<PhanQuyen> quyenList = phanQuyenRepository.findQuyenXemTheoNhom(maNhom);

        Map<Integer, MenuDto.NavGroup> groups = new LinkedHashMap<>();
        Map<String, Boolean> readOnly = new LinkedHashMap<>();
        Map<String, Long> badges = new LinkedHashMap<>();
        badges.put("pendingBookings", 0L);
        badges.put("pendingOrders", 0L);
        badges.put("pendingComplaints", 0L);
        badges.put("pendingImports", 0L);

        for (PhanQuyen pq : quyenList) {
            ChucNang cn = pq.getChucNang();
            if (cn == null) {
                continue;
            }
            boolean isReadOnly = !Boolean.TRUE.equals(pq.getQuyenThaoTac());
            readOnly.put(cn.getDuongDanUrl(), isReadOnly);

            Integer maNhomHienThi = cn.getNhomChucNang().getMaNhomCN();
            String tenMenuHienThi = cn.getTenMenu();
            // Quản lý giám sát MH06 ở nhóm "Giám sát & Phê duyệt" với nhãn (Giám sát)
            if ("QUAN_LY".equals(role) && "MH06".equals(cn.getMaCN())) {
                maNhomHienThi = 2;
                tenMenuHienThi = cn.getTenMenu() + " (Giám sát)";
            }

            MenuDto.NavGroup group;
            if (groups.containsKey(maNhomHienThi)) {
                group = groups.get(maNhomHienThi);
            } else if (maNhomHienThi == 2 && "QUAN_LY".equals(role)) {
                group = new MenuDto.NavGroup(2, "Giám sát & Phê duyệt", "Quản lý", new ArrayList<>());
                groups.put(2, group);
            } else {
                group = new MenuDto.NavGroup(
                        cn.getNhomChucNang().getMaNhomCN(),
                        cn.getNhomChucNang().getTenNhomCN(),
                        cn.getNhomChucNang().getNhanVaiTro(),
                        new ArrayList<>()
                );
                groups.put(cn.getNhomChucNang().getMaNhomCN(), group);
            }

            group.items().add(new MenuDto.MenuItem(
                    cn.getMaCN(),
                    tenMenuHienThi,
                    cn.getDuongDanUrl(),
                    cn.getIcon(),
                    cn.getBadgeKey(),
                    pq.getQuyenXem(),
                    pq.getQuyenThaoTac(),
                    isReadOnly
            ));
        }

        // Đảm bảo nhóm Giám sát & Phê duyệt đứng trước nhóm Quản trị hệ thống
        List<MenuDto.NavGroup> navGroups = new ArrayList<>(groups.values());
        navGroups.sort((a, b) -> Integer.compare(a.maNhomCN(), b.maNhomCN()));

        return new MenuDto(role, navGroups, readOnly, badges);
    }
}
