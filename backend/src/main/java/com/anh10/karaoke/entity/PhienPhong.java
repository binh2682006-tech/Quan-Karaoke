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
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "PHIENPHONG")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PhienPhong {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaPhienPhong")
    private Integer maPhienPhong;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "MaPhong", nullable = false)
    private PhongHat phongHat;

    /** Nullable: khách vãng lai không có phiếu đặt trước. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaPhieuDat", nullable = true)
    private PhieuDatPhong phieuDatPhong;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaKH", nullable = true)
    private KhachHang khachHang;

    @Column(name = "TenKhach", nullable = false, length = 100)
    private String tenKhach;

    @Column(name = "HangThanhVienSnapshot", length = 30)
    private String hangThanhVienSnapshot;

    /** Mã phiên bảo mật dạng <MAPHONG>-<4_SO>, VD P05-8421. */
    @Column(name = "MaPhienCode", nullable = false, unique = true, length = 20)
    private String maPhienCode;

    /** Ngày thực tế mở phiên (dùng so sánh thời điểm tuyệt đối, hỗ trợ qua nửa đêm). */
    @Column(name = "NgayVao")
    private LocalDate ngayVao;

    @Column(name = "GioVao", nullable = false)
    private LocalTime gioVao;

    @Column(name = "GioRaDuKien")
    private LocalTime gioRaDuKien;

    @Column(name = "TienCoc", nullable = false, precision = 12, scale = 2)
    private BigDecimal tienCoc;

    /** True khi phòng còn đang hát. */
    @Column(name = "DangMo", nullable = false)
    private Boolean dangMo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaNV", nullable = true)
    private NhanVien nhanVienMo;
}
