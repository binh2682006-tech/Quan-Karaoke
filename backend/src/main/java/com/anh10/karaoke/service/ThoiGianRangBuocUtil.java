package com.anh10.karaoke.service;

import com.anh10.karaoke.entity.PhienPhong;
import com.anh10.karaoke.entity.PhieuDatPhong;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * Chuẩn hóa các mốc thời gian tuyệt đối cho ràng buộc nhận phòng và kết thúc phiên:
 * - Nhận phòng từ phiếu đặt: sớm nhất trước giờ hẹn 60 phút, muộn nhất là giờ kết thúc đặt.
 * - Kết thúc/thanh toán: muộn nhất là giờ kết thúc dự kiến + 60 phút.
 * Mọi phép so sánh dùng LocalDateTime (ngày + giờ), hỗ trợ ca qua nửa đêm.
 */
public final class ThoiGianRangBuocUtil {

    public static final long PHUT_CHO_PHEP = 60L;
    public static final long THOI_LUONG_VANG_LAI_PHUT = 120L;
    public static final long SAI_SO_TUONG_LAI_PHUT = 5L;

    private static final DateTimeFormatter GIO_FORMAT = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter NGAY_GIO_FORMAT = DateTimeFormatter.ofPattern("HH:mm dd/MM/yyyy");

    private ThoiGianRangBuocUtil() {
    }

    /** Thời điểm bắt đầu theo lịch đặt (ngày hát + giờ bắt đầu). */
    public static LocalDateTime batDauDat(PhieuDatPhong phieu) {
        if (phieu == null || phieu.getNgayHat() == null || phieu.getGioBatDau() == null) {
            return null;
        }
        return phieu.getNgayHat().atTime(phieu.getGioBatDau());
    }

    /** Thời điểm kết thúc theo lịch đặt (cộng 1 ngày nếu khung giờ qua nửa đêm). */
    public static LocalDateTime ketThucDat(PhieuDatPhong phieu) {
        if (phieu == null || phieu.getNgayHat() == null || phieu.getGioBatDau() == null
                || phieu.getGioKetThuc() == null) {
            return null;
        }
        LocalDateTime batDau = batDauDat(phieu);
        LocalDateTime ketThuc = phieu.getNgayHat().atTime(phieu.getGioKetThuc());
        if (!ketThuc.isAfter(batDau)) {
            ketThuc = ketThuc.plusDays(1);
        }
        return ketThuc;
    }

    /** Giờ nhận phòng sớm nhất: trước giờ bắt đầu đặt tối đa 60 phút. */
    public static LocalDateTime gioNhanSomNhat(PhieuDatPhong phieu) {
        LocalDateTime batDau = batDauDat(phieu);
        return batDau == null ? null : batDau.minusMinutes(PHUT_CHO_PHEP);
    }

    /** Giờ nhận phòng muộn nhất: giờ kết thúc đặt. */
    public static LocalDateTime gioNhanMuonNhat(PhieuDatPhong phieu) {
        return ketThucDat(phieu);
    }

    /** Ngày của phiên khi dữ liệu cũ chưa có NgayVao. */
    public static LocalDate ngayVaoPhien(PhienPhong phien) {
        if (phien == null) {
            return null;
        }
        if (phien.getNgayVao() != null) {
            return phien.getNgayVao();
        }
        PhieuDatPhong phieu = phien.getPhieuDatPhong();
        if (phieu != null && phieu.getNgayHat() != null && phien.getGioVao() != null) {
            LocalDateTime somNhat = gioNhanSomNhat(phieu);
            LocalDateTime muonNhat = gioNhanMuonNhat(phieu);
            if (somNhat != null && muonNhat != null) {
                for (LocalDate ungVien : new LocalDate[]{
                        phieu.getNgayHat().minusDays(1),
                        phieu.getNgayHat(),
                        phieu.getNgayHat().plusDays(1)}) {
                    LocalDateTime moc = ungVien.atTime(phien.getGioVao());
                    if (!moc.isBefore(somNhat) && !moc.isAfter(muonNhat)) {
                        return ungVien;
                    }
                }
            }
            return phieu.getNgayHat();
        }
        return LocalDate.now();
    }

