package com.anh10.karaoke.service;

import com.anh10.karaoke.dto.AuthResponse;
import com.anh10.karaoke.dto.BillPreviewRequest;
import com.anh10.karaoke.dto.BillPreviewResponse;
import com.anh10.karaoke.dto.BillPreviewResponse.ServiceLine;
import com.anh10.karaoke.dto.CheckoutConfirmRequest;
import com.anh10.karaoke.dto.CheckoutResponse;
import com.anh10.karaoke.dto.InvoiceResponse;
import com.anh10.karaoke.entity.ChiTietHoaDon;
import com.anh10.karaoke.entity.HangThanhVien;
import com.anh10.karaoke.entity.HoaDon;
import com.anh10.karaoke.entity.KhachHang;
import com.anh10.karaoke.entity.NhanVien;
import com.anh10.karaoke.entity.PhienPhong;
import com.anh10.karaoke.entity.PhieuDatPhong;
import com.anh10.karaoke.entity.PhieuGoiDichVu;
import com.anh10.karaoke.entity.PhongHat;
import com.anh10.karaoke.entity.ThanhToan;
import com.anh10.karaoke.entity.UuDai;
import com.anh10.karaoke.exception.ApiException;
import com.anh10.karaoke.repository.ChiTietHoaDonRepository;
import com.anh10.karaoke.repository.HoaDonRepository;
import com.anh10.karaoke.repository.KhieuNaiRepository;
import com.anh10.karaoke.repository.MasterRepositories.HangThanhVienRepository;
import com.anh10.karaoke.repository.MasterRepositories.PhongHatRepository;
import com.anh10.karaoke.repository.MasterRepositories.UuDaiRepository;
import com.anh10.karaoke.repository.NhanVienRepository;
import com.anh10.karaoke.repository.PhienPhongRepository;
import com.anh10.karaoke.repository.PhieuDatPhongRepository;
import com.anh10.karaoke.repository.PhieuGoiDichVuRepository;
import com.anh10.karaoke.repository.ThanhToanRepository;
import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.BaseFont;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Service chốt thanh toán MH09 (Phần 16): kiểm tra khiếu nại treo, lưu HOADON / CHITIETHOADON / THANHTOAN,
 * tích điểm & nâng hạng thành viên theo TS07/TS08/TS09, đóng phiên phòng, chuyển phòng sang Đang dọn
 * và xuất PDF hóa đơn bằng OpenPDF.
 */
@Service
public class HoaDonCheckoutService {

    public static final String DA_THANH_TOAN = "Đã thanh toán";
    public static final String DA_GIAO = "Đã giao";
    public static final String DA_HUY = "Đã hủy";
    public static final String DANG_DON = "Đang dọn";
    public static final String DA_NHAN_PHONG = "Đã nhận phòng";
    public static final String DA_TRA_PHONG = "Đã trả phòng";
    public static final String HOAT_DONG = "Hoạt động";
    private static final String GHI_CHU_TU_DONG_HUY = "Tự động hủy do phòng đã thanh toán kết thúc phiên";
    public static final String PTTT_TIEN_MAT = "Tiền mặt";
    public static final String PTTT_CHUYEN_KHOAN = "Chuyển khoản/QR";
    private static final int MA_HD_MAX = 9999;
    private static final DateTimeFormatter GIO_FORMAT = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter NGAY_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final BillingCalculationService billingCalculationService;
    private final PhongHatRepository phongHatRepository;
    private final PhienPhongRepository phienPhongRepository;
    private final PhieuDatPhongRepository phieuDatPhongRepository;
    private final PhieuGoiDichVuRepository phieuGoiDichVuRepository;
    private final HoaDonRepository hoaDonRepository;
    private final ChiTietHoaDonRepository chiTietHoaDonRepository;
    private final ThanhToanRepository thanhToanRepository;
    private final UuDaiRepository uuDaiRepository;
    private final HangThanhVienRepository hangThanhVienRepository;
    private final NhanVienRepository nhanVienRepository;
    private final KhieuNaiRepository khieuNaiRepository;
    private final ThamSoService thamSoService;
    private final NhatKyService nhatKyService;
    private final ThongBaoService thongBaoService;

