package com.anh10.karaoke.dto;

import java.util.List;

/**
 * Kết quả kiểm tra tồn kho giỏ dịch vụ của Nhân viên (MH08 - RB11).
 */
public record StockCheckResponse(
        boolean hopLe,
        List<String> loi,
        List<Line> chiTiet
) {

    public record Line(
            String maDichVu,
            String tenDichVu,
            int soLuongYeuCau,
            int soLuongTon,
            boolean duTon,
            String thongBao
    ) {
    }
}
