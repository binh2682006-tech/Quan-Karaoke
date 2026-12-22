package com.anh10.karaoke.repository;

import com.anh10.karaoke.entity.ChiTietKhieuNai;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ChiTietKhieuNaiRepository extends JpaRepository<ChiTietKhieuNai, Integer> {

    List<ChiTietKhieuNai> findByKhieuNai_MaKN(String maKN);

    void deleteByKhieuNai_MaKN(String maKN);
}
