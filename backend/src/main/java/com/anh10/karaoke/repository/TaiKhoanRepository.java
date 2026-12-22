package com.anh10.karaoke.repository;

import com.anh10.karaoke.entity.TaiKhoan;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TaiKhoanRepository extends JpaRepository<TaiKhoan, String> {

    Optional<TaiKhoan> findByTenDangNhap(String tenDangNhap);

    boolean existsByTenDangNhap(String tenDangNhap);

    boolean existsByNhanVien_MaNV(String maNV);

    boolean existsByKhachHang_MaKH(String maKH);

    Optional<TaiKhoan> findByKhachHang_MaKH(String maKH);

    Optional<TaiKhoan> findByNhanVien_MaNV(String maNV);

    List<TaiKhoan> findByNhomNguoiDung_MaVaiTroAndTrangThai(String maVaiTro, String trangThai);

    Optional<TaiKhoan> findTopByMaTaiKhoanStartingWithOrderByMaTaiKhoanDesc(String prefix);
}
