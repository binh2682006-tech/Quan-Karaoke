package com.anh10.karaoke.repository;

import com.anh10.karaoke.entity.KhieuNai;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface KhieuNaiRepository extends JpaRepository<KhieuNai, String> {

    boolean existsByPhienPhong_MaPhienPhongAndTrangThai(Integer maPhienPhong, String trangThai);

    boolean existsByPhongHat_MaPhongAndTrangThai(String maPhong, String trangThai);

    List<KhieuNai> findByTrangThaiOrderByThoiGianGuiDesc(String trangThai);

    long countByTrangThai(String trangThai);

    List<KhieuNai> findAllByOrderByThoiGianGuiDesc();

    List<KhieuNai> findByPhienPhong_MaPhienPhongOrderByThoiGianGuiDesc(Integer maPhienPhong);

    @Query("select k from KhieuNai k where k.maKN like concat(:prefix, '%') order by k.maKN desc")
    List<KhieuNai> timTheoPrefixMoiNhat(@Param("prefix") String prefix);
}
