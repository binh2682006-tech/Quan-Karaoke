package com.anh10.karaoke.service;

import com.anh10.karaoke.dto.AuthResponse;
import com.anh10.karaoke.dto.MemberLookupResponse;
import com.anh10.karaoke.dto.PendingBookingDto;
import com.anh10.karaoke.dto.PhieuDatPhongDto;
import com.anh10.karaoke.dto.RoomSlotStatusDto;
import com.anh10.karaoke.dto.StaffBookingCreateRequest;
import com.anh10.karaoke.entity.HangThanhVien;
import com.anh10.karaoke.entity.KhachHang;
import com.anh10.karaoke.entity.NhanVien;
import com.anh10.karaoke.entity.PhienPhong;
import com.anh10.karaoke.entity.PhieuDatPhong;
import com.anh10.karaoke.entity.PhongHat;
import com.anh10.karaoke.entity.TaiKhoan;
import com.anh10.karaoke.exception.ApiException;
import com.anh10.karaoke.repository.KhachHangRepository;
import com.anh10.karaoke.repository.MasterRepositories.HangThanhVienRepository;
import com.anh10.karaoke.repository.MasterRepositories.PhongHatRepository;
import com.anh10.karaoke.repository.NhanVienRepository;
import com.anh10.karaoke.repository.PhienPhongRepository;
import com.anh10.karaoke.repository.PhieuDatPhongRepository;
import com.anh10.karaoke.repository.TaiKhoanRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * Service MH07 dành riêng cho Nhân viên: tra cứu khách thành viên theo SĐT,
 * lập phiếu đặt phòng trực tiếp (Đã xác nhận, gắn MaNV theo RB21) và ghi NHATKY.
 */
@Service
public class NhanVienDatPhongService {

    public static final String KENH_TAI_QUAY = "Tại quầy";
    public static final String TRANG_THAI_CHO_XAC_NHAN = "Chờ xác nhận";
    public static final String TRANG_THAI_DA_XAC_NHAN = "Đã xác nhận";
    public static final String TRANG_THAI_DA_HUY = "Đã hủy";
    public static final String TRANG_THAI_DA_NHAN_PHONG = "Đã nhận phòng";
    public static final String SU_KIEN_KET_QUA_DAT_PHONG = "KQ_DAT_PHONG";

    private static final int MA_KHACH_MAX = 9999;

    private final PhongHatRepository phongHatRepository;
    private final PhieuDatPhongRepository phieuDatPhongRepository;
    private final KhachHangRepository khachHangRepository;
    private final HangThanhVienRepository hangThanhVienRepository;
    private final NhanVienRepository nhanVienRepository;
    private final PhongTrongService phongTrongService;
    private final NhatKyService nhatKyService;
    private final PhienPhongRepository phienPhongRepository;
    private final TaiKhoanRepository taiKhoanRepository;
    private final ThongBaoService thongBaoService;

    public NhanVienDatPhongService(PhongHatRepository phongHatRepository,
                                   PhieuDatPhongRepository phieuDatPhongRepository,
                                   KhachHangRepository khachHangRepository,
                                   HangThanhVienRepository hangThanhVienRepository,
                                   NhanVienRepository nhanVienRepository,
                                   PhongTrongService phongTrongService,
                                   NhatKyService nhatKyService,
                                   PhienPhongRepository phienPhongRepository,
                                   TaiKhoanRepository taiKhoanRepository,
                                   ThongBaoService thongBaoService) {
        this.phongHatRepository = phongHatRepository;
        this.phieuDatPhongRepository = phieuDatPhongRepository;
        this.khachHangRepository = khachHangRepository;
        this.hangThanhVienRepository = hangThanhVienRepository;
        this.nhanVienRepository = nhanVienRepository;
        this.phongTrongService = phongTrongService;
        this.nhatKyService = nhatKyService;
        this.phienPhongRepository = phienPhongRepository;
        this.taiKhoanRepository = taiKhoanRepository;
        this.thongBaoService = thongBaoService;
    }

    @Transactional(readOnly = true)
    public List<RoomSlotStatusDto> layLuoiTrangThai(LocalDate ngayHat, LocalTime gioBatDau,
                                                   LocalTime gioKetThuc, Integer soNguoi,
                                                   String loaiPhong) {
        return phongTrongService.danhGiaLuoi10Phong(ngayHat, gioBatDau, gioKetThuc, soNguoi, loaiPhong);
    }

