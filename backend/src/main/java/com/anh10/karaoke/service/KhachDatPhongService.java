package com.anh10.karaoke.service;

import com.anh10.karaoke.dto.AuthResponse;
import com.anh10.karaoke.dto.CustomerBookingRequest;
import com.anh10.karaoke.dto.CustomerDashboardResponse;
import com.anh10.karaoke.dto.PhieuDatPhongDto;
import com.anh10.karaoke.dto.ServiceOrderResponse;
import com.anh10.karaoke.dto.SessionInfoDto;
import com.anh10.karaoke.entity.HangThanhVien;
import com.anh10.karaoke.entity.KhachHang;
import com.anh10.karaoke.entity.PhieuDatPhong;
import com.anh10.karaoke.entity.PhongHat;
import com.anh10.karaoke.exception.ApiException;
import com.anh10.karaoke.repository.KhachHangRepository;
import com.anh10.karaoke.repository.MasterRepositories.PhongHatRepository;
import com.anh10.karaoke.repository.PhienPhongRepository;
import com.anh10.karaoke.repository.PhieuDatPhongRepository;
import com.anh10.karaoke.repository.PhieuGoiDichVuRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

/**
 * Service đặt phòng trực tuyến của khách hàng (MH03):
 * kiểm tra RB05, RB06, RB07, RB18 và phát thông báo DAT_PHONG_MOI cho Nhân viên.
 */
@Service
public class KhachDatPhongService {

    public static final String KENH_ONLINE = "Online";
    public static final String TRANG_THAI_CHO_XAC_NHAN = "Chờ xác nhận";

    private static final int MA_PHIEU_MAX = 9999;

    private final PhongHatRepository phongHatRepository;
    private final PhieuDatPhongRepository phieuDatPhongRepository;
    private final KhachHangRepository khachHangRepository;
    private final PhongTrongService phongTrongService;
    private final ThongBaoService thongBaoService;
    private final PhienPhongRepository phienPhongRepository;
    private final PhieuGoiDichVuRepository phieuGoiDichVuRepository;
    private final ServiceOrderMapper serviceOrderMapper;

    public KhachDatPhongService(PhongHatRepository phongHatRepository,
                                PhieuDatPhongRepository phieuDatPhongRepository,
                                KhachHangRepository khachHangRepository,
                                PhongTrongService phongTrongService,
                                ThongBaoService thongBaoService,
                                PhienPhongRepository phienPhongRepository,
                                PhieuGoiDichVuRepository phieuGoiDichVuRepository,
                                ServiceOrderMapper serviceOrderMapper) {
        this.phongHatRepository = phongHatRepository;
        this.phieuDatPhongRepository = phieuDatPhongRepository;
        this.khachHangRepository = khachHangRepository;
        this.phongTrongService = phongTrongService;
        this.thongBaoService = thongBaoService;
        this.phienPhongRepository = phienPhongRepository;
        this.phieuGoiDichVuRepository = phieuGoiDichVuRepository;
        this.serviceOrderMapper = serviceOrderMapper;
    }

    @Transactional
    public PhieuDatPhongDto datPhong(CustomerBookingRequest req, AuthResponse currentUser) {
        if (currentUser == null || currentUser.getMaKH() == null || currentUser.getMaKH().isBlank()) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Bạn cần đăng nhập tài khoản khách hàng để đặt phòng.");
        }

