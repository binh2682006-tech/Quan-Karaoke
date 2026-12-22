package com.anh10.karaoke.repository;

import com.anh10.karaoke.entity.ChiTietGoiDichVu;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ChiTietGoiDichVuRepository extends JpaRepository<ChiTietGoiDichVu, Integer> {

    List<ChiTietGoiDichVu> findByPhieuGoiDichVu_MaPhieuGoi(String maPhieuGoi);
}
