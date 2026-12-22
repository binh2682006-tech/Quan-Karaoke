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
@Table(name = "HANGTHANHVIEN")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class HangThanhVien {

    /** THUONG | BAC | VANG */
    @Id
    @Column(name = "MaHang", length = 20)
    private String maHang;

    @Column(name = "TenHang", nullable = false, length = 50)
    private String tenHang;

    /** Phần trăm giảm giá: 0 | 5 | 10 */
    @Column(name = "PhanTramGiam", nullable = false)
    private Integer phanTramGiam;

    @Column(name = "DiemToiThieu", nullable = false)
    private Integer diemToiThieu;
}
