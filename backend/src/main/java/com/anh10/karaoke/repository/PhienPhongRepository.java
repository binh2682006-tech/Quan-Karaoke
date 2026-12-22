package com.anh10.karaoke.repository;

import com.anh10.karaoke.entity.PhienPhong;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PhienPhongRepository extends JpaRepository<PhienPhong, Integer> {

    Optional<PhienPhong> findByPhongHat_MaPhongAndDangMoTrue(String maPhong);

    Optional<PhienPhong> findByMaPhienCodeIgnoreCaseAndDangMoTrue(String maPhienCode);

    Optional<PhienPhong> findByMaPhienCodeIgnoreCase(String maPhienCode);

    List<PhienPhong> findByKhachHang_MaKHAndDangMoTrue(String maKH);

    List<PhienPhong> findByDangMoTrue();

    boolean existsByMaPhienCode(String maPhienCode);
}
