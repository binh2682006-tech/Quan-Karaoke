package com.anh10.karaoke.scheduler;

import com.anh10.karaoke.entity.PhienPhong;
import com.anh10.karaoke.repository.PhienPhongRepository;
import com.anh10.karaoke.repository.ThongBaoRepository;
import com.anh10.karaoke.service.NhatKyService;
import com.anh10.karaoke.service.ThongBaoService;
import com.anh10.karaoke.service.ThoiGianRangBuocUtil;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Cảnh báo các phiên phòng đang hát đã quá giờ kết thúc dự kiến từ 30 phút trở lên.
 * Giữ phiên mở trên MH09 để Nhân viên thu tiền đầy đủ trước khi đóng phòng (an toàn tài chính).
 */
@Component
public class RoomOvertimeAlertScheduler {

    public static final String SU_KIEN_QUA_GIO = "CANH_BAO_QUA_GIO";
    public static final long PHUT_CANH_BAO_QUA_GIO = 30L;

    private final PhienPhongRepository phienPhongRepository;
    private final ThongBaoRepository thongBaoRepository;
    private final ThongBaoService thongBaoService;
    private final NhatKyService nhatKyService;

    public RoomOvertimeAlertScheduler(PhienPhongRepository phienPhongRepository,
                                      ThongBaoRepository thongBaoRepository,
                                      ThongBaoService thongBaoService,
                                      NhatKyService nhatKyService) {
        this.phienPhongRepository = phienPhongRepository;
        this.thongBaoRepository = thongBaoRepository;
        this.thongBaoService = thongBaoService;
        this.nhatKyService = nhatKyService;
    }

    /** Chạy mỗi 1 phút; trả về số phiên mới phát cảnh báo quá giờ. */
    @Scheduled(fixedRate = 60000L)
    @Transactional
    public int quetPhongQuaGio() {
        return quetPhongQuaGio(LocalDateTime.now());
    }

    @Transactional
    public int quetPhongQuaGio(LocalDateTime now) {
        List<PhienPhong> dangMo = phienPhongRepository.findByDangMoTrue();
        int soCanhBao = 0;
        for (PhienPhong phien : dangMo) {
            LocalDateTime duKienRa = ThoiGianRangBuocUtil.gioKetThucDuKienPhien(phien);
            if (duKienRa == null) {
                continue;
            }
            LocalDateTime hanCanhBao = duKienRa.plusMinutes(PHUT_CANH_BAO_QUA_GIO);
            if (!now.isAfter(hanCanhBao)) {
                continue;
            }
            String maPhien = phien.getMaPhienCode();
            if (maPhien == null || maPhien.isBlank()) {
                continue;
            }
            // Chỉ cảnh báo 1 lần cho mỗi phiên để tránh spam mỗi phút
            if (thongBaoRepository.existsByLoaiSuKienAndMaThamChieu(SU_KIEN_QUA_GIO, maPhien)) {
                continue;
            }
            long soPhutQua = Duration.between(duKienRa, now).toMinutes();
            String maPhong = phien.getPhongHat() == null ? "" : phien.getPhongHat().getMaPhong();
            String noiDung = "Cảnh báo: Phòng " + maPhong + " (phiên " + maPhien
                    + ") đã quá giờ kết thúc dự kiến " + soPhutQua
                    + " phút (dự kiến " + ThoiGianRangBuocUtil.fmtNgayGio(duKienRa)
                    + "). Vui lòng kiểm tra và thanh toán tại MH09.";

            thongBaoService.guiChoVaiTro("NHAN_VIEN", SU_KIEN_QUA_GIO, noiDung, maPhien);
            thongBaoService.guiChoVaiTro("QUAN_LY", SU_KIEN_QUA_GIO, noiDung, maPhien);
            nhatKyService.ghiTheoMaTaiKhoan(null, SU_KIEN_QUA_GIO, "PHIENPHONG", maPhien, noiDung);
            soCanhBao++;
        }
        return soCanhBao;
    }
}