    public HoaDonCheckoutService(BillingCalculationService billingCalculationService,
                                 PhongHatRepository phongHatRepository,
                                 PhienPhongRepository phienPhongRepository,
                                 PhieuDatPhongRepository phieuDatPhongRepository,
                                 PhieuGoiDichVuRepository phieuGoiDichVuRepository,
                                 HoaDonRepository hoaDonRepository,
                                 ChiTietHoaDonRepository chiTietHoaDonRepository,
                                 ThanhToanRepository thanhToanRepository,
                                 UuDaiRepository uuDaiRepository,
                                 HangThanhVienRepository hangThanhVienRepository,
                                 NhanVienRepository nhanVienRepository,
                                 KhieuNaiRepository khieuNaiRepository,
                                 ThamSoService thamSoService,
                                 NhatKyService nhatKyService,
                                 ThongBaoService thongBaoService) {
        this.billingCalculationService = billingCalculationService;
        this.phongHatRepository = phongHatRepository;
        this.phienPhongRepository = phienPhongRepository;
        this.phieuDatPhongRepository = phieuDatPhongRepository;
        this.phieuGoiDichVuRepository = phieuGoiDichVuRepository;
        this.hoaDonRepository = hoaDonRepository;
        this.chiTietHoaDonRepository = chiTietHoaDonRepository;
        this.thanhToanRepository = thanhToanRepository;
        this.uuDaiRepository = uuDaiRepository;
        this.hangThanhVienRepository = hangThanhVienRepository;
        this.nhanVienRepository = nhanVienRepository;
        this.khieuNaiRepository = khieuNaiRepository;
        this.thamSoService = thamSoService;
        this.nhatKyService = nhatKyService;
        this.thongBaoService = thongBaoService;
    }

    /** Chốt thu tiền & lập hóa đơn cho phòng đang hát. */
    @Transactional
    public CheckoutResponse hoanTatThanhToan(CheckoutConfirmRequest req, AuthResponse currentUser) {
        NhanVien nhanVien = requireNhanVien(currentUser);
        String phuongThuc = req.getPhuongThuc() == null ? "" : req.getPhuongThuc().trim();
        if (!PTTT_TIEN_MAT.equals(phuongThuc) && !PTTT_CHUYEN_KHOAN.equals(phuongThuc)) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Phương thức thanh toán không hợp lệ. Chỉ chấp nhận: Tiền mặt hoặc Chuyển khoản/QR.");
        }

