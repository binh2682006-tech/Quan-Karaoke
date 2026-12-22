package com.anh10.karaoke.repository;

import com.anh10.karaoke.entity.ThanhToan;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ThanhToanRepository extends JpaRepository<ThanhToan, Integer> {

    List<ThanhToan> findByHoaDon_MaHoaDon(String maHoaDon);

    void deleteByHoaDon_MaHoaDon(String maHoaDon);
}
