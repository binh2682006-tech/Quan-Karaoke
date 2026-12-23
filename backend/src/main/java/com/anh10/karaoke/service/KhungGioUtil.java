package com.anh10.karaoke.service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;

/**
 * Chuẩn hóa khung giờ đặt phòng theo giờ 24h, hỗ trợ khung giờ qua nửa đêm.
 * Mọi khoảng thời gian được quy đổi thành phút tính từ 00:00 của ngày hát;
 * nếu giờ kết thúc <= giờ bắt đầu thì cộng thêm 1 ngày (1440 phút).
 */
public final class KhungGioUtil {

    public static final long PHUT_MOI_NGAY = 24 * 60L;
    public static final long PHUT_TOI_DA = 12 * 60L;

    private KhungGioUtil() {
    }

    public static long phut(LocalTime thoiGian) {
        return thoiGian.getHour() * 60L + thoiGian.getMinute();
    }

    /** Phút kết thúc tính từ 00:00 ngày hát (đã cộng ngày nếu khung giờ qua nửa đêm). */
    public static long phutKetThuc(LocalTime batDau, LocalTime ketThuc) {
        long bd = phut(batDau);
        long kt = phut(ketThuc);
        return kt <= bd ? kt + PHUT_MOI_NGAY : kt;
    }

    /** Thời lượng khung giờ (phút), luôn dương nếu khung giờ qua nửa đêm. */
    public static long thoiLuongPhut(LocalTime batDau, LocalTime ketThuc) {
        return phutKetThuc(batDau, ketThuc) - phut(batDau);
    }

    /** Khung giờ hợp lệ: thời lượng > 0 và <= 12 giờ (bao gồm khung giờ qua nửa đêm). */
    public static boolean hopLe(LocalTime batDau, LocalTime ketThuc) {
        if (batDau == null || ketThuc == null) {
            return false;
        }
        long thoiLuong = thoiLuongPhut(batDau, ketThuc);
        return thoiLuong > 0 && thoiLuong <= PHUT_TOI_DA;
    }

    /** Hai khung giờ [batDau, ketThuc) của hai ngày hát có giao nhau không (kể cả ca qua đêm). */
    public static boolean giaoNhau(LocalDate ngayA, LocalTime bdA, LocalTime ktA,
                                   LocalDate ngayB, LocalTime bdB, LocalTime ktB) {
        if (ngayA == null || ngayB == null || bdA == null || ktA == null
                || bdB == null || ktB == null) {
            return false;
        }
        long lechNgay = ChronoUnit.DAYS.between(ngayA, ngayB) * PHUT_MOI_NGAY;
        long aBatDau = phut(bdA);
        long aKetThuc = phutKetThuc(bdA, ktA);
        long bBatDau = lechNgay + phut(bdB);
        long bKetThuc = lechNgay + phutKetThuc(bdB, ktB);
        return aBatDau < bKetThuc && bBatDau < aKetThuc;
    }

    /** Định dạng khoảng giờ HH:mm - HH:mm kèm nhãn (+1 ngày) nếu qua nửa đêm. */
    public static String fmtKhoangGio(LocalTime batDau, LocalTime ketThuc) {
        if (batDau == null || ketThuc == null) {
            return "--:-- - --:--";
        }
        String khoang = batDau + " - " + ketThuc;
        return phut(ketThuc) <= phut(batDau) ? khoang + " (+1 ngày)" : khoang;
    }
}
