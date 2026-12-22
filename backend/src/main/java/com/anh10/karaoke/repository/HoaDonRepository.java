package com.anh10.karaoke.repository;

import com.anh10.karaoke.entity.HoaDon;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface HoaDonRepository extends JpaRepository<HoaDon, String> {

    List<HoaDon> findAllByOrderByNgayLapDescMaHoaDonDesc();

    @Query("select h from HoaDon h where h.maHoaDon like concat(:prefix, '%') order by h.maHoaDon desc")
    List<HoaDon> timTheoPrefixMoiNhat(@Param("prefix") String prefix);

    /** Tổng doanh thu theo khoảng ngày (dùng cho Báo cáo thống kê MH16). */
    @Query("select coalesce(sum(h.tongTien), 0) from HoaDon h where h.ngayLap between :tuNgay and :denNgay")
    BigDecimal tongDoanhThu(@Param("tuNgay") LocalDate tuNgay, @Param("denNgay") LocalDate denNgay);

    /** Tổng số giờ hát theo khoảng ngày (dùng cho Báo cáo thống kê MH16). */
    @Query("select coalesce(sum(h.soGioLamTron), 0) from HoaDon h where h.ngayLap between :tuNgay and :denNgay")
    BigDecimal tongSoGioHat(@Param("tuNgay") LocalDate tuNgay, @Param("denNgay") LocalDate denNgay);
}
