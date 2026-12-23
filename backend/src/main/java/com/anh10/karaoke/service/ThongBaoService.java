package com.anh10.karaoke.service;

import com.anh10.karaoke.dto.AuthResponse;
import com.anh10.karaoke.dto.ThongBaoDto;
import com.anh10.karaoke.entity.TaiKhoan;
import com.anh10.karaoke.entity.ThongBao;
import com.anh10.karaoke.exception.ApiException;
import com.anh10.karaoke.repository.KhieuNaiRepository;
import com.anh10.karaoke.repository.PhieuDatPhongRepository;
import com.anh10.karaoke.repository.PhieuGoiDichVuRepository;
import com.anh10.karaoke.repository.PhieuNhapHangRepository;
import com.anh10.karaoke.repository.TaiKhoanRepository;
import com.anh10.karaoke.repository.ThongBaoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Dịch vụ thông báo theo sự kiện (THONGBAO) và tổng hợp gói đồng bộ badge cho HTTP Polling 4 giây.
 */
@Service
public class ThongBaoService {

    public static final String DAT_PHONG_MOI = "DAT_PHONG_MOI";
    public static final String GOI_MON_MOI = "GOI_MON_MOI";
    public static final String KHIEU_NAI_MOI = "KHIEU_NAI_MOI";
    public static final String KQ_KHIEU_NAI = "KQ_KHIEU_NAI";
    public static final String YC_NHAP_KHO = "YC_NHAP_KHO";
    public static final String KQ_NHAP_KHO = "KQ_NHAP_KHO";
    public static final String KQ_GOI_DICH_VU = "KQ_GOI_DICH_VU";
    public static final String PHONG_DANG_HAT = "PHONG_DANG_HAT";
    public static final String KET_THUC_PHONG = "KET_THUC_PHONG";

    private static final DateTimeFormatter TIMESTAMP_FORMAT = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    private final ThongBaoRepository thongBaoRepository;
    private final TaiKhoanRepository taiKhoanRepository;
    private final PhieuDatPhongRepository phieuDatPhongRepository;
    private final PhieuGoiDichVuRepository phieuGoiDichVuRepository;
    private final KhieuNaiRepository khieuNaiRepository;
    private final PhieuNhapHangRepository phieuNhapHangRepository;

    public ThongBaoService(ThongBaoRepository thongBaoRepository,
                           TaiKhoanRepository taiKhoanRepository,
                           PhieuDatPhongRepository phieuDatPhongRepository,
                           PhieuGoiDichVuRepository phieuGoiDichVuRepository,
                           KhieuNaiRepository khieuNaiRepository,
                           PhieuNhapHangRepository phieuNhapHangRepository) {
        this.thongBaoRepository = thongBaoRepository;
        this.taiKhoanRepository = taiKhoanRepository;
        this.phieuDatPhongRepository = phieuDatPhongRepository;
        this.phieuGoiDichVuRepository = phieuGoiDichVuRepository;
        this.khieuNaiRepository = khieuNaiRepository;
        this.phieuNhapHangRepository = phieuNhapHangRepository;
    }

    /** Gửi thông báo tới tài khoản gắn với hồ sơ khách hàng (nếu có). */
    @Transactional
    public void guiChoKhachHang(String maKH, String loaiSuKien, String noiDung, String maThamChieu) {
        if (maKH == null || maKH.isBlank()) {
            return;
        }
        taiKhoanRepository.findByKhachHang_MaKH(maKH)
                .ifPresent(tk -> luu(tk, loaiSuKien, noiDung, maThamChieu));
    }

