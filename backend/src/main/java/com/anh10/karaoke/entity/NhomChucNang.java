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
@Table(name = "NHOMCHUCNANG")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class NhomChucNang {

    /** 1 = Vận hành quán, 2 = Giám sát & Phê duyệt, 3 = Quản trị hệ thống */
    @Id
    @Column(name = "MaNhomCN")
    private Integer maNhomCN;

    @Column(name = "TenNhomCN", nullable = false, length = 100)
    private String tenNhomCN;

    @Column(name = "NhanVaiTro", nullable = false, length = 50)
    private String nhanVaiTro;

    @Column(name = "ThuTu", nullable = false)
    private Integer thuTu;
}
