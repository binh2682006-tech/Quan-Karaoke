package com.anh10.karaoke.service;

import com.anh10.karaoke.dto.AuthResponse;
import com.anh10.karaoke.dto.BillPreviewRequest;
import com.anh10.karaoke.dto.BillPreviewResponse;
import com.anh10.karaoke.dto.BillPreviewResponse.ServiceLine;
import com.anh10.karaoke.dto.BillingOverviewResponse;
import com.anh10.karaoke.dto.BillingOverviewResponse.KhungGioOption;
import com.anh10.karaoke.dto.BillingOverviewResponse.PhongDangHat;
import com.anh10.karaoke.dto.BillingOverviewResponse.UuDaiOption;
import com.anh10.karaoke.entity.ChiTietGoiDichVu;
import com.anh10.karaoke.entity.HangThanhVien;
import com.anh10.karaoke.entity.KhachHang;
import com.anh10.karaoke.entity.KhieuNai;
import com.anh10.karaoke.entity.KhungGio;
import com.anh10.karaoke.entity.PhienPhong;
import com.anh10.karaoke.entity.PhieuDatPhong;
import com.anh10.karaoke.entity.PhieuGoiDichVu;
import com.anh10.karaoke.entity.PhongHat;
import com.anh10.karaoke.entity.UuDai;
import com.anh10.karaoke.exception.ApiException;
import com.anh10.karaoke.repository.ChiTietGoiDichVuRepository;
import com.anh10.karaoke.repository.KhieuNaiRepository;
import com.anh10.karaoke.repository.MasterRepositories.KhungGioRepository;
import com.anh10.karaoke.repository.MasterRepositories.PhongHatRepository;
import com.anh10.karaoke.repository.MasterRepositories.UuDaiRepository;
import com.anh10.karaoke.repository.PhienPhongRepository;
import com.anh10.karaoke.repository.PhieuGoiDichVuRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Động cơ tính tiền giờ hát & xem trước hóa đơn (MH09 – Phần 14).
 * Đọc động TS01, TS05, TS06, TS07 từ bảng THAMSO và đảm bảo đẳng thức RB14:
 * TongThanhToan = max(0, (TienGioHat + TienDichVu) - TienUuDai - TienCoc).
 */
@Service
public class BillingCalculationService {

    public static final String TRANG_THAI_DA_GIAO = "Đã giao";
    public static final String KHUNG_GIO_MAC_DINH = "GIO_THUONG";
    public static final String UU_DAI_MAC_DINH = "KM00";
    private static final DateTimeFormatter GIO_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    private final PhongHatRepository phongHatRepository;
    private final KhungGioRepository khungGioRepository;
    private final UuDaiRepository uuDaiRepository;
    private final PhienPhongRepository phienPhongRepository;
    private final PhieuGoiDichVuRepository phieuGoiDichVuRepository;
    private final ChiTietGoiDichVuRepository chiTietGoiDichVuRepository;
    private final KhieuNaiRepository khieuNaiRepository;
    private final ThamSoService thamSoService;

    public BillingCalculationService(PhongHatRepository phongHatRepository,
                                     KhungGioRepository khungGioRepository,
                                     UuDaiRepository uuDaiRepository,
                                     PhienPhongRepository phienPhongRepository,
                                     PhieuGoiDichVuRepository phieuGoiDichVuRepository,
                                     ChiTietGoiDichVuRepository chiTietGoiDichVuRepository,
                                     KhieuNaiRepository khieuNaiRepository,
                                     ThamSoService thamSoService) {
        this.phongHatRepository = phongHatRepository;
        this.khungGioRepository = khungGioRepository;
        this.uuDaiRepository = uuDaiRepository;
        this.phienPhongRepository = phienPhongRepository;
        this.phieuGoiDichVuRepository = phieuGoiDichVuRepository;
        this.chiTietGoiDichVuRepository = chiTietGoiDichVuRepository;
        this.khieuNaiRepository = khieuNaiRepository;
        this.thamSoService = thamSoService;
    }