    @Transactional
    public ThongBao guiChoTaiKhoan(String maTaiKhoan, String loaiSuKien, String noiDung, String maThamChieu) {
        if (maTaiKhoan == null || maTaiKhoan.isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Thiếu tài khoản nhận thông báo.");
        }
        TaiKhoan tk = taiKhoanRepository.findById(maTaiKhoan)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,
                        "Không tìm thấy tài khoản nhận thông báo: " + maTaiKhoan));
        return luu(tk, loaiSuKien, noiDung, maThamChieu);
    }

    @Transactional
    public List<ThongBao> guiChoVaiTro(String maVaiTro, String loaiSuKien, String noiDung, String maThamChieu) {
        if (maVaiTro == null || maVaiTro.isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Thiếu vai trò nhận thông báo.");
        }
        List<TaiKhoan> nhan = taiKhoanRepository
                .findByNhomNguoiDung_MaVaiTroAndTrangThai(maVaiTro, "Hoạt động");
        List<ThongBao> daGui = new ArrayList<>();
        for (TaiKhoan tk : nhan) {
            daGui.add(luu(tk, loaiSuKien, noiDung, maThamChieu));
        }
        return daGui;
    }

    private ThongBao luu(TaiKhoan tk, String loaiSuKien, String noiDung, String maThamChieu) {
        ThongBao tb = new ThongBao();
        tb.setTaiKhoanNhan(tk);
        tb.setLoaiSuKien(loaiSuKien);
        tb.setNoiDung(noiDung == null ? "" : noiDung.trim());
        tb.setMaThamChieu(maThamChieu);
        tb.setDaDoc(false);
        tb.setThoiGian(LocalDateTime.now());
        return thongBaoRepository.save(tb);
    }

    public List<ThongBaoDto> layDanhSach(AuthResponse currentUser) {
        String maTK = requireTaiKhoan(currentUser);
        return thongBaoRepository
                .findTop25ByTaiKhoanNhan_MaTaiKhoanOrderByThoiGianDescMaTBDesc(maTK)
                .stream()
                .map(ThongBaoDto::from)
                .toList();
    }

    @Transactional
    public void danhDauDaDoc(Integer maTB, AuthResponse currentUser) {
        String maTK = requireTaiKhoan(currentUser);
        ThongBao tb = thongBaoRepository.findById(maTB)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,
                        "Không tìm thấy thông báo."));
        if (tb.getTaiKhoanNhan() == null || !maTK.equals(tb.getTaiKhoanNhan().getMaTaiKhoan())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Thông báo không thuộc tài khoản của bạn.");
        }
        if (!Boolean.TRUE.equals(tb.getDaDoc())) {
            tb.setDaDoc(true);
            thongBaoRepository.save(tb);
        }
    }

    @Transactional
    public int danhDauDaDocTatCa(AuthResponse currentUser) {
        String maTK = requireTaiKhoan(currentUser);
        return thongBaoRepository.danhDauDaDocTatCa(maTK);
    }

    /** Đánh dấu đã đọc các thông báo cùng loại và mã tham chiếu (VD khi phiếu đã được xử lý). */
    @Transactional
    public int danhDauDaDocTheoThamChieu(String loaiSuKien, String maThamChieu) {
        return thongBaoRepository.danhDauDaDocTheoThamChieu(loaiSuKien, maThamChieu);
    }

    /**
     * Gói đồng bộ cho HTTP Polling 4 giây:
     * - unreadCount: số thông báo chưa đọc của tài khoản (dùng cho chuông).
     * - badges: đếm trực tiếp từ 4 bảng nghiệp vụ (nguồn sự thật của chấm đỏ Sidebar),
     *   không phụ thuộc trạng thái đã đọc của thông báo.
     */
    @Transactional(readOnly = true)
    public ThongBaoDto.DongBoDto layGoiDongBo(AuthResponse currentUser) {
        String maTK = requireTaiKhoan(currentUser);
        long unreadCount = thongBaoRepository.countByTaiKhoanNhan_MaTaiKhoanAndDaDocFalse(maTK);

        Map<String, Long> badges = new LinkedHashMap<>();
        boolean noiBo = currentUser != null
                && ("NHAN_VIEN".equals(currentUser.getRole()) || "QUAN_LY".equals(currentUser.getRole()));
        if (noiBo) {
            badges.put("pendingBookings",
                    phieuDatPhongRepository.countByTrangThai("Chờ xác nhận"));
            badges.put("pendingOrders",
                    phieuGoiDichVuRepository.countByTrangThai("Chờ xác nhận"));
            badges.put("pendingComplaints",
                    khieuNaiRepository.countByTrangThai(KhieuNaiService.CHO_XU_LY));
            badges.put("pendingImports",
                    phieuNhapHangRepository.countByTrangThai("Chờ duyệt"));
        } else {
            badges.put("pendingBookings", 0L);
            badges.put("pendingOrders", 0L);
            badges.put("pendingComplaints", 0L);
            badges.put("pendingImports", 0L);
        }

        LocalDateTime last = thongBaoRepository.timThoiGianMoiNhat(maTK);
        String lastEventTimestamp = last == null ? null : last.format(TIMESTAMP_FORMAT);

        return new ThongBaoDto.DongBoDto(unreadCount, badges, lastEventTimestamp);
    }

    private String requireTaiKhoan(AuthResponse currentUser) {
        if (currentUser == null || currentUser.getMaTaiKhoan() == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Bạn cần đăng nhập để xem thông báo.");
        }
        return currentUser.getMaTaiKhoan();
    }
}
