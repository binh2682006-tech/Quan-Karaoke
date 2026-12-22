package com.anh10.karaoke.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "TAIKHOAN")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TaiKhoan {

    @Id
    @Column(name = "MaTaiKhoan", length = 10)
    private String maTaiKhoan;

    /** RB01: TenDangNhap duy nhất */
    @Column(name = "TenDangNhap", nullable = false, unique = true, length = 50)
    private String tenDangNhap;

    @JsonIgnore
    @Column(name = "MatKhauHash", nullable = false, length = 100)
    private String matKhauHash;

    /** Hoạt động | Đã khóa */
    @Column(name = "TrangThai", nullable = false, length = 20)
    private String trangThai;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "MaNhom", nullable = false)
    private NhomNguoiDung nhomNguoiDung;

    /** RB02: mỗi nhân viên 1 tài khoản */
    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "MaNV", unique = true)
    private NhanVien nhanVien;

    /** RB19: mỗi khách hàng tối đa 1 tài khoản */
    @OneToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "MaKH", unique = true)
    private KhachHang khachHang;
}
