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

@Entity
@Table(name = "CHUCNANG")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ChucNang {

    /** MH06..MH16 */
    @Id
    @Column(name = "MaCN", length = 10)
    private String maCN;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "MaNhomCN", nullable = false)
    private NhomChucNang nhomChucNang;

    @Column(name = "TenMenu", nullable = false, length = 100)
    private String tenMenu;

    @Column(name = "DuongDanURL", nullable = false, length = 100)
    private String duongDanUrl;

    @Column(name = "Icon", length = 50)
    private String icon;

    @Column(name = "BadgeKey", length = 50)
    private String badgeKey;

    @Column(name = "ThuTu", nullable = false)
    private Integer thuTu;
}
