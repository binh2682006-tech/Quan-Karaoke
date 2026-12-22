package com.anh10.karaoke.repository;

import com.anh10.karaoke.entity.ChiTietHoaDon;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ChiTietHoaDonRepository extends JpaRepository<ChiTietHoaDon, Integer> {

    List<ChiTietHoaDon> findByHoaDon_MaHoaDon(String maHoaDon);

    void deleteByHoaDon_MaHoaDon(String maHoaDon);
}