    /** Dữ liệu tổng quan MH09: phòng đang hát kèm khung giờ & chương trình khuyến mãi. */
    @Transactional(readOnly = true)
    public BillingOverviewResponse layTongQuan() {
        List<PhongDangHat> phongDangHat = phienPhongRepository.findByDangMoTrue()
                .stream()
                .filter(p -> p.getPhongHat() != null)
                .sorted(Comparator.comparing(p -> p.getPhongHat().getMaPhong()))
                .map(this::toPhongDangHat)
                .toList();

        List<KhungGioOption> khungGio = khungGioRepository
                .findAll(Sort.by(Sort.Direction.ASC, "maKhungGio"))
                .stream()
                .map(k -> new KhungGioOption(k.getMaKhungGio(), k.getTenKhungGio(), k.getHeSoNhan()))
                .toList();

        List<UuDaiOption> uuDai = uuDaiRepository
                .findAll(Sort.by(Sort.Direction.ASC, "maUuDai"))
                .stream()
                .map(u -> new UuDaiOption(
                        u.getMaUuDai(), u.getTenUuDai(), u.getLoaiUuDai(), u.getGiaTri(),
                        u.getTrangThai(), u.getNgayBatDau(), u.getNgayKetThuc()))
                .toList();

        return new BillingOverviewResponse(phongDangHat, khungGio, uuDai);
    }

