package com.anh10.karaoke.service;

import com.anh10.karaoke.dto.ReportResponseDto;
import com.anh10.karaoke.entity.ChiTietHoaDon;
import com.anh10.karaoke.entity.DichVu;
import com.anh10.karaoke.entity.HoaDon;
import com.anh10.karaoke.entity.PhieuNhapHang;
import com.anh10.karaoke.exception.ApiException;
import com.anh10.karaoke.repository.ChiTietHoaDonRepository;
import com.anh10.karaoke.repository.HoaDonRepository;
import com.anh10.karaoke.repository.MasterRepositories.DichVuRepository;
import com.anh10.karaoke.repository.PhieuNhapHangRepository;
import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.BaseFont;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
@Transactional(readOnly = true)
public class BaoCaoThongKeService {

    private final HoaDonRepository hoaDonRepository;
    private final ChiTietHoaDonRepository chiTietHoaDonRepository;
    private final DichVuRepository dichVuRepository;
    private final PhieuNhapHangRepository phieuNhapHangRepository;
    private final ThamSoService thamSoService;

    public BaoCaoThongKeService(HoaDonRepository hoaDonRepository,
                                ChiTietHoaDonRepository chiTietHoaDonRepository,
                                DichVuRepository dichVuRepository,
                                PhieuNhapHangRepository phieuNhapHangRepository,
                                ThamSoService thamSoService) {
        this.hoaDonRepository = hoaDonRepository;
        this.chiTietHoaDonRepository = chiTietHoaDonRepository;
        this.dichVuRepository = dichVuRepository;
        this.phieuNhapHangRepository = phieuNhapHangRepository;
        this.thamSoService = thamSoService;
    }

    public ReportResponseDto layBaoCao(String loai, LocalDate tuNgay, LocalDate denNgay) {
        LocalDate den = denNgay != null ? denNgay : LocalDate.now();
        LocalDate tu = tuNgay != null ? tuNgay : den.minusDays(30);
        if (den.isBefore(tu)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Ngày kết thúc phải lớn hơn hoặc bằng ngày bắt đầu.");
        }
        String mode = (loai == null || loai.isBlank()) ? "REVENUE" : loai.trim().toUpperCase();
        return switch (mode) {
            case "SERVICES" -> baoCaoDichVu(tu, den);
            case "INVENTORY" -> baoCaoTonKho(tu, den);
            default -> baoCaoDoanhThu(tu, den);
        };
    }

