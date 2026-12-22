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
import java.time.LocalDateTime;

@Entity
@Table(name = "PHIEUNHAPHANG")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PhieuNhapHang {

    @Id
    @Column(name = "MaPhieuNhap", length = 20)
    private String maPhieuNhap;

    @Column(name = "NgayLap", nullable = false)
    private LocalDateTime ngayLap;

    @Column(name = "NhaCungCapTen", nullable = false, length = 150)
    private String nhaCungCapTen;

    @Column(name = "MaDonGiaoHang", nullable = false, length = 50)
    private String maDonGiaoHang;

    @Column(name = "NguoiGiao", length = 100)
    private String nguoiGiao;

    /** Khớp | Chênh lệch */
    @Column(name = "DoiChieu", nullable = false, length = 30)
    private String doiChieu;

    /** Chờ duyệt | Đã nhập kho | Từ chối duyệt | Từ chối nhận */
    @Column(name = "TrangThai", nullable = false, length = 30)
    private String trangThai;

    @Column(name = "GhiChu", columnDefinition = "TEXT")
    private String ghiChu;

    @Column(name = "TongTienNhap", nullable = false, precision = 14, scale = 2)
    private BigDecimal tongTienNhap;

    @Column(name = "ThoiGianDuyet")
    private LocalDateTime thoiGianDuyet;

    @Column(name = "LyDoPhanHoi", columnDefinition = "TEXT")
    private String lyDoPhanHoi;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "MaNVLap", nullable = false)
    private NhanVien nhanVienLap;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "MaQLDuyet")
    private NhanVien quanLyDuyet;
}