    /** Thời điểm bắt đầu thực tế của phiên (ngày vào + giờ vào). */
    public static LocalDateTime gioVaoPhien(PhienPhong phien) {
        if (phien == null || phien.getGioVao() == null) {
            return null;
        }
        LocalDate ngay = ngayVaoPhien(phien);
        return ngay.atTime(phien.getGioVao()).withSecond(0).withNano(0);
    }

    /** Thời điểm kết thúc dự kiến của phiên (theo phiếu đặt hoặc GioRaDuKien của phiên). */
    public static LocalDateTime gioKetThucDuKienPhien(PhienPhong phien) {
        if (phien == null) {
            return null;
        }
        LocalDateTime gioVao = gioVaoPhien(phien);
        PhieuDatPhong phieu = phien.getPhieuDatPhong();
        if (phieu != null) {
            LocalDateTime ketThucDat = ketThucDat(phieu);
            if (ketThucDat != null) {
                return ketThucDat;
            }
        }
        if (gioVao == null || phien.getGioRaDuKien() == null) {
            return gioVao;
        }
        LocalDateTime ketThuc = gioVao.toLocalDate().atTime(phien.getGioRaDuKien()).withSecond(0).withNano(0);
        if (!ketThuc.isAfter(gioVao)) {
            ketThuc = ketThuc.plusDays(1);
        }
        return ketThuc;
    }

    /** Giờ ra tối đa: giờ kết thúc dự kiến + 60 phút. */
    public static LocalDateTime gioRaToiDa(PhienPhong phien) {
        LocalDateTime ketThucDuKien = gioKetThucDuKienPhien(phien);
        return ketThucDuKien == null ? null : ketThucDuKien.plusMinutes(PHUT_CHO_PHEP);
    }

    /**
     * Chọn mốc ngày + giờ nằm trong [tu, den] cho một giờ HH:mm (hỗ trợ qua nửa đêm).
     * Trả null nếu không có mốc nào hợp lệ.
     */
    public static LocalDateTime phanGiaiGioTrongKhoang(LocalTime gio, LocalDateTime tu, LocalDateTime den) {
        if (gio == null || tu == null || den == null) {
            return null;
        }
        LocalDate batDau = tu.toLocalDate().minusDays(1);
        LocalDate ketThuc = den.toLocalDate().plusDays(1);
        for (LocalDate ngay = batDau; !ngay.isAfter(ketThuc); ngay = ngay.plusDays(1)) {
            LocalDateTime moc = ngay.atTime(gio).withSecond(0).withNano(0);
            if (!moc.isBefore(tu) && !moc.isAfter(den)) {
                return moc;
            }
        }
        return null;
    }

    /**
     * Chọn mốc ngày + giờ gần khoảng [tu, den] nhất (dùng để phân loại lỗi sớm/muộn).
     */
    public static LocalDateTime mocGanNhat(LocalTime gio, LocalDateTime tu, LocalDateTime den) {
        if (gio == null || tu == null || den == null) {
            return null;
        }
        LocalDateTime totNhat = null;
        long lechTotNhat = Long.MAX_VALUE;
        LocalDate batDau = tu.toLocalDate().minusDays(1);
        LocalDate ketThuc = den.toLocalDate().plusDays(1);
        for (LocalDate ngay = batDau; !ngay.isAfter(ketThuc); ngay = ngay.plusDays(1)) {
            LocalDateTime moc = ngay.atTime(gio).withSecond(0).withNano(0);
            long lech;
            if (moc.isBefore(tu)) {
                lech = java.time.Duration.between(moc, tu).toMinutes();
            } else if (moc.isAfter(den)) {
                lech = java.time.Duration.between(den, moc).toMinutes();
            } else {
                lech = 0;
            }
            if (lech < lechTotNhat) {
                lechTotNhat = lech;
                totNhat = moc;
            }
        }
        return totNhat;
    }

    public static String fmtGio(LocalTime gio) {
        return gio == null ? "--:--" : gio.format(GIO_FORMAT);
    }

    public static String fmtNgayGio(LocalDateTime moc) {
        return moc == null ? "--:--" : moc.format(NGAY_GIO_FORMAT);
    }
}