    @Transactional(readOnly = true)
    public MemberLookupResponse traCuuKhachHang(String soDienThoai) {
        String sdt = soDienThoai == null ? "" : soDienThoai.trim();
        if (sdt.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Vui lòng nhập số điện thoại khách hàng.");
        }
        KhachHang kh = khachHangRepository.findBySoDienThoai(sdt)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,
                        "Không tìm thấy khách hàng thành viên với SĐT " + sdt + "."));
        return MemberLookupResponse.from(kh);
    }

    @Transactional
    public PhieuDatPhongDto datPhong(StaffBookingCreateRequest req, AuthResponse currentUser) {
        if (currentUser == null || currentUser.getMaNV() == null || currentUser.getMaNV().isBlank()) {
            throw new ApiException(HttpStatus.FORBIDDEN,
                    "Chỉ tài khoản Nhân viên được lập phiếu đặt phòng tại quầy.");
        }

        // RB06: khung giờ hợp lệ (hỗ trợ khung giờ qua nửa đêm, tối đa 12 giờ)
        if (!KhungGioUtil.hopLe(req.getGioBatDau(), req.getGioKetThuc())) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Khung giờ không hợp lệ: giờ kết thúc phải sau giờ nhận phòng (ca qua đêm tối đa 12 giờ).");
        }
        if (req.getNgayHat() == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Vui lòng chọn ngày hát.");
        }
        LocalDateTime thoiDiemBatDau = req.getNgayHat().atTime(req.getGioBatDau());
        if (thoiDiemBatDau.isBefore(LocalDateTime.now().minusMinutes(ThoiGianRangBuocUtil.SAI_SO_TUONG_LAI_PHUT))) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Không thể đặt phòng trong quá khứ. Vui lòng chọn ngày và giờ bắt đầu từ hiện tại trở đi.");
        }
        if (req.getSoNguoi() == null || req.getSoNguoi() <= 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Số người phải lớn hơn 0.");
        }
        // RB12: tiền cọc không được âm
        if (req.getTienCoc() == null || req.getTienCoc().compareTo(BigDecimal.ZERO) < 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Tiền đặt cọc không được âm.");
        }
        if (req.getSoDienThoai() == null || req.getSoDienThoai().isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Vui lòng nhập số điện thoại khách hàng.");
        }
        if (req.getHoTenKhach() == null || req.getHoTenKhach().isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Vui lòng nhập họ tên khách hàng.");
        }

        String xacNhanQua = chuanHoaXacNhanQua(req.getXacNhanQua());
        String sdt = req.getSoDienThoai().trim();
        String hoTen = req.getHoTenKhach().trim();

        // Khóa dòng phòng để tuần tự hóa kiểm tra trùng lịch (RB07)
        PhongHat phong = phongHatRepository.khoaTheoMaPhong(req.getMaPhong().trim())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,
                        "Không tìm thấy phòng: " + req.getMaPhong()));

        // Kiểm tra RB05, RB07 và trạng thái phòng
        String lyDo = phongTrongService.lyDoKhongKhaDung(
                phong, null, req.getSoNguoi(), req.getNgayHat(), req.getGioBatDau(), req.getGioKetThuc());
        if (lyDo != null) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Phòng " + phong.getMaPhong() + " không thể đặt: " + lyDo + ".");
        }

        KhachHang khachHang = khachHangRepository.findBySoDienThoai(sdt).orElse(null);
        if (khachHang == null) {
            khachHang = taoKhachMoi(sdt, hoTen);
        }

        NhanVien nhanVien = nhanVienRepository.findById(currentUser.getMaNV())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,
                        "Không tìm thấy hồ sơ nhân viên: " + currentUser.getMaNV()));

        // RB21: phiếu do Nhân viên lập luôn ở trạng thái Đã xác nhận và gắn MaNV người lập
        PhieuDatPhong phieu = new PhieuDatPhong();
        phieu.setMaPhieuDat(sinhMaPhieuDat());
        phieu.setNgayLap(LocalDateTime.now());
        phieu.setKenhDat(KENH_TAI_QUAY);
        phieu.setTrangThai(TRANG_THAI_DA_XAC_NHAN);
        phieu.setNgayHat(req.getNgayHat());
        phieu.setGioBatDau(req.getGioBatDau());
        phieu.setGioKetThuc(req.getGioKetThuc());
        phieu.setSoNguoi(req.getSoNguoi());
        phieu.setTienCoc(req.getTienCoc());
        phieu.setXacNhanQua(xacNhanQua);
        phieu.setGhiChu(req.getGhiChu() == null || req.getGhiChu().isBlank() ? null : req.getGhiChu().trim());
        phieu.setPhongHat(phong);
        phieu.setKhachHang(khachHang);
        phieu.setNhanVienXacNhan(nhanVien);
        phieu = phieuDatPhongRepository.save(phieu);

        nhatKyService.ghi(currentUser, "LAP_PHIEU_DAT_PHONG", "PHIEUDATPHONG", phieu.getMaPhieuDat(),
                "Nhân viên " + nhanVien.getMaNV() + " lập phiếu " + phieu.getMaPhieuDat()
                        + " cho phòng " + phong.getMaPhong() + " (" + req.getNgayHat() + " "
                        + req.getGioBatDau() + " - " + req.getGioKetThuc() + "), khách " + hoTen
                        + ", SĐT " + sdt + ", cọc " + req.getTienCoc());

        return PhieuDatPhongDto.from(phieu);
    }

    /** Tab 2: danh sách phiếu trực tuyến đang Chờ xác nhận kèm kết quả kiểm tra phòng. */
    @Transactional(readOnly = true)
    public List<PendingBookingDto> layDanhSachChoXacNhan() {
        return phieuDatPhongRepository
                .findByTrangThaiOrderByNgayHatAscGioBatDauAsc(TRANG_THAI_CHO_XAC_NHAN)
                .stream()
                .map(p -> PendingBookingDto.from(p, kiemTraPhongChoPhieu(p)))
                .collect(Collectors.toList());
    }

    /** Tab 2: Nhân viên xác nhận phiếu online (RB07, RB21) và báo cho khách. */
    @Transactional
    public PhieuDatPhongDto xacNhanPhieuOnline(String maPhieu, AuthResponse currentUser) {
        NhanVien nhanVien = requireNhanVien(currentUser);
        PhieuDatPhong phieu = timPhieu(maPhieu);
        if (!TRANG_THAI_CHO_XAC_NHAN.equals(phieu.getTrangThai())) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Phiếu " + phieu.getMaPhieuDat() + " không còn ở trạng thái Chờ xác nhận.");
        }

        String canhBao = kiemTraPhongChoPhieu(phieu);
        if (canhBao != null) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Không thể xác nhận phiếu " + phieu.getMaPhieuDat() + ": " + canhBao + ".");
        }

        phieu.setTrangThai(TRANG_THAI_DA_XAC_NHAN);
        phieu.setNhanVienXacNhan(nhanVien);
        phieu = phieuDatPhongRepository.save(phieu);

        // Chấm đỏ lấy từ CSDL, đồng thời dọn thông báo chờ duyệt trên chuông
        thongBaoService.danhDauDaDocTheoThamChieu(ThongBaoService.DAT_PHONG_MOI, phieu.getMaPhieuDat());

        nhatKyService.ghi(currentUser, "XAC_NHAN_DAT_PHONG", "PHIEUDATPHONG", phieu.getMaPhieuDat(),
                "Nhân viên " + nhanVien.getMaNV() + " xác nhận phiếu đặt phòng " + phieu.getMaPhieuDat()
                        + " của phòng " + phieu.getPhongHat().getMaPhong() + " (" + phieu.getNgayHat()
                        + " " + phieu.getGioBatDau() + " - " + phieu.getGioKetThuc() + ").");

        String tenKhach = phieu.getKhachHang() == null ? "Khách" : phieu.getKhachHang().getHoTen();
        guiThongBaoKhach(phieu, "Phiếu đặt phòng " + phieu.getMaPhieuDat() + " (phòng "
                + phieu.getPhongHat().getMaPhong() + ", " + phieu.getNgayHat() + " "
                + phieu.getGioBatDau() + " - " + phieu.getGioKetThuc()
                + ") đã được Nhân viên xác nhận.");
        thongBaoService.guiChoVaiTro("NHAN_VIEN", SU_KIEN_KET_QUA_DAT_PHONG,
                "Đã xác nhận phiếu " + phieu.getMaPhieuDat() + " của khách " + tenKhach + ".",
                phieu.getMaPhieuDat());

        return PhieuDatPhongDto.from(phieu);
    }

    /** Tab 2 & 3: Nhân viên hủy phiếu (giải phóng khung giờ) và báo cho khách. */
    @Transactional
    public PhieuDatPhongDto huyPhieuDat(String maPhieu, String lyDo, AuthResponse currentUser) {
        NhanVien nhanVien = requireNhanVien(currentUser);
        PhieuDatPhong phieu = timPhieu(maPhieu);
        String trangThai = phieu.getTrangThai();
        if (!TRANG_THAI_CHO_XAC_NHAN.equals(trangThai)
                && !TRANG_THAI_DA_XAC_NHAN.equals(trangThai)) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Không thể hủy phiếu " + phieu.getMaPhieuDat() + " đang ở trạng thái " + trangThai + ".");
        }

        String lyDoHuy = (lyDo == null || lyDo.isBlank())
                ? "Nhân viên hủy phiếu" : lyDo.trim();
        phieu.setTrangThai(TRANG_THAI_DA_HUY);
        phieu.setGhiChu(noiGhiChu(phieu.getGhiChu(),
                "Hủy bởi NV " + nhanVien.getMaNV() + ": " + lyDoHuy));
        phieu = phieuDatPhongRepository.save(phieu);

        thongBaoService.danhDauDaDocTheoThamChieu(ThongBaoService.DAT_PHONG_MOI, phieu.getMaPhieuDat());

        nhatKyService.ghi(currentUser, "HUY_PHIEU_DAT_PHONG", "PHIEUDATPHONG", phieu.getMaPhieuDat(),
                "Nhân viên " + nhanVien.getMaNV() + " hủy phiếu " + phieu.getMaPhieuDat()
                        + " (phòng " + phieu.getPhongHat().getMaPhong() + "): " + lyDoHuy);

        guiThongBaoKhach(phieu, "Phiếu đặt phòng " + phieu.getMaPhieuDat() + " (phòng "
                + phieu.getPhongHat().getMaPhong() + ", " + phieu.getNgayHat() + " "
                + phieu.getGioBatDau() + " - " + phieu.getGioKetThuc() + ") đã bị hủy: " + lyDoHuy + ".");

        return PhieuDatPhongDto.from(phieu);
    }

    /** Tab 3: lịch tất cả phiếu đặt, sắp theo ngày hát tăng dần rồi giờ bắt đầu tăng dần. */
    @Transactional(readOnly = true)
    public List<PhieuDatPhongDto> traCuuLichDatTheoNgayGio(LocalDate ngayHat, String loaiPhong, String trangThai) {
        String locLoai = loaiPhong == null ? "" : loaiPhong.trim().toLowerCase(Locale.ROOT);
        String locTrangThai = trangThai == null ? "" : trangThai.trim();
        return phieuDatPhongRepository
                .findAll(Sort.by(Sort.Order.asc("ngayHat"), Sort.Order.asc("gioBatDau")))
                .stream()
                .filter(p -> ngayHat == null || ngayHat.equals(p.getNgayHat()))
                .filter(p -> locTrangThai.isEmpty() || locTrangThai.equals(p.getTrangThai()))
                .filter(p -> {
                    if (locLoai.isEmpty()) return true;
                    if (p.getPhongHat() == null || p.getPhongHat().getLoaiPhong() == null) return false;
                    String tenLoai = p.getPhongHat().getLoaiPhong().getTenLoaiPhong();
                    String maLoai = p.getPhongHat().getLoaiPhong().getMaLoaiPhong();
                    return locLoai.equals(tenLoai == null ? "" : tenLoai.trim().toLowerCase(Locale.ROOT))
                            || locLoai.equals(maLoai == null ? "" : maLoai.trim().toLowerCase(Locale.ROOT));
                })
                .map(PhieuDatPhongDto::from)
                .collect(Collectors.toList());
    }

    private NhanVien requireNhanVien(AuthResponse currentUser) {
        if (currentUser == null || currentUser.getMaNV() == null || currentUser.getMaNV().isBlank()) {
            throw new ApiException(HttpStatus.FORBIDDEN,
                    "Chỉ tài khoản Nhân viên được thao tác phiếu đặt phòng.");
        }
        return nhanVienRepository.findById(currentUser.getMaNV())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,
                        "Không tìm thấy hồ sơ nhân viên: " + currentUser.getMaNV()));
    }

    private PhieuDatPhong timPhieu(String maPhieu) {
        if (maPhieu == null || maPhieu.isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Thiếu mã phiếu đặt phòng.");
        }
        return phieuDatPhongRepository.findById(maPhieu.trim())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,
                        "Không tìm thấy phiếu đặt phòng: " + maPhieu));
    }

    /** Trả về lý do phòng không khả dụng cho phiếu, bỏ qua chính phiếu này; null nếu hợp lệ. */
    private String kiemTraPhongChoPhieu(PhieuDatPhong phieu) {
        PhongHat phong = phieu.getPhongHat();
        if (phong == null) {
            return "Không tìm thấy phòng của phiếu";
        }
        if (PhongTrongService.TRANG_THAI_BAO_TRI.equals(phong.getTrangThai())) {
            return "Phòng " + phong.getMaPhong() + " đang bảo trì";
        }
        if (phieu.getSoNguoi() != null && phong.getSucChua() != null
                && phong.getSucChua() < phieu.getSoNguoi()) {
            return "Phòng " + phong.getMaPhong() + " không đủ sức chứa (tối đa "
                    + phong.getSucChua() + " người)";
        }
        List<PhieuDatPhong> xungDot = phongTrongService.timXungDot(
                phong.getMaPhong(), phieu.getNgayHat(), phieu.getGioBatDau(), phieu.getGioKetThuc());
        for (PhieuDatPhong b : xungDot) {
            if (!b.getMaPhieuDat().equals(phieu.getMaPhieuDat())) {
                return "Trùng lịch với phiếu " + b.getMaPhieuDat() + " ("
                        + KhungGioUtil.fmtKhoangGio(b.getGioBatDau(), b.getGioKetThuc()) + ")";
            }
        }
        if (phieu.getNgayHat() != null && phieu.getNgayHat().equals(LocalDate.now())) {
            PhienPhong phien = phienPhongRepository
                    .findByPhongHat_MaPhongAndDangMoTrue(phong.getMaPhong()).orElse(null);
            if (phien != null && phongTrongService.phienCatKhungGio(
                    phien, phieu.getGioBatDau(), phieu.getGioKetThuc())) {
                return "Phòng " + phong.getMaPhong() + " đang có khách hát";
            }
        }
        return null;
    }

    private void guiThongBaoKhach(PhieuDatPhong phieu, String noiDung) {
        if (phieu.getKhachHang() == null || phieu.getKhachHang().getMaKH() == null) {
            return;
        }
        thongBaoService.guiChoKhachHang(phieu.getKhachHang().getMaKH(),
                SU_KIEN_KET_QUA_DAT_PHONG, noiDung, phieu.getMaPhieuDat());
    }

    private String noiGhiChu(String ghiChuCu, String ghiChuMoi) {
        if (ghiChuCu == null || ghiChuCu.isBlank()) {
            return ghiChuMoi.length() > 255 ? ghiChuMoi.substring(0, 255) : ghiChuMoi;
        }
        String gop = ghiChuCu + " | " + ghiChuMoi;
        return gop.length() > 255 ? gop.substring(0, 255) : gop;
    }

    private KhachHang taoKhachMoi(String sdt, String hoTen) {
        HangThanhVien hangThuong = hangThanhVienRepository.findById("THUONG").orElse(null);
        KhachHang kh = new KhachHang();
        kh.setMaKH(sinhMaKhach());
        kh.setHoTen(hoTen);
        kh.setSoDienThoai(sdt);
        kh.setEmail(null);
        kh.setHangThanhVien(hangThuong);
        kh.setDiemTichLuy(0);
        return khachHangRepository.save(kh);
    }

    private String sinhMaKhach() {
        int max = khachHangRepository.findTopByMaKHStartingWithOrderByMaKHDesc("TV-")
                .map(k -> {
                    try {
                        return Integer.parseInt(k.getMaKH().substring(3));
                    } catch (NumberFormatException ex) {
                        return 0;
                    }
                })
                .orElse(0);
        int next = Math.min(max + 1, MA_KHACH_MAX);
        return String.format("TV-%04d", next);
    }

    private String chuanHoaXacNhanQua(String value) {
        String v = value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
        if (v.isEmpty() || "sms".equals(v)) {
            return "SMS";
        }
        if ("email".equals(v)) {
            return "Email";
        }
        throw new ApiException(HttpStatus.BAD_REQUEST, "Kênh nhận xác nhận chỉ hỗ trợ SMS hoặc Email.");
    }

    private String sinhMaPhieuDat() {
        int max = phieuDatPhongRepository.findTopByMaPhieuDatStartingWithOrderByMaPhieuDatDesc("DP-")
                .map(p -> {
                    try {
                        return Integer.parseInt(p.getMaPhieuDat().substring(3));
                    } catch (NumberFormatException ex) {
                        return 0;
                    }
                })
                .orElse(0);
        int next = Math.min(max + 1, 9999);
        return String.format("DP-%04d", next);
    }
}
