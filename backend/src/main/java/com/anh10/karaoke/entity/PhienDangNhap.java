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
@Table(name = "PHIENDANGNHAP")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PhienDangNhap {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaPhien")
    private Long maPhien;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "MaTaiKhoan", nullable = false)
    private TaiKhoan taiKhoan;

    @Column(name = "Token", nullable = false, unique = true, length = 64)
    private String token;

    @Column(name = "TaoLuc", nullable = false)
    private LocalDateTime taoLuc;

    @Column(name = "HetHanLuc", nullable = false)
    private LocalDateTime hetHanLuc;
}