        // RB06: khung giờ hợp lệ (hỗ trợ khung giờ qua nửa đêm, tối đa 12 giờ)
        if (!KhungGioUtil.hopLe(req.getGioBatDau(), req.getGioKetThuc())) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Khung giờ không hợp lệ: giờ kết thúc phải sau giờ nhận phòng (ca qua đêm tối đa 12 giờ).");
        }
        if (req.getSoNguoi() == null || req.getSoNguoi() <= 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Số người phải lớn hơn 0.");
        }
        if (req.getNgayHat() == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Vui lòng chọn ngày hát.");
        }
        LocalDateTime thoiDiemBatDau = req.getNgayHat().atTime(req.getGioBatDau());
        if (thoiDiemBatDau.isBefore(LocalDateTime.now().minusMinutes(ThoiGianRangBuocUtil.SAI_SO_TUONG_LAI_PHUT))) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Không thể đặt phòng trong quá khứ. Vui lòng chọn ngày và giờ bắt đầu từ hiện tại trở đi.");
        }

        String xacNhanQua = chuanHoaXacNhanQua(req.getXacNhanQua());

        // Khóa dòng phòng để tuần tự hóa việc kiểm tra trùng lịch (RB07)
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

        KhachHang khachHang = khachHangRepository.findById(currentUser.getMaKH())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,
                        "Không tìm thấy hồ sơ khách hàng: " + currentUser.getMaKH()));

        // RB18: khách online luôn gán kênh Online, trạng thái Chờ xác nhận, MaKH = currentUser.maKH
        PhieuDatPhong phieu = new PhieuDatPhong();
        phieu.setMaPhieuDat(sinhMaPhieuDat());
        phieu.setNgayLap(LocalDateTime.now());
        phieu.setKenhDat(KENH_ONLINE);
        phieu.setTrangThai(TRANG_THAI_CHO_XAC_NHAN);
        phieu.setNgayHat(req.getNgayHat());
        phieu.setGioBatDau(req.getGioBatDau());
        phieu.setGioKetThuc(req.getGioKetThuc());
        phieu.setSoNguoi(req.getSoNguoi());
        phieu.setTienCoc(BigDecimal.ZERO);
        phieu.setXacNhanQua(xacNhanQua);
        phieu.setGhiChu(req.getGhiChu() == null ? null : req.getGhiChu().trim());
        phieu.setPhongHat(phong);
        phieu.setKhachHang(khachHang);
        phieu.setNhanVienXacNhan(null);
        phieu = phieuDatPhongRepository.save(phieu);

        thongBaoService.guiChoVaiTro(
                "NHAN_VIEN",
                ThongBaoService.DAT_PHONG_MOI,
                "Khách hàng " + khachHang.getHoTen() + " vừa gửi yêu cầu đặt phòng " + phieu.getMaPhieuDat()
                        + " (" + phong.getMaPhong() + ", " + req.getNgayHat() + " "
                        + req.getGioBatDau() + " - " + req.getGioKetThuc() + ").",
                phieu.getMaPhieuDat());

        return PhieuDatPhongDto.from(phieu);
    }

    /** MH05: tổng hợp hồ sơ thành viên, phiên đang hát, lịch sử đặt phòng & gọi dịch vụ của chính khách. */
    @Transactional(readOnly = true)
    public CustomerDashboardResponse layHoSoGiaoDichKhach(AuthResponse currentUser) {
        String maKH = requireMaKH(currentUser);
        KhachHang kh = khachHangRepository.findById(maKH)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,
                        "Không tìm thấy hồ sơ khách hàng: " + maKH));
        HangThanhVien hang = kh.getHangThanhVien();

        List<SessionInfoDto> phienDangHat = phienPhongRepository
                .findByKhachHang_MaKHAndDangMoTrue(maKH)
                .stream()
                .map(p -> SessionInfoDto.from(p, maKH))
                .toList();

        List<PhieuDatPhongDto> lichSuDatPhong = phieuDatPhongRepository
                .findByKhachHang_MaKHOrderByNgayHatDescGioBatDauDesc(maKH)
                .stream()
                .map(PhieuDatPhongDto::from)
                .toList();

        List<ServiceOrderResponse> lichSuGoiDichVu = phieuGoiDichVuRepository
                .findByKhachHang_MaKHOrderByThoiGianGoiDesc(maKH)
                .stream()
                .map(serviceOrderMapper::toDto)
                .toList();

        return new CustomerDashboardResponse(
                kh.getMaKH(),
                kh.getHoTen(),
                kh.getSoDienThoai(),
                hang == null ? null : hang.getMaHang(),
                hang == null ? "Thường" : hang.getTenHang(),
                hang == null ? 0 : hang.getPhanTramGiam(),
                kh.getDiemTichLuy(),
                phienDangHat,
                lichSuDatPhong,
                lichSuGoiDichVu);
    }

    /** MH05: khách tự hủy phiếu của chính mình khi còn ở trạng thái Chờ xác nhận. */
    @Transactional
    public PhieuDatPhongDto khachTuHuyPhieuCho(String maPhieu, AuthResponse currentUser) {
        String maKH = requireMaKH(currentUser);
        if (maPhieu == null || maPhieu.isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Thiếu mã phiếu đặt phòng.");
        }
        PhieuDatPhong phieu = phieuDatPhongRepository.findById(maPhieu.trim())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,
                        "Không tìm thấy phiếu đặt phòng: " + maPhieu));
        String chuPhieu = phieu.getKhachHang() == null ? null : phieu.getKhachHang().getMaKH();
        if (!maKH.equals(chuPhieu)) {
            throw new ApiException(HttpStatus.FORBIDDEN,
                    "Bạn chỉ được hủy phiếu đặt phòng của chính mình.");
        }
        if (!TRANG_THAI_CHO_XAC_NHAN.equals(phieu.getTrangThai())) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Chỉ có thể tự hủy phiếu đang ở trạng thái Chờ xác nhận. "
                            + "Phiếu hiện tại: " + phieu.getTrangThai() + ".");
        }

        phieu.setTrangThai("Đã hủy");
        String ghiChuCu = phieu.getGhiChu();
        String ghiChuMoi = "Khách tự hủy yêu cầu";
        String gop = (ghiChuCu == null || ghiChuCu.isBlank()) ? ghiChuMoi : ghiChuCu + " | " + ghiChuMoi;
        phieu.setGhiChu(gop.length() > 255 ? gop.substring(0, 255) : gop);
        phieu = phieuDatPhongRepository.save(phieu);

        // Giảm badge chờ duyệt bên Nhân viên và báo cho Nhân viên biết phiếu đã bị hủy
        thongBaoService.danhDauDaDocTheoThamChieu(ThongBaoService.DAT_PHONG_MOI, phieu.getMaPhieuDat());
        String tenKhach = phieu.getKhachHang() == null ? "Khách" : phieu.getKhachHang().getHoTen();
        thongBaoService.guiChoVaiTro("NHAN_VIEN", NhanVienDatPhongService.SU_KIEN_KET_QUA_DAT_PHONG,
                "Khách hàng " + tenKhach + " đã tự hủy phiếu đặt phòng " + phieu.getMaPhieuDat()
                        + " (phòng " + phieu.getPhongHat().getMaPhong() + ").",
                phieu.getMaPhieuDat());

        return PhieuDatPhongDto.from(phieu);
    }

    private String requireMaKH(AuthResponse currentUser) {
        if (currentUser == null || currentUser.getMaKH() == null || currentUser.getMaKH().isBlank()) {
            throw new ApiException(HttpStatus.FORBIDDEN,
                    "Chỉ tài khoản khách hàng được xem phiếu của mình.");
        }
        return currentUser.getMaKH();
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
        int next = Math.min(max + 1, MA_PHIEU_MAX);
        return String.format("DP-%04d", next);
    }
}