    private ReportResponseDto baoCaoDoanhThu(LocalDate tu, LocalDate den) {
        List<HoaDon> dsHD = hoaDonRepository.findAllByOrderByNgayLapDescMaHoaDonDesc().stream()
                .filter(h -> !h.getNgayLap().isBefore(tu) && !h.getNgayLap().isAfter(den))
                .toList();

        if (dsHD.isEmpty()) {
            return new ReportResponseDto("REVENUE", "Báo cáo Doanh thu & Số giờ hát", tu, den,
                    false, List.of(), List.of(), List.of(), List.of());
        }

        BigDecimal tongDoanhThu = BigDecimal.ZERO;
        BigDecimal tongGio = BigDecimal.ZERO;
        BigDecimal tongDV = BigDecimal.ZERO;
        Map<String, BigDecimal> theoLoaiPhong = new LinkedHashMap<>();

        List<Map<String, Object>> rows = new ArrayList<>();
        for (HoaDon h : dsHD) {
            tongDoanhThu = tongDoanhThu.add(h.getTongTien());
            tongGio = tongGio.add(h.getSoGioLamTron());
            tongDV = tongDV.add(h.getTienDichVu());
            String loaiPhong = (h.getPhongHat() != null && h.getPhongHat().getLoaiPhong() != null)
                    ? h.getPhongHat().getLoaiPhong().getTenLoaiPhong() : "Khác";
            theoLoaiPhong.merge(loaiPhong, h.getTongTien(), BigDecimal::add);

            Map<String, Object> row = new LinkedHashMap<>();
            row.put("Mã HĐ", h.getMaHoaDon());
            row.put("Ngày lập", h.getNgayLap().toString());
            row.put("Phòng", h.getPhongHat() != null ? h.getPhongHat().getMaPhong() : "");
            row.put("Loại phòng", loaiPhong);
            row.put("Số giờ", h.getSoGioLamTron() + "h");
            row.put("Tiền giờ", fmtVnd(h.getTienGioHat()));
            row.put("Tiền dịch vụ", fmtVnd(h.getTienDichVu()));
            row.put("Thực thu", fmtVnd(h.getTongTien()));
            rows.add(row);
        }

        BigDecimal tb = tongDoanhThu.divide(BigDecimal.valueOf(dsHD.size()), 0, RoundingMode.HALF_UP);
        List<ReportResponseDto.KpiCard> kpis = List.of(
                new ReportResponseDto.KpiCard("Tổng doanh thu thực thu", fmtVnd(tongDoanhThu), dsHD.size() + " hóa đơn đã thanh toán", "blue"),
                new ReportResponseDto.KpiCard("Tổng số giờ hát", tongGio + " giờ", "Làm tròn theo tham số TS01", "cyan"),
                new ReportResponseDto.KpiCard("Doanh thu dịch vụ", fmtVnd(tongDV), "Đồ ăn, thức uống & trái cây", "green"),
                new ReportResponseDto.KpiCard("Trung bình / hóa đơn", fmtVnd(tb), "Kỳ " + tu + " → " + den, "amber")
        );

        BigDecimal maxVal = theoLoaiPhong.values().stream().max(BigDecimal::compareTo).orElse(BigDecimal.ONE);
        List<ReportResponseDto.ChartItem> chart = theoLoaiPhong.entrySet().stream()
                .map(e -> new ReportResponseDto.ChartItem(
                        e.getKey(),
                        e.getValue(),
                        fmtVnd(e.getValue()),
                        maxVal.compareTo(BigDecimal.ZERO) > 0
                                ? e.getValue().multiply(BigDecimal.valueOf(100)).divide(maxVal, 0, RoundingMode.HALF_UP).intValue()
                                : 0,
                        false
                )).toList();

        return new ReportResponseDto(
                "REVENUE", "Báo cáo Doanh thu & Số giờ hát", tu, den, true, kpis, chart,
                List.of("Mã HĐ", "Ngày lập", "Phòng", "Loại phòng", "Số giờ", "Tiền giờ", "Tiền dịch vụ", "Thực thu"),
                rows
        );
    }

