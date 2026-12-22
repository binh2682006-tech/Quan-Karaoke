package com.anh10.karaoke.dto;

import java.math.BigDecimal;

/**
 * Trạng thái màu của một phòng trên lưới đặt phòng theo khung giờ (MH07 - Tab 1).
 * maMau: AVAIL (xanh lá) | SINGING (xanh dương) | CONFLICT (vàng cam) | MAINT (xám/đỏ mờ).
 */
public record RoomSlotStatusDto(
        String maPhong,
        String tenPhong,
        String loaiPhong,
        Integer sucChua,
        BigDecimal giaTheoGio,
        boolean khaDung,
        String maMau,
        String nhanTrangThai,
        String lyDoChiTiet
) {

    public static final String MAU_AVAIL = "AVAIL";
    public static final String MAU_SINGING = "SINGING";
    public static final String MAU_CONFLICT = "CONFLICT";
    public static final String MAU_MAINT = "MAINT";
}
