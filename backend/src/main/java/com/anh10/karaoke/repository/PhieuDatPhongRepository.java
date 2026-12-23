package com.anh10.karaoke.repository;

import com.anh10.karaoke.entity.PhieuDatPhong;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface PhieuDatPhongRepository extends JpaRepository<PhieuDatPhong, String> {

    /**
     * RB07: lấy các phiếu chưa hủy của phòng trong khoảng ngày [tuNgay, denNgay]
     * để kiểm tra trùng lịch (gồm cả khung giờ qua nửa đêm nên lấy thêm ngày trước/sau).
     */
    @Query("""
            select b from PhieuDatPhong b
            where b.phongHat.maPhong = :maPhong
              and b.ngayHat between :tuNgay and :denNgay
              and b.trangThai not in ('Đã hủy', 'Đã trả phòng')
            order by b.ngayHat asc, b.gioBatDau asc
            """)
    List<PhieuDatPhong> timPhieuTrongKhoangNgay(@Param("maPhong") String maPhong,
                                                @Param("tuNgay") LocalDate tuNgay,
                                                @Param("denNgay") LocalDate denNgay);

    List<PhieuDatPhong> findByKhachHang_MaKHOrderByNgayHatDescGioBatDauDesc(String maKH);

    List<PhieuDatPhong> findByNgayHatOrderByGioBatDauAsc(LocalDate ngayHat);

    List<PhieuDatPhong> findByNgayHatAndTrangThaiOrderByGioBatDauAsc(LocalDate ngayHat, String trangThai);

    List<PhieuDatPhong> findByTrangThaiOrderByNgayHatAscGioBatDauAsc(String trangThai);

    List<PhieuDatPhong> findByPhongHat_MaPhongAndTrangThaiInOrderByNgayHatAscGioBatDauAsc(
            String maPhong, List<String> trangThais);

    long countByTrangThai(String trangThai);

    Optional<PhieuDatPhong> findTopByMaPhieuDatStartingWithOrderByMaPhieuDatDesc(String prefix);
}
