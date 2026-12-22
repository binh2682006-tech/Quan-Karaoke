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

import java.time.LocalDateTime;

@Entity
@Table(name = "NHATKY")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class NhatKy {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaNK")
    private Integer maNK;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "MaTaiKhoan")
    private TaiKhoan taiKhoan;

    @Column(name = "HanhDong", nullable = false, length = 100)
    private String hanhDong;

    @Column(name = "DoiTuong", length = 50)
    private String doiTuong;

    @Column(name = "MaDoiTuong", length = 30)
    private String maDoiTuong;

    @Column(name = "ChiTiet", columnDefinition = "TEXT")
    private String chiTiet;

    @Column(name = "ThoiGian", nullable = false)
    private LocalDateTime thoiGian;
}
