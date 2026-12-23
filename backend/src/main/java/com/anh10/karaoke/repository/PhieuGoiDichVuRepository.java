package com.anh10.karaoke.repository;

import com.anh10.karaoke.entity.PhieuGoiDichVu;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PhieuGoiDichVuRepository extends JpaRepository<PhieuGoiDichVu, String> {

    List<PhieuGoiDichVu> findByPhongHat_MaPhongOrderByThoiGianGoiDesc(String maPhong);

    List<PhieuGoiDichVu> findByPhienPhong_MaPhienPhongOrderByThoiGianGoiDesc(Integer maPhienPhong);

    List<PhieuGoiDichVu> findByKhachHang_MaKHOrderByThoiGianGoiDesc(String maKH);

    List<PhieuGoiDichVu> findByTrangThaiOrderByThoiGianGoiDesc(String trangThai);

    long countByTrangThai(String trangThai);

    Optional<PhieuGoiDichVu> findTopByMaPhieuGoiStartingWithOrderByMaPhieuGoiDesc(String prefix);
}
