package com.anh10.karaoke.dto;

import java.util.List;
import java.util.Map;

/**
 * Cấu trúc phản hồi menu Sidebar động của user nội bộ.
 */
public record MenuDto(
        String role,
        List<NavGroup> navGroups,
        Map<String, Boolean> readOnly,
        Map<String, Long> badges
) {
    public record NavGroup(
            Integer maNhomCN,
            String title,
            String badge,
            List<MenuItem> items
    ) {
    }

    public record MenuItem(
            String maCN,
            String tenMenu,
            String duongDanUrl,
            String icon,
            String badgeKey,
            Boolean quyenXem,
            Boolean quyenThaoTac,
            Boolean readOnly
    ) {
    }
}
