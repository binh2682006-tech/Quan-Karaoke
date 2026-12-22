package com.anh10.karaoke.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "NHOMNGUOIDUNG")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class NhomNguoiDung {

    /** 1 = KHACH_HANG, 2 = NHAN_VIEN, 3 = QUAN_LY */
    @Id
    @Column(name = "MaNhom")
    private Integer maNhom;

    @Column(name = "MaVaiTro", nullable = false, unique = true, length = 20)
    private String maVaiTro;

    @Column(name = "TenNhom", nullable = false, length = 50)
    private String tenNhom;
}
