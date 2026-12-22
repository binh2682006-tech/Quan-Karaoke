package com.anh10.karaoke.security;

import com.anh10.karaoke.config.AuthFilter;
import com.anh10.karaoke.dto.AuthResponse;
import com.anh10.karaoke.exception.ApiException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Arrays;

/**
 * Kiểm tra @RequireRoles trên Controller method theo vai trò của currentUser.
 */
@Component
public class RbacInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (!(handler instanceof HandlerMethod handlerMethod)) {
            return true;
        }
        RequireRoles requireRoles = handlerMethod.getMethodAnnotation(RequireRoles.class);
        if (requireRoles == null) {
            requireRoles = handlerMethod.getBeanType().getAnnotation(RequireRoles.class);
        }
        if (requireRoles == null) {
            return true;
        }

        AuthResponse currentUser = (AuthResponse) request.getAttribute(AuthFilter.CURRENT_USER_ATTR);
        if (currentUser == null || currentUser.getRole() == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Bạn cần đăng nhập để gọi chức năng này.");
        }
        boolean allowed = Arrays.asList(requireRoles.value()).contains(currentUser.getRole());
        if (!allowed) {
            throw new ApiException(HttpStatus.FORBIDDEN,
                    "Chức năng không thuộc phạm vi vai trò " + currentUser.getRole() + ".");
        }
        return true;
    }
}
