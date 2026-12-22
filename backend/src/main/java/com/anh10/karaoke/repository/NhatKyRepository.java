package com.anh10.karaoke.repository;

import com.anh10.karaoke.entity.NhatKy;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface NhatKyRepository extends JpaRepository<NhatKy, Integer> {

    @Query("select nk from NhatKy nk "
            + "where (:maTaiKhoan is null or nk.taiKhoan.maTaiKhoan = :maTaiKhoan) "
            + "and (:hanhDong is null or lower(nk.hanhDong) like lower(concat('%', :hanhDong, '%'))) "
            + "and (:tuThoiGian is null or nk.thoiGian >= :tuThoiGian) "
            + "and (:denThoiGian is null or nk.thoiGian <= :denThoiGian) "
            + "order by nk.thoiGian desc, nk.maNK desc")
    List<NhatKy> timKiem(@Param("maTaiKhoan") String maTaiKhoan,
                         @Param("hanhDong") String hanhDong,
                         @Param("tuThoiGian") LocalDateTime tuThoiGian,
                         @Param("denThoiGian") LocalDateTime denThoiGian);
}
