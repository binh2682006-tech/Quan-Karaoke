package com.anh10.karaoke.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public record ReportResponseDto(
        String loaiBaoCao,
        String tieuDe,
        LocalDate tuNgay,
        LocalDate denNgay,
        boolean coDuLieu,
        List<KpiCard> kpis,
        List<ChartItem> chartItems,
        List<String> tableColumns,
        List<Map<String, Object>> tableRows
) {
    public record KpiCard(String label, String value, String sub, String tone) {
    }

    public record ChartItem(String label, BigDecimal value, String valueText, int percent, boolean isWarning) {
    }
}
