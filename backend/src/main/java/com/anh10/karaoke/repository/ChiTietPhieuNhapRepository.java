package com.anh10.karaoke.repository;

import com.anh10.karaoke.entity.ChiTietPhieuNhap;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ChiTietPhieuNhapRepository extends JpaRepository<ChiTietPhieuNhap, Integer> {

    List<ChiTietPhieuNhap> findByPhieuNhapHang_MaPhieuNhapOrderByMaChiTietNhapAsc(String maPhieuNhap);
}
