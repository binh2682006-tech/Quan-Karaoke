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
@Table(name = "NHOMDICHVU")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class NhomDichVu {

    @Id
    @Column(name = "MaNhomDV", length = 20)
    private String maNhomDV;

    @Column(name = "TenNhomDV", nullable = false, unique = true, length = 50)
    private String tenNhomDV;

    @Column(name = "ThuTu", nullable = false)
    private Integer thuTu;
}
