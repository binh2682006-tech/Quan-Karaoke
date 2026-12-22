package com.anh10.karaoke.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "UUDAI")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UuDai {

    @Id
    @Column(name = "MaUuDai", length = 20)
    private String maUuDai;

    @Column(name = "TenUuDai", nullable = false, length = 100)
    private String tenUuDai;

    /** NONE | PERCENT | AMOUNT */
    @Column(name = "LoaiUuDai", nullable = false, length = 10)
    private String loaiUuDai;

    @Column(name = "GiaTri", nullable = false, precision = 12, scale = 2)
    private BigDecimal giaTri;

    /** RB15: NgayKetThuc >= NgayBatDau */
    @Column(name = "NgayBatDau", nullable = false)
    private LocalDate ngayBatDau;

    @Column(name = "NgayKetThuc", nullable = false)
    private LocalDate ngayKetThuc;

    /** Hoạt động | Ngừng */
    @Column(name = "TrangThai", nullable = false, length = 20)
    private String trangThai;
}
