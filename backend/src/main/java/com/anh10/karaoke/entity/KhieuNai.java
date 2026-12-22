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

import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "KHIEUNAI")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class KhieuNai {

    /** KN-0001.. */
    @Id
    @Column(name = "MaKN", length = 10)
    private String maKN;

    @Column(name = "ThoiGianGui", nullable = false)
    private LocalDateTime thoiGianGui;

    @Column(name = "NoiDung", nullable = false, length = 500)
    private String noiDung;

    @Column(name = "DeXuatGioRa")
    private LocalTime deXuatGioRa;

    @Column(name = "GioRaDuyet")
    private LocalTime gioRaDuyet;

    /** Chờ xử lý | Đã chấp nhận | Đã từ chối */
    @Column(name = "TrangThai", nullable = false, length = 20)
    private String trangThai;

    @Column(name = "PhanHoiQuanLy", length = 500)
    private String phanHoiQuanLy;

    @Column(name = "ThoiGianXuLy")
    private LocalDateTime thoiGianXuLy;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "MaPhong", nullable = false)
    private PhongHat phongHat;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaPhienPhong", nullable = true)
    private PhienPhong phienPhong;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaNVGui", nullable = true)
    private NhanVien nhanVienGui;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaNVXuLy", nullable = true)
    private NhanVien quanLyXuLy;
}