    /** Tính tờ hóa đơn tạm tính theo công thức Biểu mẫu 1.3 & RB14. */
    @Transactional(readOnly = true)
    public BillPreviewResponse tinhTamTinh(BillPreviewRequest req, AuthResponse currentUser) {
        String maPhong = req.getMaPhong() == null ? "" : req.getMaPhong().trim();
        PhongHat phong = phongHatRepository.findById(maPhong)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,
                        "Không tìm thấy phòng: " + maPhong));

        PhienPhong phien = phienPhongRepository
                .findByPhongHat_MaPhongAndDangMoTrue(phong.getMaPhong())
                .orElse(null);
        KhachHang khachHang = phien == null ? null : phien.getKhachHang();

        LocalTime gioVao = xacDinhGioVao(req.getGioVao(), phien);
        LocalTime gioRa = xacDinhGioRa(req.getGioRa(), gioVao, phien);

        // 1. Làm tròn thời lượng theo TS01 (mặc định 15 phút), hỗ trợ ca qua 00:00 đêm
        int ts01 = thamSoService.getInt("TS01");
        if (ts01 <= 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Tham số TS01 (phút làm tròn) không hợp lệ.");
        }
        long phutVao = gioVao.getHour() * 60L + gioVao.getMinute();
        long phutRa = gioRa.getHour() * 60L + gioRa.getMinute();
        if (phutRa == phutVao) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Giờ ra phải khác giờ vào.");
        }
        if (phutRa < phutVao) {
            phutRa += 24 * 60;
        }
        long deltaPhut = phutRa - phutVao;
        long soBuoc = (deltaPhut + ts01 - 1) / ts01;
        BigDecimal soGioLamTron = BigDecimal.valueOf(soBuoc * ts01)
                .divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP);

        // 2. Đơn giá giờ theo khung giờ & tiền giờ hát
        String maKhungGio = (req.getMaKhungGio() == null || req.getMaKhungGio().isBlank())
                ? KHUNG_GIO_MAC_DINH : req.getMaKhungGio().trim();
        KhungGio khungGio = khungGioRepository.findById(maKhungGio)
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST,
                        "Không tìm thấy khung giờ: " + maKhungGio));
        BigDecimal heSo = khungGio.getHeSoNhan() == null ? BigDecimal.ONE : khungGio.getHeSoNhan();
        BigDecimal giaTheoGio = phong.getGiaTheoGio() == null ? BigDecimal.ZERO : phong.getGiaTheoGio();
        BigDecimal donGiaGioApDung = lamTron(giaTheoGio.multiply(heSo));
        BigDecimal tienGioHat = lamTron(soGioLamTron.multiply(donGiaGioApDung));

        // 3. Tiền dịch vụ: toàn bộ phiếu Đã giao thuộc phiên phòng hiện tại
        List<ServiceLine> dongDichVu = new ArrayList<>();
        BigDecimal tienDichVu = BigDecimal.ZERO;
        if (phien != null) {
            List<PhieuGoiDichVu> phieuList = phieuGoiDichVuRepository
                    .findByPhienPhong_MaPhienPhongOrderByThoiGianGoiDesc(phien.getMaPhienPhong())
                    .stream()
                    .filter(p -> TRANG_THAI_DA_GIAO.equals(p.getTrangThai()))
                    .sorted(Comparator.comparing(PhieuGoiDichVu::getMaPhieuGoi))
                    .toList();
            for (PhieuGoiDichVu phieu : phieuList) {
                List<ChiTietGoiDichVu> chiTiets = chiTietGoiDichVuRepository
                        .findByPhieuGoiDichVu_MaPhieuGoi(phieu.getMaPhieuGoi());
                for (ChiTietGoiDichVu ct : chiTiets) {
                    BigDecimal donGia = ct.getDonGia() == null ? BigDecimal.ZERO : ct.getDonGia();
                    int soLuong = ct.getSoLuong() == null ? 0 : ct.getSoLuong();
                    BigDecimal thanhTien = lamTron(donGia.multiply(BigDecimal.valueOf(soLuong)));
                    dongDichVu.add(new ServiceLine(
                            ct.getMaChiTietGoi(),
                            phieu.getMaPhieuGoi(),
                            ct.getDichVu() == null ? null : ct.getDichVu().getMaDichVu(),
                            ct.getDichVu() == null ? null : ct.getDichVu().getTenDichVu(),
                            soLuong,
                            donGia,
                            thanhTien));
                    tienDichVu = tienDichVu.add(thanhTien);
                }
            }
        }
        tienDichVu = lamTron(tienDichVu);

        // 4. Tạm tính
        BigDecimal tamTinh = lamTron(tienGioHat.add(tienDichVu));

        // 5. Ưu đãi hạng thành viên (TS05/TS06) + khuyến mãi (RB15)
        String maHang = xacDinhMaHang(khachHang, phien);
        String tenHang = xacDinhTenHang(khachHang, phien, maHang);
        int phanTramHang = phanTramGiamTheoHang(maHang);
        BigDecimal giamThanhVien = phanTramHang <= 0
                ? lamTron(BigDecimal.ZERO)
                : lamTron(tamTinh.multiply(BigDecimal.valueOf(phanTramHang))
                        .divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP));

        String maUuDai = (req.getMaUuDai() == null || req.getMaUuDai().isBlank())
                ? UU_DAI_MAC_DINH : req.getMaUuDai().trim();
        UuDai uuDai = uuDaiRepository.findById(maUuDai)
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST,
                        "Không tìm thấy chương trình khuyến mãi: " + maUuDai));
        BigDecimal giamKhuyenMai = tinhGiamKhuyenMai(uuDai, tamTinh);

        BigDecimal tongUuDai = lamTron(giamThanhVien.add(giamKhuyenMai));

        // 6. Tổng thanh toán & điểm tích lũy dự kiến (TS07)
        BigDecimal tienCoc = (phien == null || phien.getTienCoc() == null)
                ? BigDecimal.ZERO : phien.getTienCoc();
        BigDecimal tongThanhToan = tamTinh.subtract(tongUuDai).subtract(tienCoc);
        if (tongThanhToan.signum() < 0) {
            tongThanhToan = BigDecimal.ZERO;
        }
        tongThanhToan = lamTron(tongThanhToan);

        BigDecimal ts07 = thamSoService.getDecimal("TS07");
        int diemCong = 0;
        if (ts07 != null && ts07.signum() > 0) {
            diemCong = tongThanhToan.divideToIntegralValue(ts07).intValue();
        }

        // Trạng thái khiếu nại hiện tại của phiên phòng (Part 15)
        String trangThaiKhieuNai = null;
        String phanHoiKhieuNai = null;
        boolean coKhieuNaiCho = false;
        if (phien != null) {
            List<KhieuNai> dsKn = khieuNaiRepository
                    .findByPhienPhong_MaPhienPhongOrderByThoiGianGuiDesc(phien.getMaPhienPhong());
            KhieuNai moiNhat = null;
            for (KhieuNai kn : dsKn) {
                if (KhieuNaiService.CHO_XU_LY.equals(kn.getTrangThai())) {
                    coKhieuNaiCho = true;
                    moiNhat = kn;
                    break;
                }
                if (moiNhat == null) {
                    moiNhat = kn;
                }
            }
            if (moiNhat != null) {
                trangThaiKhieuNai = moiNhat.getTrangThai();
                phanHoiKhieuNai = moiNhat.getPhanHoiQuanLy();
            }
        }

        LocalDateTime gioRaToiDaMoc = phien == null ? null : ThoiGianRangBuocUtil.gioRaToiDa(phien);
        return new BillPreviewResponse(
                phong.getMaPhong(),
                phong.getTenPhong(),
                phong.getLoaiPhong() == null ? null : phong.getLoaiPhong().getTenLoaiPhong(),
                phien == null ? null : phien.getMaPhienCode(),
                khachHang == null ? null : khachHang.getMaKH(),
                phien == null ? "Khách vãng lai" : phien.getTenKhach(),
                tenHang,
                phanTramHang,
                gioVao.format(GIO_FORMAT),
                gioRa.format(GIO_FORMAT),
                gioRaToiDaMoc == null ? null : gioRaToiDaMoc.format(GIO_FORMAT),
                gioRaToiDaMoc == null ? null : ThoiGianRangBuocUtil.fmtNgayGio(gioRaToiDaMoc),
                khungGio.getMaKhungGio(),
                khungGio.getTenKhungGio(),
                heSo,
                soGioLamTron,
                donGiaGioApDung,
                tienGioHat,
                dongDichVu,
                tienDichVu,
                tamTinh,
                giamThanhVien,
                uuDai.getMaUuDai(),
                uuDai.getTenUuDai(),
                giamKhuyenMai,
                tongUuDai,
                lamTron(tienCoc),
                tongThanhToan,
                diemCong,
                trangThaiKhieuNai,
                coKhieuNaiCho,
                phanHoiKhieuNai,
                currentUser == null ? null : currentUser.getHoTen(),
                LocalDateTime.now());
    }

    private BigDecimal tinhGiamKhuyenMai(UuDai uuDai, BigDecimal tamTinh) {
        String loai = uuDai.getLoaiUuDai() == null ? "NONE" : uuDai.getLoaiUuDai();
        if ("NONE".equals(loai)) {
            return lamTron(BigDecimal.ZERO);
        }
        if (!"Hoạt động".equals(uuDai.getTrangThai())) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Chương trình khuyến mãi " + uuDai.getMaUuDai() + " đã ngừng áp dụng.");
        }
        LocalDate homNay = LocalDate.now();
        if (uuDai.getNgayBatDau() != null && homNay.isBefore(uuDai.getNgayBatDau())
                || uuDai.getNgayKetThuc() != null && homNay.isAfter(uuDai.getNgayKetThuc())) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Chương trình khuyến mãi " + uuDai.getMaUuDai() + " không còn hiệu lực trong ngày hôm nay.");
        }
        BigDecimal giaTri = uuDai.getGiaTri() == null ? BigDecimal.ZERO : uuDai.getGiaTri();
        if ("PERCENT".equals(loai)) {
            return lamTron(tamTinh.multiply(giaTri)
                    .divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP));
        }
        if ("AMOUNT".equals(loai)) {
            return lamTron(giaTri);
        }
        return lamTron(BigDecimal.ZERO);
    }

    private int phanTramGiamTheoHang(String maHang) {
        if ("VANG".equalsIgnoreCase(maHang) || "Vàng".equalsIgnoreCase(maHang)) {
            return thamSoService.getInt("TS06");
        }
        if ("BAC".equalsIgnoreCase(maHang) || "Bạc".equalsIgnoreCase(maHang)) {
            return thamSoService.getInt("TS05");
        }
        return 0;
    }

    private String xacDinhMaHang(KhachHang khachHang, PhienPhong phien) {
        if (khachHang != null && khachHang.getHangThanhVien() != null) {
            return khachHang.getHangThanhVien().getMaHang();
        }
        String snapshot = phien == null ? null : phien.getHangThanhVienSnapshot();
        if (snapshot == null) {
            return "THUONG";
        }
        if ("Vàng".equalsIgnoreCase(snapshot) || "VANG".equalsIgnoreCase(snapshot)) {
            return "VANG";
        }
        if ("Bạc".equalsIgnoreCase(snapshot) || "BAC".equalsIgnoreCase(snapshot)) {
            return "BAC";
        }
        return "THUONG";
    }

    private String xacDinhTenHang(KhachHang khachHang, PhienPhong phien, String maHang) {
        if (khachHang != null && khachHang.getHangThanhVien() != null) {
            HangThanhVien hang = khachHang.getHangThanhVien();
            return hang.getTenHang() != null ? hang.getTenHang() : maHang;
        }
        if (phien != null && phien.getHangThanhVienSnapshot() != null
                && !phien.getHangThanhVienSnapshot().isBlank()) {
            return phien.getHangThanhVienSnapshot();
        }
        if ("VANG".equals(maHang)) {
            return "Vàng";
        }
        if ("BAC".equals(maHang)) {
            return "Bạc";
        }
        return "Thường";
    }

    private LocalTime xacDinhGioVao(String gioVaoReq, PhienPhong phien) {
        LocalTime gioPhien = phien != null && phien.getGioVao() != null
                ? phien.getGioVao().withSecond(0).withNano(0) : null;
        if (gioVaoReq != null && !gioVaoReq.isBlank()) {
            LocalTime gioReq = parseGio(gioVaoReq, "giờ vào").withSecond(0).withNano(0);
            if (gioPhien != null && !gioReq.equals(gioPhien)) {
                throw new ApiException(HttpStatus.BAD_REQUEST,
                        "Giờ vào do hệ thống ghi nhận, không được chỉnh sửa.");
            }
            return gioPhien != null ? gioPhien : gioReq;
        }
        if (gioPhien != null) {
            return gioPhien;
        }
        throw new ApiException(HttpStatus.BAD_REQUEST, "Vui lòng nhập giờ vào để tính hóa đơn.");
    }

    private LocalTime xacDinhGioRa(String gioRaReq, LocalTime gioVao, PhienPhong phien) {
        LocalTime gioRa;
        if (gioRaReq != null && !gioRaReq.isBlank()) {
            gioRa = parseGio(gioRaReq, "giờ ra").withSecond(0).withNano(0);
        } else if (phien != null && phien.getGioRaDuKien() != null) {
            gioRa = phien.getGioRaDuKien().withSecond(0).withNano(0);
        } else {
            gioRa = gioVao.plusHours(2);
        }

        if (phien != null) {
            LocalDateTime gioVaoMoc = ThoiGianRangBuocUtil.gioVaoPhien(phien);
            LocalDateTime mocToiDa = ThoiGianRangBuocUtil.gioRaToiDa(phien);
            if (gioVaoMoc != null && mocToiDa != null) {
                LocalDateTime mocRa = gioVaoMoc.toLocalDate().atTime(gioRa).withSecond(0).withNano(0);
                if (mocRa.isBefore(gioVaoMoc)) {
                    mocRa = mocRa.plusDays(1);
                }
                if (mocRa.isAfter(mocToiDa)) {
                    throw new ApiException(HttpStatus.BAD_REQUEST,
                            "Giờ ra vượt quá mức tối đa " + ThoiGianRangBuocUtil.fmtNgayGio(mocToiDa)
                                    + " (chỉ được muộn tối đa 60 phút). Vui lòng thanh toán phiên hiện tại "
                                    + "rồi tạo đơn mới cho thời gian tăng thêm.");
                }
            }
        }
        return gioRa;
    }

    private LocalTime parseGio(String value, String nhan) {
        String s = value.trim();
        try {
            if (s.length() == 4 && s.charAt(1) == ':') {
                s = "0" + s;
            }
            return LocalTime.parse(s);
        } catch (DateTimeParseException ex) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Định dạng " + nhan + " không hợp lệ. Vui lòng nhập HH:mm, ví dụ 18:30.");
        }
    }

    private PhongDangHat toPhongDangHat(PhienPhong phien) {
        PhongHat phong = phien.getPhongHat();
        KhachHang khachHang = phien.getKhachHang();
        String tenHang = xacDinhTenHang(khachHang, phien, xacDinhMaHang(khachHang, phien));
        LocalDateTime mocToiDa = ThoiGianRangBuocUtil.gioRaToiDa(phien);
        PhieuDatPhong phieu = phien.getPhieuDatPhong();
        return new PhongDangHat(
                phong.getMaPhong(),
                phong.getTenPhong(),
                phong.getLoaiPhong() == null ? null : phong.getLoaiPhong().getTenLoaiPhong(),
                phong.getGiaTheoGio(),
                phien.getMaPhienCode(),
                khachHang == null ? null : khachHang.getMaKH(),
                phien.getTenKhach(),
                tenHang,
                phien.getTienCoc(),
                phien.getGioVao() == null ? null : phien.getGioVao().format(GIO_FORMAT),
                phien.getGioRaDuKien() == null ? null : phien.getGioRaDuKien().format(GIO_FORMAT),
                mocToiDa == null ? null : mocToiDa.format(GIO_FORMAT),
                mocToiDa == null ? null : ThoiGianRangBuocUtil.fmtNgayGio(mocToiDa),
                ThoiGianRangBuocUtil.ngayVaoPhien(phien) == null ? null
                        : ThoiGianRangBuocUtil.ngayVaoPhien(phien).toString(),
                phieu == null,
                phieu == null || phieu.getNgayHat() == null ? null : phieu.getNgayHat().toString(),
                phieu == null || phieu.getGioKetThuc() == null ? null : phieu.getGioKetThuc().format(GIO_FORMAT),
                khieuNaiRepository.existsByPhienPhong_MaPhienPhongAndTrangThai(
                        phien.getMaPhienPhong(), KhieuNaiService.CHO_XU_LY));
    }

    private BigDecimal lamTron(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value.setScale(0, RoundingMode.HALF_UP);
    }
}
