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
@Table(name = "THAMSO")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ThamSo {

    /** TS01 .. TS10 */
    @Id
    @Column(name = "MaTS", length = 10)
    private String maTS;

    @Column(name = "TenTS", nullable = false, length = 150)
    private String tenTS;

    @Column(name = "GiaTri", nullable = false, precision = 18, scale = 2)
    private BigDecimal giaTri;

    @Column(name = "GhiChu", length = 255)
    private String ghiChu;
}
