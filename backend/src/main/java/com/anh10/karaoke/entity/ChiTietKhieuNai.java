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

@Entity
@Table(name = "CHITIETKHIEUNAI")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ChiTietKhieuNai {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MaCTKN")
    private Integer maCTKN;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "MaKN", nullable = false)
    private KhieuNai khieuNai;

    /** Có thể null nếu dòng phiếu gọi đã bị xóa khi Quản lý duyệt số lượng 0. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaChiTietGoi", nullable = true)
    private ChiTietGoiDichVu chiTietGoiDichVu;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaDichVu", nullable = true)
    private DichVu dichVu;

    /** Số lượng gốc trên phiếu gọi món. */
    @Column(name = "SL_Cu", nullable = false)
    private Integer slCu;

    /** Số lượng Nhân viên đề xuất điều chỉnh. */
    @Column(name = "SL_DeXuat", nullable = false)
    private Integer slDeXuat;

    /** Số lượng Quản lý chốt sau thẩm định. */
    @Column(name = "SL_Duyet")
    private Integer slDuyet;
}
