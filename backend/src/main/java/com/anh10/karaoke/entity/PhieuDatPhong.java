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
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "PHIEUDATPHONG")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PhieuDatPhong {

    /** DP-0001.. */
    @Id
    @Column(name = "MaPhieuDat", length = 10)
    private String maPhieuDat;

    @Column(name = "NgayLap", nullable = false)
    private LocalDateTime ngayLap;

    /** Online | Tại quầy */
    @Column(name = "KenhDat", nullable = false, length = 20)
    private String kenhDat;

    /** Chờ xác nhận | Đã xác nhận | Đã nhận phòng | Đã hủy | Đã trả phòng */
    @Column(name = "TrangThai", nullable = false, length = 20)
    private String trangThai;

    @Column(name = "NgayHat", nullable = false)
    private LocalDate ngayHat;

    @Column(name = "GioBatDau", nullable = false)
    private LocalTime gioBatDau;

    @Column(name = "GioKetThuc", nullable = false)
    private LocalTime gioKetThuc;

    @Column(name = "SoNguoi", nullable = false)
    private Integer soNguoi;

    /** RB12: TienCoc >= 0 */
    @Column(name = "TienCoc", nullable = false, precision = 12, scale = 2)
    private BigDecimal tienCoc;

    /** SMS | Email */
    @Column(name = "XacNhanQua", length = 10)
    private String xacNhanQua;

    @Column(name = "GhiChu", length = 255)
    private String ghiChu;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "MaPhong", nullable = false)
    private PhongHat phongHat;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "MaKH", nullable = false)
    private KhachHang khachHang;

    /** RB21: nullable khi phiếu đang chờ duyệt */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaNV", nullable = true)
    private NhanVien nhanVienXacNhan;
}
