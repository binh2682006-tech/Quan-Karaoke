package com.anh10.karaoke.config;

import com.anh10.karaoke.dto.AuthResponse;
import com.anh10.karaoke.entity.PhienDangNhap;
import com.anh10.karaoke.entity.TaiKhoan;
import com.anh10.karaoke.repository.PhienDangNhapRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;

/**
 * Bộ lọc xác thực Bearer Token lưu trong bảng PHIENDANGNHAP.
 * Gắn currentUser (AuthResponse) vào request attribute khi phiên hợp lệ.
 */
@Component
public class AuthFilter extends OncePerRequestFilter {

    public static final String CURRENT_USER_ATTR = "currentUser";
    public static final String TOKEN_ATTR = "sessionToken";

    private static final String[] PUBLIC_PREFIXES = {
            "/api/auth/login",
            "/api/auth/register",
            "/api/public/",
            "/api/danh-muc/"
    };

    private final PhienDangNhapRepository phienDangNhapRepository;

    public AuthFilter(PhienDangNhapRepository phienDangNhapRepository) {
        this.phienDangNhapRepository = phienDangNhapRepository;
    }

    private String path(HttpServletRequest request) {
        String uri = request.getRequestURI();
        String ctx = request.getContextPath();
        if (ctx != null && !ctx.isEmpty() && uri.startsWith(ctx)) {
            uri = uri.substring(ctx.length());
        }
        return uri;
    }

    private boolean isPublic(String path) {
        for (String prefix : PUBLIC_PREFIXES) {
            if (path.equals(prefix) || path.startsWith(prefix)) {
                return true;
            }
        }
        return false;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        String path = path(request);
        if (!path.startsWith("/api/")) {
            return true;
        }
        return isPublic(path);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            writeUnauthorized(response, "Thiếu token xác thực. Vui lòng đăng nhập.");
            return;
        }
        String token = header.substring(7).trim();
        if (token.isEmpty()) {
            writeUnauthorized(response, "Token xác thực không hợp lệ.");
            return;
        }

        PhienDangNhap phien = phienDangNhapRepository.findByToken(token).orElse(null);
        if (phien == null) {
            writeUnauthorized(response, "Phiên đăng nhập không tồn tại hoặc đã đăng xuất.");
            return;
        }
        if (phien.getHetHanLuc() == null || !phien.getHetHanLuc().isAfter(LocalDateTime.now())) {
            writeUnauthorized(response, "Phiên đăng nhập đã hết hạn. Vui lòng đăng nhập lại.");
            return;
        }

        TaiKhoan tk = phien.getTaiKhoan();
        if (tk == null || !"Hoạt động".equals(tk.getTrangThai())) {
            writeUnauthorized(response, "Tài khoản đã bị khóa. Vui lòng liên hệ Quản lý.");
            return;
        }

        AuthResponse currentUser = AuthResponse.from(tk, token);
        request.setAttribute(CURRENT_USER_ATTR, currentUser);
        request.setAttribute(TOKEN_ATTR, token);
        chain.doFilter(request, response);
    }

    private void writeUnauthorized(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType("application/json;charset=UTF-8");
        String escaped = message.replace("\\", "\\\\").replace("\"", "\\\"");
        String json = "{\"status\":401,\"message\":\"" + escaped + "\",\"errors\":{},\"timestamp\":\""
                + OffsetDateTime.now() + "\"}";
        response.getWriter().write(json);
    }
}
