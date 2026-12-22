package com.anh10.karaoke.service;

import com.anh10.karaoke.dto.AuthResponse;
import com.anh10.karaoke.dto.ThongBaoDto;
import com.anh10.karaoke.entity.TaiKhoan;
import com.anh10.karaoke.entity.ThongBao;
import com.anh10.karaoke.exception.ApiException;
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

    /** Ánh xạ loại sự kiện -> khóa badge hiển thị trên Sidebar. */
    private static final Map<String, String> BADGE_KEY_BY_EVENT = new LinkedHashMap<>();

    static {
        BADGE_KEY_BY_EVENT.put("pendingBookings", DAT_PHONG_MOI);
        BADGE_KEY_BY_EVENT.put("pendingOrders", GOI_MON_MOI);
        BADGE_KEY_BY_EVENT.put("pendingComplaints", KHIEU_NAI_MOI);
        BADGE_KEY_BY_EVENT.put("pendingImports", YC_NHAP_KHO);
    }

    private static final DateTimeFormatter TIMESTAMP_FORMAT = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    private final ThongBaoRepository thongBaoRepository;
    private final TaiKhoanRepository taiKhoanRepository;

    public ThongBaoService(ThongBaoRepository thongBaoRepository, TaiKhoanRepository taiKhoanRepository) {
        this.thongBaoRepository = thongBaoRepository;
        this.taiKhoanRepository = taiKhoanRepository;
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

    public ThongBaoDto.DongBoDto layGoiDongBo(AuthResponse currentUser) {
        String maTK = requireTaiKhoan(currentUser);
        long unreadCount = thongBaoRepository.countByTaiKhoanNhan_MaTaiKhoanAndDaDocFalse(maTK);

        Map<String, Long> badges = new LinkedHashMap<>();
        for (Map.Entry<String, String> entry : BADGE_KEY_BY_EVENT.entrySet()) {
            long count = thongBaoRepository
                    .countByTaiKhoanNhan_MaTaiKhoanAndDaDocFalseAndLoaiSuKien(maTK, entry.getValue());
            badges.put(entry.getKey(), count);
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
