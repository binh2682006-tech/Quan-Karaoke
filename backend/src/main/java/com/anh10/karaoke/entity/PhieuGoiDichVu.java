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

@Entity
@Table(name = "PHIEUGOIDICHVU")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PhieuGoiDichVu {

    /** DV-0001.. */
    @Id
    @Column(name = "MaPhieuGoi", length = 10)
    private String maPhieuGoi;

    /** Online | Tại phòng */
    @Column(name = "KenhGoi", nullable = false, length = 20)
    private String kenhGoi;

    @Column(name = "ThoiGianGoi", nullable = false)
    private LocalDateTime thoiGianGoi;

    /** Chờ xác nhận | Đã giao | Đã thanh toán | Đã hủy */
    @Column(name = "TrangThai", nullable = false, length = 20)
    private String trangThai;

    @Column(name = "NguoiGhi", length = 100)
    private String nguoiGhi;

    @Column(name = "GhiChu", length = 255)
    private String ghiChu;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "MaPhong", nullable = false)
    private PhongHat phongHat;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaPhienPhong", nullable = true)
    private PhienPhong phienPhong;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaKH", nullable = true)
    private KhachHang khachHang;

    /** Nullable: chờ Nhân viên xác nhận giao. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaNV", nullable = true)
    private NhanVien nhanVienXacNhan;
}
