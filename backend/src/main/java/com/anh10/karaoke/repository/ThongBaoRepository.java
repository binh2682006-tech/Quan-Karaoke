package com.anh10.karaoke.repository;

import com.anh10.karaoke.entity.ThongBao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ThongBaoRepository extends JpaRepository<ThongBao, Integer> {

    List<ThongBao> findTop25ByTaiKhoanNhan_MaTaiKhoanOrderByThoiGianDescMaTBDesc(String maTaiKhoan);

    long countByTaiKhoanNhan_MaTaiKhoanAndDaDocFalse(String maTaiKhoan);

    long countByTaiKhoanNhan_MaTaiKhoanAndDaDocFalseAndLoaiSuKien(String maTaiKhoan, String loaiSuKien);

    Optional<ThongBao> findTopByTaiKhoanNhan_MaTaiKhoanOrderByThoiGianDescMaTBDesc(String maTaiKhoan);

    @Query("select max(tb.thoiGian) from ThongBao tb where tb.taiKhoanNhan.maTaiKhoan = :maTaiKhoan")
    LocalDateTime timThoiGianMoiNhat(@Param("maTaiKhoan") String maTaiKhoan);

    boolean existsByLoaiSuKienAndMaThamChieu(String loaiSuKien, String maThamChieu);

    @Modifying
    @Query("update ThongBao tb set tb.daDoc = true "
            + "where tb.taiKhoanNhan.maTaiKhoan = :maTaiKhoan and tb.daDoc = false")
    int danhDauDaDocTatCa(@Param("maTaiKhoan") String maTaiKhoan);

    @Modifying
    @Query("update ThongBao tb set tb.daDoc = true "
            + "where tb.loaiSuKien = :loaiSuKien and tb.maThamChieu = :maThamChieu and tb.daDoc = false")
    int danhDauDaDocTheoThamChieu(@Param("loaiSuKien") String loaiSuKien,
                                  @Param("maThamChieu") String maThamChieu);
}
