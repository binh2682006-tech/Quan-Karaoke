package com.anh10.karaoke.dto;

import com.anh10.karaoke.entity.ThongBao;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Dữ liệu thông báo trả về cho chuông thông báo và gói đồng bộ badge.
 */
public record ThongBaoDto(
        Integer maTB,
        String loaiSuKien,
        String noiDung,
        String maThamChieu,
        Boolean daDoc,
        LocalDateTime thoiGian
) {
    public static ThongBaoDto from(ThongBao tb) {
        return new ThongBaoDto(
                tb.getMaTB(),
                tb.getLoaiSuKien(),
                tb.getNoiDung(),
                tb.getMaThamChieu(),
                tb.getDaDoc(),
                tb.getThoiGian()
        );
    }

    public record DongBoDto(
            long unreadCount,
            Map<String, Long> badges,
            String lastEventTimestamp
    ) {
    }
}
