package com.anh10.karaoke.repository;

import com.anh10.karaoke.entity.PhieuDatPhong;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

public interface PhieuDatPhongRepository extends JpaRepository<PhieuDatPhong, String> {

    /**
     * RB07: đếm số phiếu đặt của phòng trong ngày có khung giờ giao cắt [gioBatDau, gioKetThuc).
     * Phiếu Đã hủy / Đã trả phòng không tính.
     */
    @Query("""
            select count(b) from PhieuDatPhong b
            where b.phongHat.maPhong = :maPhong
              and b.ngayHat = :ngayHat
              and b.trangThai not in ('Đã hủy', 'Đã trả phòng')
              and not (b.gioKetThuc <= :gioBatDau or :gioKetThuc <= b.gioBatDau)
            """)
    long demXungDot(@Param("maPhong") String maPhong,
                    @Param("ngayHat") LocalDate ngayHat,
                    @Param("gioBatDau") LocalTime gioBatDau,
                    @Param("gioKetThuc") LocalTime gioKetThuc);

    /** Danh sách phiếu trùng giờ của phòng trong ngày (RB07), sắp theo giờ bắt đầu. */
    @Query("""
            select b from PhieuDatPhong b
            where b.phongHat.maPhong = :maPhong
              and b.ngayHat = :ngayHat
              and b.trangThai not in ('Đã hủy', 'Đã trả phòng')
              and not (b.gioKetThuc <= :gioBatDau or :gioKetThuc <= b.gioBatDau)
            order by b.gioBatDau asc
            """)
    List<PhieuDatPhong> timXungDot(@Param("maPhong") String maPhong,
                                   @Param("ngayHat") LocalDate ngayHat,
                                   @Param("gioBatDau") LocalTime gioBatDau,
                                   @Param("gioKetThuc") LocalTime gioKetThuc);

    List<PhieuDatPhong> findByKhachHang_MaKHOrderByNgayHatDescGioBatDauDesc(String maKH);

    List<PhieuDatPhong> findByNgayHatOrderByGioBatDauAsc(LocalDate ngayHat);

    List<PhieuDatPhong> findByNgayHatAndTrangThaiOrderByGioBatDauAsc(LocalDate ngayHat, String trangThai);

    List<PhieuDatPhong> findByTrangThaiOrderByNgayHatAscGioBatDauAsc(String trangThai);

    List<PhieuDatPhong> findByPhongHat_MaPhongAndTrangThaiInOrderByNgayHatAscGioBatDauAsc(
            String maPhong, List<String> trangThais);

    long countByTrangThai(String trangThai);

    Optional<PhieuDatPhong> findTopByMaPhieuDatStartingWithOrderByMaPhieuDatDesc(String prefix);
}