    private ReportResponseDto baoCaoDichVu(LocalDate tu, LocalDate den) {
        List<HoaDon> dsHD = hoaDonRepository.findAllByOrderByNgayLapDescMaHoaDonDesc().stream()
                .filter(h -> !h.getNgayLap().isBefore(tu) && !h.getNgayLap().isAfter(den))
                .toList();

        Map<String, BigDecimal> slTheoMon = new LinkedHashMap<>();
        Map<String, BigDecimal> dtTheoMon = new LinkedHashMap<>();

        for (HoaDon h : dsHD) {
            for (ChiTietHoaDon ct : chiTietHoaDonRepository.findByHoaDon_MaHoaDon(h.getMaHoaDon())) {
                if ("DICH_VU".equalsIgnoreCase(ct.getLoaiChiTiet())) {
                    String ten = ct.getNoiDung();
                    slTheoMon.merge(ten, ct.getSoLuong(), BigDecimal::add);
                    dtTheoMon.merge(ten, ct.getThanhTien(), BigDecimal::add);
                }
            }
        }

        if (dtTheoMon.isEmpty()) {
            return new ReportResponseDto("SERVICES", "Báo cáo Dịch vụ bán ra theo mặt hàng", tu, den,
                    false, List.of(), List.of(), List.of(), List.of());
        }

        List<Map.Entry<String, BigDecimal>> sorted = dtTheoMon.entrySet().stream()
                .sorted((a, b) -> b.getValue().compareTo(a.getValue()))
                .toList();

        BigDecimal tongSL = slTheoMon.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal tongDT = dtTheoMon.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        String monBanChay = sorted.get(0).getKey();

        List<ReportResponseDto.KpiCard> kpis = List.of(
                new ReportResponseDto.KpiCard("Số mặt hàng phát sinh bán", sorted.size() + " món", "Trong kỳ báo cáo", "blue"),
                new ReportResponseDto.KpiCard("Tổng sản lượng bán", tongSL.stripTrailingZeros().toPlainString(), "Đơn vị lon/chai/phần/đĩa", "cyan"),
                new ReportResponseDto.KpiCard("Tổng doanh thu dịch vụ", fmtVnd(tongDT), "Từ các hóa đơn đã thu tiền", "green"),
                new ReportResponseDto.KpiCard("Món bán chạy nhất", monBanChay, fmtVnd(sorted.get(0).getValue()), "amber")
        );

        BigDecimal maxDT = sorted.get(0).getValue();
        List<ReportResponseDto.ChartItem> chart = sorted.stream()
                .limit(10)
                .map(e -> new ReportResponseDto.ChartItem(
                        e.getKey(),
                        e.getValue(),
                        fmtVnd(e.getValue()),
                        maxDT.compareTo(BigDecimal.ZERO) > 0
                                ? e.getValue().multiply(BigDecimal.valueOf(100)).divide(maxDT, 0, RoundingMode.HALF_UP).intValue()
                                : 0,
                        false
                )).toList();

        List<Map<String, Object>> rows = sorted.stream().map(e -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("Mặt hàng", e.getKey());
            m.put("Số lượng bán", slTheoMon.get(e.getKey()).stripTrailingZeros().toPlainString());
            m.put("Doanh thu", fmtVnd(e.getValue()));
            return m;
        }).toList();

