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
@Table(name = "CHITIETPHIEUNHAP")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ChiTietPhieuNhap {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaChiTietNhap")
    private Integer maChiTietNhap;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "MaPhieuNhap", nullable = false)
    private PhieuNhapHang phieuNhapHang;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "MaDichVu", nullable = false)
    private DichVu dichVu;

    /** RB16: SoLuong > 0 */
    @Column(name = "SoLuong", nullable = false)
    private Integer soLuong;

    /** RB17: DonGiaNhap > 0 */
    @Column(name = "DonGiaNhap", nullable = false, precision = 12, scale = 2)
    private BigDecimal donGiaNhap;

    @Column(name = "ChenhLech", length = 150)
    private String chenhLech;

    @Column(name = "ThanhTien", nullable = false, precision = 14, scale = 2)
    private BigDecimal thanhTien;
}
