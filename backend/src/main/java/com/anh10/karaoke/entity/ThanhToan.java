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
import java.time.LocalDateTime;

@Entity
@Table(name = "THANHTOAN")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ThanhToan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaThanhToan")
    private Integer maThanhToan;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "MaHoaDon", nullable = false)
    private HoaDon hoaDon;

    @Column(name = "ThoiGianTT", nullable = false)
    private LocalDateTime thoiGianTT;

    /** RB13: SoTien > 0 */
    @Column(name = "SoTien", nullable = false, precision = 12, scale = 2)
    private BigDecimal soTien;

    /** Tiền mặt | Chuyển khoản/QR */
    @Column(name = "PhuongThuc", nullable = false, length = 30)
    private String phuongThuc;

    @Column(name = "MaGiaoDich", length = 60)
    private String maGiaoDich;

    /** Thành công */
    @Column(name = "TrangThai", nullable = false, length = 20)
    private String trangThai;
}
