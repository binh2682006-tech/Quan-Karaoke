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
@Table(name = "THONGBAO")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ThongBao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaTB")
    private Integer maTB;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "MaTaiKhoan", nullable = false)
    private TaiKhoan taiKhoanNhan;

    /** DAT_PHONG_MOI | GOI_MON_MOI | KHIEU_NAI_MOI | KQ_KHIEU_NAI | YC_NHAP_KHO | KQ_NHAP_KHO */
    @Column(name = "LoaiSuKien", nullable = false, length = 30)
    private String loaiSuKien;

    @Column(name = "NoiDung", nullable = false, length = 500)
    private String noiDung;

    @Column(name = "MaThamChieu", length = 30)
    private String maThamChieu;

    @Column(name = "DaDoc", nullable = false)
    private Boolean daDoc = false;

    @Column(name = "ThoiGian", nullable = false)
    private LocalDateTime thoiGian;
}
