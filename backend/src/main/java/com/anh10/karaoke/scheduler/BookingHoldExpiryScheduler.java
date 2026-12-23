package com.anh10.karaoke.scheduler;

import com.anh10.karaoke.entity.PhieuDatPhong;
import com.anh10.karaoke.entity.TaiKhoan;
import com.anh10.karaoke.repository.PhieuDatPhongRepository;
import com.anh10.karaoke.repository.TaiKhoanRepository;
import com.anh10.karaoke.service.NhanVienDatPhongService;
import com.anh10.karaoke.service.NhatKyService;
import com.anh10.karaoke.service.ThamSoService;
import com.anh10.karaoke.service.ThongBaoService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

/**
 * Tự động hủy các phiếu Đã xác nhận trong ngày hôm nay đã quá giờ giữ phòng TS02
 * (mặc định 15 phút) tính từ giờ bắt đầu mà khách chưa nhận phòng (MH07 - Phần 10).
 */
@Component
public class BookingHoldExpiryScheduler {

    private static final int PHUT_GIU_MAC_DINH = 15;

    private final PhieuDatPhongRepository phieuDatPhongRepository;
    private final ThamSoService thamSoService;
    private final NhatKyService nhatKyService;
    private final ThongBaoService thongBaoService;
    private final TaiKhoanRepository taiKhoanRepository;

    public BookingHoldExpiryScheduler(PhieuDatPhongRepository phieuDatPhongRepository,
                                      ThamSoService thamSoService,
                                      NhatKyService nhatKyService,
                                      ThongBaoService thongBaoService,
                                      TaiKhoanRepository taiKhoanRepository) {
        this.phieuDatPhongRepository = phieuDatPhongRepository;
        this.thamSoService = thamSoService;
        this.nhatKyService = nhatKyService;
        this.thongBaoService = thongBaoService;
        this.taiKhoanRepository = taiKhoanRepository;
    }

    /** Chạy mỗi 1 phút; trả về số phiếu đã tự động hủy. */
    @Scheduled(fixedRate = 60000L)
    @Transactional
    public int quetPhieuTreHan() {
        return quetPhieuTreHan(LocalDateTime.now());
    }

    /** Tách riêng để kiểm thử xác định được thời điểm hiện tại. */
    @Transactional
    public int quetPhieuTreHan(LocalDateTime now) {
        int phutGiu = layPhutGiuPhong();
        LocalDate homNay = now.toLocalDate();
        List<PhieuDatPhong> danhSach = phieuDatPhongRepository
                .findByNgayHatAndTrangThaiOrderByGioBatDauAsc(
                        homNay, NhanVienDatPhongService.TRANG_THAI_DA_XAC_NHAN);
        int soHuy = 0;
        for (PhieuDatPhong phieu : danhSach) {
            LocalTime gioBatDau = phieu.getGioBatDau();
            if (gioBatDau == null) {
                continue;
            }
            LocalDateTime hanGiu = LocalDateTime.of(homNay, gioBatDau).plusMinutes(phutGiu);
            if (!now.isAfter(hanGiu)) {
                continue;
            }
            String ghiChuMoi = "Hệ thống tự động hủy do quá thời gian giữ phòng " + phutGiu + " phút";
            phieu.setTrangThai(NhanVienDatPhongService.TRANG_THAI_DA_HUY);
            phieu.setGhiChu(gopGhiChu(phieu.getGhiChu(), ghiChuMoi));
            phieuDatPhongRepository.save(phieu);
            thongBaoService.danhDauDaDocTheoThamChieu(ThongBaoService.DAT_PHONG_MOI, phieu.getMaPhieuDat());
            soHuy++;

            String maPhong = phieu.getPhongHat() == null ? "" : phieu.getPhongHat().getMaPhong();
            nhatKyService.ghiTheoMaTaiKhoan(null, "TU_DONG_HUY_PHIEU", "PHIEUDATPHONG",
                    phieu.getMaPhieuDat(),
                    "Tự động hủy phiếu " + phieu.getMaPhieuDat() + " (phòng " + maPhong
                            + ", " + phieu.getNgayHat() + " " + gioBatDau
                            + ") do quá " + phutGiu + " phút giữ phòng.");

            String noiDungKhach = "Phiếu đặt phòng " + phieu.getMaPhieuDat() + " (phòng " + maPhong
                    + ", " + phieu.getNgayHat() + " " + gioBatDau
                    + ") đã tự động hủy do quá " + phutGiu + " phút giữ phòng.";
            if (phieu.getKhachHang() != null && phieu.getKhachHang().getMaKH() != null) {
                TaiKhoan tk = taiKhoanRepository
                        .findByKhachHang_MaKH(phieu.getKhachHang().getMaKH()).orElse(null);
                if (tk != null) {
                    thongBaoService.guiChoTaiKhoan(tk.getMaTaiKhoan(),
                            NhanVienDatPhongService.SU_KIEN_KET_QUA_DAT_PHONG,
                            noiDungKhach, phieu.getMaPhieuDat());
                }
            }
            thongBaoService.guiChoVaiTro("NHAN_VIEN",
                    NhanVienDatPhongService.SU_KIEN_KET_QUA_DAT_PHONG,
                    "Phiếu " + phieu.getMaPhieuDat() + " (phòng " + maPhong
                            + ") đã tự động hủy do quá " + phutGiu + " phút giữ phòng.",
                    phieu.getMaPhieuDat());
        }
        return soHuy;
    }

    private int layPhutGiuPhong() {
        try {
            int ts = thamSoService.getInt("TS02");
            if (ts > 0) {
                return ts;
            }
        } catch (RuntimeException ignored) {
            // Dùng giá trị mặc định 15 phút
        }
        return PHUT_GIU_MAC_DINH;
    }

    private String gopGhiChu(String ghiChuCu, String ghiChuMoi) {
        String gop = (ghiChuCu == null || ghiChuCu.isBlank()) ? ghiChuMoi : ghiChuCu + " | " + ghiChuMoi;
        return gop.length() > 255 ? gop.substring(0, 255) : gop;
    }
}
