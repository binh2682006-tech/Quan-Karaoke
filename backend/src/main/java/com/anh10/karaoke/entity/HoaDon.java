package com.anh10.karaoke.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "HOADON")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class HoaDon {

    /** HD-0001.. */
    @Id
    @Column(name = "MaHoaDon", length = 10)
    private String maHoaDon;

    @Column(name = "NgayLap", nullable = false)
    private LocalDate ngayLap;

    @Column(name = "GioVao", nullable = false)
    private LocalTime gioVao;

    @Column(name = "GioRa", nullable = false)
    private LocalTime gioRa;

    @Column(name = "SoGioLamTron", nullable = false, precision = 6, scale = 2)
    private BigDecimal soGioLamTron;

    @Column(name = "TienGioHat", nullable = false, precision = 12, scale = 2)
    private BigDecimal tienGioHat;

    @Column(name = "TienDichVu", nullable = false, precision = 12, scale = 2)
    private BigDecimal tienDichVu;

    @Column(name = "TienUuDai", nullable = false, precision = 12, scale = 2)
    private BigDecimal tienUuDai;

    @Column(name = "TienCoc", nullable = false, precision = 12, scale = 2)
    private BigDecimal tienCoc;

    /** RB14: TongTien = max(0, TienGioHat + TienDichVu - TienUuDai - TienCoc). */
    @Column(name = "TongTien", nullable = false, precision = 12, scale = 2)
    private BigDecimal tongTien;

    @Column(name = "DiemCong", nullable = false)
    private Integer diemCong;

    /** Đã thanh toán */
    @Column(name = "TrangThai", nullable = false, length = 20)
    private String trangThai;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "MaPhong", nullable = false)
    private PhongHat phongHat;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaPhienPhong", nullable = true)
    private PhienPhong phienPhong;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaPhieuDat", nullable = true)
    private PhieuDatPhong phieuDatPhong;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaKH", nullable = true)
    private KhachHang khachHang;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaUuDai", nullable = true)
    private UuDai uuDai;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaNV", nullable = true)
    private NhanVien nhanVienLap;
}
