package com.anh10.karaoke.entity;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "PHANQUYEN")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PhanQuyen {

    @EmbeddedId
    private PhanQuyenId id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "MaNhom", insertable = false, updatable = false)
    private NhomNguoiDung nhomNguoiDung;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "MaCN", insertable = false, updatable = false)
    private ChucNang chucNang;

    @Column(name = "QuyenXem", nullable = false)
    private Boolean quyenXem;

    @Column(name = "QuyenThaoTac", nullable = false)
    private Boolean quyenThaoTac;
}
