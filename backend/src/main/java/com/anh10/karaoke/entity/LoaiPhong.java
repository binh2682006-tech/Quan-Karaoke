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
@Table(name = "LOAIPHONG")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LoaiPhong {

    @Id
    @Column(name = "MaLoaiPhong", length = 20)
    private String maLoaiPhong;

    @Column(name = "TenLoaiPhong", nullable = false, unique = true, length = 50)
    private String tenLoaiPhong;

    @Column(name = "MoTaSucChua", length = 100)
    private String moTaSucChua;

    @Column(name = "GiaGioChuan", nullable = false, precision = 12, scale = 2)
    private BigDecimal giaGioChuan;
}
