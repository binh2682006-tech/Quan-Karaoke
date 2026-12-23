package com.anh10.karaoke;

import com.anh10.karaoke.entity.PhienPhong;
import com.anh10.karaoke.entity.PhieuDatPhong;
import com.anh10.karaoke.service.ThoiGianRangBuocUtil;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class ThoiGianRangBuocUtilTest {

    @Test
    void phieuQuaDemTinhDungKhoangNhanPhongVaKetThuc() {
        PhieuDatPhong phieu = new PhieuDatPhong();
        phieu.setNgayHat(LocalDate.of(2026, 12, 23));
        phieu.setGioBatDau(LocalTime.of(22, 0));
        phieu.setGioKetThuc(LocalTime.of(1, 0));

        assertEquals(LocalDateTime.of(2026, 12, 23, 22, 0), ThoiGianRangBuocUtil.batDauDat(phieu));
        assertEquals(LocalDateTime.of(2026, 12, 24, 1, 0), ThoiGianRangBuocUtil.ketThucDat(phieu));
        assertEquals(LocalDateTime.of(2026, 12, 23, 21, 0), ThoiGianRangBuocUtil.gioNhanSomNhat(phieu));
        assertEquals(LocalDateTime.of(2026, 12, 24, 1, 0), ThoiGianRangBuocUtil.gioNhanMuonNhat(phieu));

        PhienPhong phien = new PhienPhong();
        phien.setPhieuDatPhong(phieu);
        phien.setNgayVao(LocalDate.of(2026, 12, 23));
        phien.setGioVao(LocalTime.of(22, 0));
        phien.setGioRaDuKien(LocalTime.of(1, 0));
        assertEquals(LocalDateTime.of(2026, 12, 24, 2, 0), ThoiGianRangBuocUtil.gioRaToiDa(phien));
    }

    @Test
    void phienVangLaiQuaDemGioRaToiDaCongMotGio() {
        PhienPhong phien = new PhienPhong();
        phien.setNgayVao(LocalDate.of(2026, 12, 23));
        phien.setGioVao(LocalTime.of(23, 0));
        phien.setGioRaDuKien(LocalTime.of(1, 0));
        assertEquals(LocalDateTime.of(2026, 12, 24, 2, 0), ThoiGianRangBuocUtil.gioRaToiDa(phien));
    }

    @Test
    void phanGiaiGioQuaNuaDemTrongKhoangChoPhep() {
        LocalDateTime tu = LocalDateTime.of(2026, 12, 23, 21, 0);
        LocalDateTime den = LocalDateTime.of(2026, 12, 24, 1, 0);
        assertEquals(LocalDateTime.of(2026, 12, 24, 0, 30),
                ThoiGianRangBuocUtil.phanGiaiGioTrongKhoang(LocalTime.of(0, 30), tu, den));
        assertNull(ThoiGianRangBuocUtil.phanGiaiGioTrongKhoang(LocalTime.of(20, 0), tu, den));
        assertNotNull(ThoiGianRangBuocUtil.mocGanNhat(LocalTime.of(20, 0), tu, den));
    }
}
