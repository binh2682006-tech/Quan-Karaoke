package com.anh10.karaoke.controller;

import com.anh10.karaoke.dto.ReportResponseDto;
import com.anh10.karaoke.security.RequireRoles;
import com.anh10.karaoke.service.BaoCaoThongKeService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/quan-ly/bao-cao")
@RequireRoles({"QUAN_LY"})
public class BaoCaoController {

    private final BaoCaoThongKeService baoCaoThongKeService;

    public BaoCaoController(BaoCaoThongKeService baoCaoThongKeService) {
        this.baoCaoThongKeService = baoCaoThongKeService;
    }

    @GetMapping
    public ReportResponseDto xemBaoCao(
            @RequestParam(value = "loai", defaultValue = "REVENUE") String loai,
            @RequestParam(value = "tuNgay", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tuNgay,
            @RequestParam(value = "denNgay", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate denNgay) {
        return baoCaoThongKeService.layBaoCao(loai, tuNgay, denNgay);
    }

    @GetMapping("/export")
    public ResponseEntity<byte[]> exportBaoCao(
            @RequestParam(value = "loai", defaultValue = "REVENUE") String loai,
            @RequestParam(value = "format", defaultValue = "xlsx") String format,
            @RequestParam(value = "tuNgay", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate tuNgay,
            @RequestParam(value = "denNgay", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate denNgay) {
        String fmt = format.trim().toLowerCase();
        String baseName = "bao-cao-" + loai.toLowerCase();
        return switch (fmt) {
            case "pdf" -> ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + baseName + ".pdf\"")
                    .contentType(MediaType.APPLICATION_PDF)
                    .body(baoCaoThongKeService.exportPdf(loai, tuNgay, denNgay));
            case "csv" -> ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + baseName + ".csv\"")
                    .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                    .body(baoCaoThongKeService.exportCsv(loai, tuNgay, denNgay));
            default -> ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + baseName + ".xlsx\"")
                    .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                    .body(baoCaoThongKeService.exportExcel(loai, tuNgay, denNgay));
        };
    }
}