        return new ReportResponseDto(
                "SERVICES", "Báo cáo Dịch vụ bán ra theo mặt hàng", tu, den, true, kpis, chart,
                List.of("Mặt hàng", "Số lượng bán", "Doanh thu"),
                rows
        );
    }

    private ReportResponseDto baoCaoTonKho(LocalDate tu, LocalDate den) {
        int nguong = thamSoService.getInt("TS10");
        List<DichVu> dsDV = dichVuRepository.findAll();
        List<PhieuNhapHang> dsPN = phieuNhapHangRepository.timDaDuyetTrongKhoang(
                NhapKhoWorkflowService.DA_NHAP_KHO,
                tu.atStartOfDay(),
                den.atTime(LocalTime.MAX)
        );

        BigDecimal tongChiPhiNhap = dsPN.stream()
                .map(PhieuNhapHang::getTongTienNhap)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        long sapHet = dsDV.stream().filter(d -> d.getSoLuongTon() <= nguong).count();

        List<ReportResponseDto.KpiCard> kpis = List.of(
                new ReportResponseDto.KpiCard("Tổng mặt hàng quản lý", dsDV.size() + " món", "Bao gồm Đang bán & Ngừng bán", "blue"),
                new ReportResponseDto.KpiCard("Mặt hàng tồn thấp / hết", sapHet + " món", "Ngưỡng cảnh báo ≤ " + nguong + " (TS10)", sapHet > 0 ? "red" : "green"),
                new ReportResponseDto.KpiCard("Phiếu nhập đã duyệt", dsPN.size() + " phiếu", "Chỉ tính phiếu Đã nhập kho", "cyan"),
                new ReportResponseDto.KpiCard("Tổng chi phí nhập hàng", fmtVnd(tongChiPhiNhap), "Kỳ " + tu + " → " + den, "amber")
        );

        int maxTon = dsDV.stream().mapToInt(DichVu::getSoLuongTon).max().orElse(1);
        if (maxTon <= 0) maxTon = 1;
        int finalMaxTon = maxTon;
        List<ReportResponseDto.ChartItem> chart = dsDV.stream()
                .sorted((a, b) -> Integer.compare(a.getSoLuongTon(), b.getSoLuongTon()))
                .map(d -> new ReportResponseDto.ChartItem(
                        d.getTenDichVu(),
                        BigDecimal.valueOf(d.getSoLuongTon()),
                        d.getSoLuongTon() + " tồn",
                        Math.round((d.getSoLuongTon() * 100f) / finalMaxTon),
                        d.getSoLuongTon() <= nguong
                )).toList();

        List<Map<String, Object>> rows = dsDV.stream()
                .sorted((a, b) -> Integer.compare(a.getSoLuongTon(), b.getSoLuongTon()))
                .map(d -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("Mã DV", d.getMaDichVu());
                    m.put("Tên mặt hàng", d.getTenDichVu());
                    m.put("Nhóm", d.getNhomDichVu() != null ? d.getNhomDichVu().getTenNhomDV() : "");
                    m.put("Tồn kho", d.getSoLuongTon());
                    m.put("Đơn giá bán", fmtVnd(d.getDonGiaBan()));
                    m.put("Cảnh báo", d.getSoLuongTon() == 0 ? "Hết hàng" : (d.getSoLuongTon() <= nguong ? "Sắp hết" : "Bình thường"));
                    return m;
                }).toList();

        return new ReportResponseDto(
                "INVENTORY", "Báo cáo Tình trạng tồn kho & Chi phí nhập hàng", tu, den, true, kpis, chart,
                List.of("Mã DV", "Tên mặt hàng", "Nhóm", "Tồn kho", "Đơn giá bán", "Cảnh báo"),
                rows
        );
    }

    public byte[] exportExcel(String loai, LocalDate tu, LocalDate den) {
        ReportResponseDto rp = layBaoCao(loai, tu, den);
        try (Workbook wb = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = wb.createSheet("BaoCao");

            CellStyle titleStyle = wb.createCellStyle();
            org.apache.poi.ss.usermodel.Font titleFont = wb.createFont();
            titleFont.setBold(true);
            titleFont.setFontHeightInPoints((short) 14);
            titleStyle.setFont(titleFont);

            CellStyle headerStyle = wb.createCellStyle();
            headerStyle.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setBorderBottom(BorderStyle.THIN);
            org.apache.poi.ss.usermodel.Font hdrFont = wb.createFont();
            hdrFont.setBold(true);
            hdrFont.setColor(IndexedColors.WHITE.getIndex());
            headerStyle.setFont(hdrFont);

            Row r0 = sheet.createRow(0);
            Cell c0 = r0.createCell(0);
            c0.setCellValue(rp.tieuDe() + " (" + rp.tuNgay() + " -> " + rp.denNgay() + ")");
            c0.setCellStyle(titleStyle);

            int rIdx = 2;
            Row hdr = sheet.createRow(rIdx++);
            for (int i = 0; i < rp.tableColumns().size(); i++) {
                Cell cell = hdr.createCell(i);
                cell.setCellValue(rp.tableColumns().get(i));
                cell.setCellStyle(headerStyle);
            }

            for (Map<String, Object> rowMap : rp.tableRows()) {
                Row row = sheet.createRow(rIdx++);
                for (int i = 0; i < rp.tableColumns().size(); i++) {
                    Object val = rowMap.get(rp.tableColumns().get(i));
                    row.createCell(i).setCellValue(val != null ? String.valueOf(val) : "");
                }
            }

            for (int i = 0; i < rp.tableColumns().size(); i++) {
                sheet.autoSizeColumn(i);
            }
            wb.write(out);
            return out.toByteArray();
        } catch (Exception e) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Không thể xuất file Excel: " + e.getMessage());
        }
    }

    public byte[] exportPdf(String loai, LocalDate tu, LocalDate den) {
        ReportResponseDto rp = layBaoCao(loai, tu, den);
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document doc = new Document(PageSize.A4.rotate(), 32, 32, 32, 32);
            PdfWriter.getInstance(doc, out);
            doc.open();

            BaseFont bf = loadUnicodeFont();
            Font fTitle = new Font(bf, 15, Font.BOLD, new Color(15, 41, 66));
            Font fSub = new Font(bf, 10, Font.NORMAL, new Color(71, 85, 105));
            Font fHdr = new Font(bf, 10, Font.BOLD, Color.WHITE);
            Font fCell = new Font(bf, 9.5f, Font.NORMAL, Color.BLACK);

            Paragraph pTitle = new Paragraph(rp.tieuDe().toUpperCase(), fTitle);
            pTitle.setAlignment(Element.ALIGN_CENTER);
            doc.add(pTitle);

            Paragraph pSub = new Paragraph("Kỳ báo cáo: " + rp.tuNgay() + " đến " + rp.denNgay(), fSub);
            pSub.setAlignment(Element.ALIGN_CENTER);
            pSub.setSpacingAfter(14);
            doc.add(pSub);

            if (!rp.coDuLieu() || rp.tableColumns().isEmpty()) {
                doc.add(new Paragraph("Không có dữ liệu trong khoảng thời gian đã chọn.", fCell));
            } else {
                PdfPTable table = new PdfPTable(rp.tableColumns().size());
                table.setWidthPercentage(100);
                for (String col : rp.tableColumns()) {
                    PdfPCell cell = new PdfPCell(new Phrase(col, fHdr));
                    cell.setBackgroundColor(new Color(15, 41, 66));
                    cell.setPadding(6);
                    table.addCell(cell);
                }
                for (Map<String, Object> rowMap : rp.tableRows()) {
                    for (String col : rp.tableColumns()) {
                        Object val = rowMap.get(col);
                        PdfPCell cell = new PdfPCell(new Phrase(val != null ? String.valueOf(val) : "", fCell));
                        cell.setPadding(5);
                        table.addCell(cell);
                    }
                }
                doc.add(table);
            }

            doc.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Không thể xuất file PDF: " + e.getMessage());
        }
    }

    public byte[] exportCsv(String loai, LocalDate tu, LocalDate den) {
        ReportResponseDto rp = layBaoCao(loai, tu, den);
        StringBuilder sb = new StringBuilder();
        sb.append('\uFEFF'); // UTF-8 BOM for Excel
        sb.append(String.join(",", rp.tableColumns().stream().map(this::csvEscape).toList())).append("\r\n");
        for (Map<String, Object> rowMap : rp.tableRows()) {
            List<String> vals = rp.tableColumns().stream()
                    .map(col -> csvEscape(rowMap.get(col) != null ? String.valueOf(rowMap.get(col)) : ""))
                    .toList();
            sb.append(String.join(",", vals)).append("\r\n");
        }
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    private BaseFont loadUnicodeFont() {
        String[] candidates = {
                "C:\\Windows\\Fonts\\arial.ttf",
                "C:\\Windows\\Fonts\\times.ttf",
                "/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf"
        };
        for (String path : candidates) {
            try {
                java.io.File f = new java.io.File(path);
                if (f.exists()) {
                    return BaseFont.createFont(path, BaseFont.IDENTITY_H, BaseFont.EMBEDDED);
                }
            } catch (Exception ignored) {
            }
        }
        try {
            return BaseFont.createFont(BaseFont.HELVETICA, BaseFont.CP1252, BaseFont.NOT_EMBEDDED);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private String csvEscape(String s) {
        if (s.contains(",") || s.contains("\"") || s.contains("\n")) {
            return "\"" + s.replace("\"", "\"\"") + "\"";
        }
        return s;
    }

    private String fmtVnd(BigDecimal value) {
        BigDecimal v = value != null ? value : BigDecimal.ZERO;
        NumberFormat nf = NumberFormat.getInstance(Locale.forLanguageTag("vi-VN"));
        return nf.format(v.setScale(0, RoundingMode.HALF_UP)) + " đ";
    }
}
