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

@Entity
@Table(name = "DICHVU")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DichVu {

    @Id
    @Column(name = "MaDichVu", length = 10)
    private String maDichVu;

    @Column(name = "TenDichVu", nullable = false, unique = true, length = 100)
    private String tenDichVu;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "MaNhomDV", nullable = false)
    private NhomDichVu nhomDichVu;

    /** RB08: DonGiaBan > 0 */
    @Column(name = "DonGiaBan", nullable = false, precision = 12, scale = 2)
    private BigDecimal donGiaBan;

    /** RB09: SoLuongTon >= 0 */
    @Column(name = "SoLuongTon", nullable = false)
    private Integer soLuongTon;

    /** Đang bán | Ngừng bán */
    @Column(name = "TrangThai", nullable = false, length = 20)
    private String trangThai;
}
