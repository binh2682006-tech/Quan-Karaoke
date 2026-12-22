package com.anh10.karaoke.dto;

import java.util.List;

/**
 * Dữ liệu tổng quan MH10: khiếu nại đang chờ xử lý, lịch sử đã giải quyết và 3 chỉ số KPI.
 */
public record ComplaintOverviewResponse(
        List<ComplaintResponse> choXuLy,
        List<ComplaintResponse> lichSu,
        long soChoXuLy,
        long soDaChapNhan,
        long soDaTuChoi
) {
}
