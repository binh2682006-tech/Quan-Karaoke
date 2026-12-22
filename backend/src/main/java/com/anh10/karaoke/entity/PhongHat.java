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
@Table(name = "PHONGHAT")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PhongHat {

    @Id
    @Column(name = "MaPhong", length = 10)
    private String maPhong;

    @Column(name = "TenPhong", nullable = false, length = 50)
    private String tenPhong;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "MaLoaiPhong", nullable = false)
    private LoaiPhong loaiPhong;

    /** RB03: SucChua > 0 */
    @Column(name = "SucChua", nullable = false)
    private Integer sucChua;

    /** RB04: GiaTheoGio > 0 */
    @Column(name = "GiaTheoGio", nullable = false, precision = 12, scale = 2)
    private BigDecimal giaTheoGio;

    /** Trống | Đang hát | Đang dọn | Bảo trì */
    @Column(name = "TrangThai", nullable = false, length = 20)
    private String trangThai;

    @Column(name = "CapNhatLuc")
    private LocalDateTime capNhatLuc;
}