        String maPhong = req.getMaPhong() == null ? "" : req.getMaPhong().trim();
        PhongHat phong = phongHatRepository.khoaTheoMaPhong(maPhong)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,
                        "Không tìm thấy phòng: " + maPhong));
        PhienPhong phien = phienPhongRepository
                .findByPhongHat_MaPhongAndDangMoTrue(phong.getMaPhong())
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST,
                        "Phòng " + maPhong + " chưa có phiên hát đang mở để thanh toán."));

        if (khieuNaiRepository.existsByPhienPhong_MaPhienPhongAndTrangThai(
                phien.getMaPhienPhong(), KhieuNaiService.CHO_XU_LY)) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Phòng " + maPhong + " đang có khiếu nại chờ Quản lý xử lý. Không thể lập hóa đơn trước khi Quản lý phê duyệt.");
        }

        // Tính lại hóa đơn từ động cơ chuẩn duy nhất (RB14)
        BillPreviewRequest previewReq = new BillPreviewRequest();
        previewReq.setMaPhong(maPhong);
        previewReq.setGioVao(req.getGioVao());
        previewReq.setGioRa(req.getGioRa());
        previewReq.setMaKhungGio(req.getMaKhungGio());
        previewReq.setMaUuDai(req.getMaUuDai());
        BillPreviewResponse bill = billingCalculationService.tinhTamTinh(previewReq, currentUser);

        LocalTime gioVao = LocalTime.parse(bill.gioVao());
        LocalTime gioRa = LocalTime.parse(bill.gioRa());

        KhachHang khachHang = phien.getKhachHang();
        String hangTruoc = bill.hangThanhVien();
        String maHangTruoc = khachHang != null && khachHang.getHangThanhVien() != null
                ? khachHang.getHangThanhVien().getMaHang() : null;

        // 1. Lưu HOADON
        HoaDon hoaDon = new HoaDon();
        hoaDon.setMaHoaDon(sinhMaHoaDon());
        hoaDon.setNgayLap(LocalDate.now());
        hoaDon.setGioVao(gioVao);
        hoaDon.setGioRa(gioRa);
        hoaDon.setSoGioLamTron(bill.soGioLamTron());
        hoaDon.setTienGioHat(bill.tienGioHat());
        hoaDon.setTienDichVu(bill.tienDichVu());
        hoaDon.setTienUuDai(bill.tongUuDai());
        hoaDon.setTienCoc(bill.tienCoc());
        hoaDon.setTongTien(bill.tongThanhToan());
        hoaDon.setDiemCong(bill.diemCongDuKien());
        hoaDon.setTrangThai(DA_THANH_TOAN);
        hoaDon.setPhongHat(phong);
        hoaDon.setPhienPhong(phien);
        hoaDon.setPhieuDatPhong(phien.getPhieuDatPhong());
        hoaDon.setKhachHang(khachHang);
        UuDai uuDai = null;
        if (bill.maUuDai() != null) {
            uuDai = uuDaiRepository.findById(bill.maUuDai()).orElse(null);
        }
        hoaDon.setUuDai(uuDai);
        hoaDon.setNhanVienLap(nhanVien);
        hoaDon = hoaDonRepository.save(hoaDon);

        // 2. Lưu CHITIETHOADON: dòng giờ hát + các dòng dịch vụ
        ChiTietHoaDon dongGio = new ChiTietHoaDon();
        dongGio.setHoaDon(hoaDon);
        dongGio.setLoaiChiTiet("GIO_HAT");
        dongGio.setNoiDung("Tiền giờ hát " + bill.gioVao() + " - " + bill.gioRa()
                + " (" + bill.soGioLamTron().stripTrailingZeros().toPlainString() + " giờ)");
        dongGio.setSoLuong(bill.soGioLamTron());
        dongGio.setDonGia(bill.donGiaGioApDung());
        dongGio.setThanhTien(bill.tienGioHat());
        chiTietHoaDonRepository.save(dongGio);

        for (ServiceLine line : bill.dichVuChiTiet()) {
            ChiTietHoaDon ct = new ChiTietHoaDon();
            ct.setHoaDon(hoaDon);
            ct.setLoaiChiTiet("DICH_VU");
            ct.setNoiDung(line.tenDichVu() == null ? "Dịch vụ" : line.tenDichVu());
            ct.setSoLuong(BigDecimal.valueOf(line.soLuong()));
            ct.setDonGia(line.donGia());
            ct.setThanhTien(line.thanhTien());
            chiTietHoaDonRepository.save(ct);
        }

        // 3. Lưu THANHTOAN
        String maGiaoDich = req.getMaGiaoDich() == null ? "" : req.getMaGiaoDich().trim();
        if (PTTT_CHUYEN_KHOAN.equals(phuongThuc) && maGiaoDich.isEmpty()) {
            maGiaoDich = "QR-" + System.currentTimeMillis() % 1_000_000;
        }
        ThanhToan thanhToan = new ThanhToan();
        thanhToan.setHoaDon(hoaDon);
        thanhToan.setThoiGianTT(LocalDateTime.now());
        thanhToan.setSoTien(bill.tongThanhToan());
        thanhToan.setPhuongThuc(phuongThuc);
        thanhToan.setMaGiaoDich(maGiaoDich.isEmpty() ? null : maGiaoDich);
        thanhToan.setTrangThai("Thành công");
        thanhToanRepository.save(thanhToan);

        // 4. Chốt phiếu gọi món của phiên: Đã giao -> Đã thanh toán; phiếu còn chưa giao -> tự động Đã hủy
        int soPhieuTuDongHuy = 0;
        for (PhieuGoiDichVu p : phieuGoiDichVuRepository
                .findByPhienPhong_MaPhienPhongOrderByThoiGianGoiDesc(phien.getMaPhienPhong())) {
            String trangThaiPhieuCu = p.getTrangThai();
            if (DA_GIAO.equals(trangThaiPhieuCu)) {
                p.setTrangThai(DA_THANH_TOAN);
                phieuGoiDichVuRepository.save(p);
            } else if (!DA_THANH_TOAN.equals(trangThaiPhieuCu) && !DA_HUY.equals(trangThaiPhieuCu)) {
                p.setTrangThai(DA_HUY);
                String ghiChuCu = p.getGhiChu();
                String ghiChuMoi = (ghiChuCu == null || ghiChuCu.isBlank())
                        ? GHI_CHU_TU_DONG_HUY : ghiChuCu + " | " + GHI_CHU_TU_DONG_HUY;
                p.setGhiChu(ghiChuMoi.length() > 255 ? ghiChuMoi.substring(0, 255) : ghiChuMoi);
                phieuGoiDichVuRepository.save(p);

                thongBaoService.danhDauDaDocTheoThamChieu(ThongBaoService.GOI_MON_MOI, p.getMaPhieuGoi());
                nhatKyService.ghi(currentUser, "TU_DONG_HUY_GOI_DICH_VU", "PHIEUGOIDICHVU",
                        p.getMaPhieuGoi(),
                        "Hệ thống tự động hủy phiếu gọi dịch vụ " + p.getMaPhieuGoi()
                                + " (trạng thái cũ: " + trangThaiPhieuCu + ") do phòng " + maPhong
                                + " đã thanh toán kết thúc phiên.");
                soPhieuTuDongHuy++;
            }
        }

        // 5. Tích điểm & tự động nâng hạng thành viên theo TS07/TS08/TS09
        String hangMoi = hangTruoc;
        Integer diemTichLuyMoi = null;
        boolean nangHang = false;
        if (khachHang != null) {
            int diemCu = khachHang.getDiemTichLuy() == null ? 0 : khachHang.getDiemTichLuy();
            int diemCong = bill.diemCongDuKien() == null ? 0 : bill.diemCongDuKien();
            int diemMoi = diemCu + diemCong;
            khachHang.setDiemTichLuy(diemMoi);
            diemTichLuyMoi = diemMoi;

            String maHangMoi = xetNangHang(maHangTruoc, diemMoi);
            if (maHangMoi != null && !maHangMoi.equals(maHangTruoc)) {
                HangThanhVien hang = hangThanhVienRepository.findById(maHangMoi).orElse(null);
                if (hang != null) {
                    khachHang.setHangThanhVien(hang);
                    hangMoi = hang.getTenHang();
                    nangHang = true;
                }
            }
        }

        // 6. Đóng phiên phòng, cập nhật phiếu đặt & chuyển phòng sang Đang dọn
        phien.setDangMo(false);
        phienPhongRepository.save(phien);

        PhieuDatPhong phieuDat = phien.getPhieuDatPhong();
        if (phieuDat != null && DA_NHAN_PHONG.equals(phieuDat.getTrangThai())) {
            phieuDat.setTrangThai(DA_TRA_PHONG);
            phieuDatPhongRepository.save(phieuDat);
        }

        phong.setTrangThai(DANG_DON);
        phong.setCapNhatLuc(LocalDateTime.now());
        phongHatRepository.save(phong);

        // Gửi thông báo kết thúc phiên cho khách hàng (nếu có tài khoản)
        if (khachHang != null && khachHang.getMaKH() != null) {
            thongBaoService.guiChoKhachHang(
                    khachHang.getMaKH(),
                    ThongBaoService.KET_THUC_PHONG,
                    "Phiên phòng " + phien.getMaPhienCode() + " (phòng " + maPhong
                            + ") đã kết thúc. Hóa đơn " + hoaDon.getMaHoaDon()
                            + " đã thanh toán, tổng " + fmtTien(bill.tongThanhToan())
                            + ". Cảm ơn quý khách!",
                    hoaDon.getMaHoaDon());
        }

        // 7. Nhật ký kiểm toán
        nhatKyService.ghi(currentUser, "CHOT_THANH_TOAN", "HOADON", hoaDon.getMaHoaDon(),
                "Nhân viên " + nhanVien.getMaNV() + " chốt hóa đơn " + hoaDon.getMaHoaDon()
                        + " phòng " + maPhong + " (" + phuongThuc + "), tổng "
                        + bill.tongThanhToan().toPlainString() + "đ, cộng " + bill.diemCongDuKien()
                        + " điểm, chuyển phòng sang Đang dọn"
                        + (soPhieuTuDongHuy > 0
                                ? ", tự động hủy " + soPhieuTuDongHuy + " phiếu dịch vụ chưa giao."
                                : "."));

        return new CheckoutResponse(
                hoaDon.getMaHoaDon(),
                phong.getMaPhong(),
                phien.getMaPhienCode(),
                hoaDon.getNgayLap(),
                bill.gioVao(),
                bill.gioRa(),
                bill.soGioLamTron(),
                bill.tienGioHat(),
                bill.tienDichVu(),
                bill.tongUuDai(),
                bill.tienCoc(),
                bill.tongThanhToan(),
                bill.diemCongDuKien(),
                phuongThuc,
                thanhToan.getMaGiaoDich(),
                bill.tenKhach(),
                hangTruoc,
                hangMoi,
                diemTichLuyMoi,
                nangHang,
                hoaDon.getTrangThai());
    }

    /** 6 hóa đơn hoàn tất gần nhất cho bảng lịch sử MH09. */
    @Transactional(readOnly = true)
    public List<InvoiceResponse> layLichSuHoaDon() {
        List<InvoiceResponse> ketQua = new ArrayList<>();
        for (HoaDon hd : hoaDonRepository.findAllByOrderByNgayLapDescMaHoaDonDesc()) {
            if (ketQua.size() >= 6) {
                break;
            }
            ThanhToan tt = thanhToanRepository.findByHoaDon_MaHoaDon(hd.getMaHoaDon())
                    .stream().findFirst().orElse(null);
            String tenKhach = "Khách vãng lai";
            String hang = null;
            if (hd.getKhachHang() != null) {
                tenKhach = hd.getKhachHang().getHoTen();
                hang = hd.getKhachHang().getHangThanhVien() == null
                        ? null : hd.getKhachHang().getHangThanhVien().getTenHang();
            } else if (hd.getPhienPhong() != null) {
                tenKhach = hd.getPhienPhong().getTenKhach();
                hang = hd.getPhienPhong().getHangThanhVienSnapshot();
            }
            ketQua.add(new InvoiceResponse(
                    hd.getMaHoaDon(),
                    hd.getNgayLap(),
                    hd.getGioVao(),
                    hd.getGioRa(),
                    hd.getSoGioLamTron(),
                    hd.getPhongHat() == null ? null : hd.getPhongHat().getMaPhong(),
                    hd.getPhongHat() == null ? null : hd.getPhongHat().getTenPhong(),
                    tenKhach,
                    hang,
                    hd.getTongTien(),
                    tt == null ? null : tt.getPhuongThuc(),
                    tt == null ? null : tt.getMaGiaoDich(),
                    hd.getNhanVienLap() == null ? null : hd.getNhanVienLap().getHoTen(),
                    hd.getDiemCong(),
                    hd.getTrangThai()));
        }
        return ketQua;
    }

    /** Xuất file PDF hóa đơn (OpenPDF, khổ A5, font hỗ trợ tiếng Việt). */
    @Transactional(readOnly = true)
    public byte[] xuatHoaDonPdf(String maHoaDon) {
        String ma = maHoaDon == null ? "" : maHoaDon.trim();
        HoaDon hd = hoaDonRepository.findById(ma)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,
                        "Không tìm thấy hóa đơn: " + ma));
        List<ChiTietHoaDon> chiTiets = chiTietHoaDonRepository.findByHoaDon_MaHoaDon(hd.getMaHoaDon());
        ThanhToan tt = thanhToanRepository.findByHoaDon_MaHoaDon(hd.getMaHoaDon())
                .stream().findFirst().orElse(null);

        String tenKhach = "Khách vãng lai";
        String hang = "";
        if (hd.getKhachHang() != null) {
            tenKhach = hd.getKhachHang().getHoTen();
            if (hd.getKhachHang().getHangThanhVien() != null) {
                hang = " - Hạng " + hd.getKhachHang().getHangThanhVien().getTenHang();
            }
        } else if (hd.getPhienPhong() != null) {
            tenKhach = hd.getPhienPhong().getTenKhach();
            if (hd.getPhienPhong().getHangThanhVienSnapshot() != null) {
                hang = " - Hạng " + hd.getPhienPhong().getHangThanhVienSnapshot();
            }
        }

        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            BaseFont baseFont = taiFontTiengViet();
            Font fTitle = new Font(baseFont, 15, Font.BOLD);
            Font fSub = new Font(baseFont, 10, Font.NORMAL);
            Font fBold = new Font(baseFont, 9.5f, Font.BOLD);
            Font fBody = new Font(baseFont, 9.5f, Font.NORMAL);

            Document doc = new Document(PageSize.A5, 28, 28, 24, 24);
            PdfWriter.getInstance(doc, out);
            doc.open();

            Paragraph p1 = new Paragraph("KARAOKE XUÂN HUY", fTitle);
            p1.setAlignment(Element.ALIGN_CENTER);
            doc.add(p1);
            Paragraph p2 = new Paragraph("HÓA ĐƠN THANH TOÁN DỊCH VỤ", fSub);
            p2.setAlignment(Element.ALIGN_CENTER);
            doc.add(p2);
            doc.add(new Paragraph(" ", fBody));

            doc.add(new Paragraph("Mã hóa đơn: " + hd.getMaHoaDon()
                    + "   |   Ngày lập: " + (hd.getNgayLap() == null ? "" : hd.getNgayLap().format(NGAY_FORMAT)), fBody));
            doc.add(new Paragraph("Phòng: " + (hd.getPhongHat() == null ? "" : hd.getPhongHat().getMaPhong()
                    + " - " + hd.getPhongHat().getTenPhong()), fBody));
            doc.add(new Paragraph("Khách hàng: " + tenKhach + hang, fBody));
            doc.add(new Paragraph("Thời gian hát: " + hd.getGioVao().format(GIO_FORMAT)
                    + " - " + hd.getGioRa().format(GIO_FORMAT) + " ("
                    + hd.getSoGioLamTron().stripTrailingZeros().toPlainString() + " giờ)", fBody));
            doc.add(new Paragraph("Nhân viên lập: "
                    + (hd.getNhanVienLap() == null ? "" : hd.getNhanVienLap().getHoTen()), fBody));
            doc.add(new Paragraph(" ", fBody));

            PdfPTable table = new PdfPTable(new float[]{5f, 1.4f, 2.2f, 2.4f});
            table.setWidthPercentage(100);
            themHeader(table, "Nội dung", fBold);
            themHeader(table, "SL", fBold);
            themHeader(table, "Đơn giá", fBold);
            themHeader(table, "Thành tiền", fBold);
            for (ChiTietHoaDon ct : chiTiets) {
                themO(table, ct.getNoiDung(), fBody, Element.ALIGN_LEFT);
                themO(table, ct.getSoLuong().stripTrailingZeros().toPlainString(), fBody, Element.ALIGN_CENTER);
                themO(table, fmtTien(ct.getDonGia()), fBody, Element.ALIGN_RIGHT);
                themO(table, fmtTien(ct.getThanhTien()), fBody, Element.ALIGN_RIGHT);
            }
            doc.add(table);
            doc.add(new Paragraph(" ", fBody));

            themDongTien(doc, "Tiền giờ hát", hd.getTienGioHat(), fBody);
            themDongTien(doc, "Tiền dịch vụ", hd.getTienDichVu(), fBody);
            themDongTien(doc, "Ưu đãi (hạng + khuyến mãi)", hd.getTienUuDai().negate(), fBody);
            themDongTien(doc, "Trừ tiền đặt cọc", hd.getTienCoc().negate(), fBody);
            themDongTien(doc, "TỔNG THANH TOÁN", hd.getTongTien(), fBold);
            doc.add(new Paragraph(" ", fBody));

            if (tt != null) {
                doc.add(new Paragraph("Phương thức thanh toán: " + tt.getPhuongThuc()
                        + (tt.getMaGiaoDich() == null ? "" : " - Mã GD: " + tt.getMaGiaoDich()), fBody));
            }
            doc.add(new Paragraph("Điểm tích lũy cộng: +" + hd.getDiemCong() + " điểm", fBody));
            doc.add(new Paragraph(" ", fBody));
            Paragraph camOn = new Paragraph("Cảm ơn quý khách và hẹn gặp lại!", fSub);
            camOn.setAlignment(Element.ALIGN_CENTER);
            doc.add(camOn);

            doc.close();
            return out.toByteArray();
        } catch (Exception ex) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "Không xuất được file PDF hóa đơn: " + ex.getMessage());
        }
    }

    private void themHeader(PdfPTable table, String text, Font font) {
        PdfPCell cell = new PdfPCell(new Paragraph(text, font));
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setPadding(5);
        cell.setBackgroundColor(new java.awt.Color(226, 232, 240));
        table.addCell(cell);
    }

    private void themO(PdfPTable table, String text, Font font, int align) {
        PdfPCell cell = new PdfPCell(new Paragraph(text == null ? "" : text, font));
        cell.setHorizontalAlignment(align);
        cell.setPadding(5);
        table.addCell(cell);
    }

    private void themDongTien(Document doc, String nhan, BigDecimal soTien, Font font) {
        Paragraph p = new Paragraph(nhan + ": " + fmtTien(soTien), font);
        p.setAlignment(Element.ALIGN_RIGHT);
        doc.add(p);
    }

    private String fmtTien(BigDecimal value) {
        if (value == null) {
            return "0 đ";
        }
        return String.format(Locale.US, "%,.0f", value).replace(',', '.') + " đ";
    }

    private BaseFont taiFontTiengViet() throws Exception {
        try (InputStream is = new ClassPathResource("font-fallback/LiberationSans-Regular.ttf").getInputStream()) {
            byte[] bytes = is.readAllBytes();
            return BaseFont.createFont("LiberationSans-Regular.ttf", BaseFont.IDENTITY_H,
                    BaseFont.EMBEDDED, false, bytes, null);
        }
    }

    /** Xét nâng hạng theo ngưỡng TS08 (Bạc) / TS09 (Vàng); chỉ nâng, không hạ. */
    private String xetNangHang(String maHangTruoc, int diemMoi) {
        int ts08 = thamSoService.getInt("TS08");
        int ts09 = thamSoService.getInt("TS09");
        if (diemMoi >= ts09 && !"VANG".equals(maHangTruoc)) {
            return "VANG";
        }
        if (diemMoi >= ts08 && ("THUONG".equals(maHangTruoc) || maHangTruoc == null)) {
            return "BAC";
        }
        return null;
    }

    private String sinhMaHoaDon() {
        List<HoaDon> ds = hoaDonRepository.timTheoPrefixMoiNhat("HD-");
        int max = 0;
        if (!ds.isEmpty()) {
            try {
                max = Integer.parseInt(ds.get(0).getMaHoaDon().substring(3));
            } catch (NumberFormatException ex) {
                max = 0;
            }
        }
        int next = Math.min(max + 1, MA_HD_MAX);
        return String.format("HD-%04d", next);
    }

    private NhanVien requireNhanVien(AuthResponse currentUser) {
        if (currentUser == null || currentUser.getMaNV() == null || currentUser.getMaNV().isBlank()) {
            throw new ApiException(HttpStatus.FORBIDDEN,
                    "Chỉ tài khoản Nhân viên được lập hóa đơn & thu tiền.");
        }
        return nhanVienRepository.findById(currentUser.getMaNV())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,
                        "Không tìm thấy hồ sơ nhân viên: " + currentUser.getMaNV()));
    }
}
