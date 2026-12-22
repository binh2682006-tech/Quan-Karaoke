package com.anh10.karaoke.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "CHITIETHOADON")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ChiTietHoaDon {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaChiTietHD")
    private Integer maChiTietHD;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "MaHoaDon", nullable = false)
    private HoaDon hoaDon;

    /** GIO_HAT | DICH_VU */
    @Column(name = "LoaiChiTiet", nullable = false, length = 20)
    private String loaiChiTiet;

    @Column(name = "NoiDung", nullable = false, length = 255)
    private String noiDung;

    @Column(name = "SoLuong", nullable = false, precision = 10, scale = 2)
    private BigDecimal soLuong;

    @Column(name = "DonGia", nullable = false, precision = 12, scale = 2)
    private BigDecimal donGia;

    @Column(name = "ThanhTien", nullable = false, precision = 12, scale = 2)
    private BigDecimal thanhTien;
}
