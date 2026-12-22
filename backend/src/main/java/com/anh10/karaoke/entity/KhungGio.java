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

@Entity
@Table(name = "KHUNGGIO")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class KhungGio {

    @Id
    @Column(name = "MaKhungGio", length = 20)
    private String maKhungGio;

    @Column(name = "TenKhungGio", nullable = false, length = 100)
    private String tenKhungGio;

    @Column(name = "GioBatDau", nullable = false, length = 5)
    private String gioBatDau;

    @Column(name = "GioKetThuc", nullable = false, length = 5)
    private String gioKetThuc;

    @Column(name = "HeSoNhan", nullable = false, precision = 4, scale = 2)
    private BigDecimal heSoNhan;
}
