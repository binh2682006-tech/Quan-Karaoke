package com.anh10.karaoke.repository;

import com.anh10.karaoke.entity.KhachHang;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface KhachHangRepository extends JpaRepository<KhachHang, String> {

    Optional<KhachHang> findBySoDienThoai(String soDienThoai);

    boolean existsBySoDienThoai(String soDienThoai);

    Optional<KhachHang> findTopByMaKHStartingWithOrderByMaKHDesc(String prefix);
}
