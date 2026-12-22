package com.anh10.karaoke.repository;

import com.anh10.karaoke.entity.PhieuNhapHang;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface PhieuNhapHangRepository extends JpaRepository<PhieuNhapHang, String> {

    List<PhieuNhapHang> findAllByOrderByNgayLapDescMaPhieuNhapDesc();

    List<PhieuNhapHang> findByTrangThaiOrderByNgayLapDescMaPhieuNhapDesc(String trangThai);

    long countByTrangThai(String trangThai);

    @Query("select p from PhieuNhapHang p where p.maPhieuNhap like concat(:prefix, '%') order by p.maPhieuNhap desc")
    List<PhieuNhapHang> timTheoPrefixMoiNhat(@Param("prefix") String prefix);

    @Query("select p from PhieuNhapHang p where p.trangThai = :trangThai and p.ngayLap between :tu and :den order by p.ngayLap desc")
    List<PhieuNhapHang> timDaDuyetTrongKhoang(@Param("trangThai") String trangThai,
                                              @Param("tu") LocalDateTime tu,
                                              @Param("den") LocalDateTime den);
}
