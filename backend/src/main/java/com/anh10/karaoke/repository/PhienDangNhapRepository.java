package com.anh10.karaoke.repository;

import com.anh10.karaoke.entity.PhienDangNhap;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PhienDangNhapRepository extends JpaRepository<PhienDangNhap, Long> {

    Optional<PhienDangNhap> findByToken(String token);

    void deleteByToken(String token);

    void deleteByTaiKhoan_MaTaiKhoan(String maTaiKhoan);
}
