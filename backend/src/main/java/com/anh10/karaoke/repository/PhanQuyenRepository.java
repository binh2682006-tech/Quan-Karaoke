package com.anh10.karaoke.repository;

import com.anh10.karaoke.entity.PhanQuyen;
import com.anh10.karaoke.entity.PhanQuyenId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PhanQuyenRepository extends JpaRepository<PhanQuyen, PhanQuyenId> {

    @Query("select pq from PhanQuyen pq "
            + "join fetch pq.chucNang cn "
            + "join fetch cn.nhomChucNang g "
            + "where pq.id.maNhom = :maNhom and pq.quyenXem = true "
            + "order by g.thuTu asc, cn.thuTu asc")
    List<PhanQuyen> findQuyenXemTheoNhom(@Param("maNhom") Integer maNhom);

    @Query("select pq from PhanQuyen pq join fetch pq.chucNang cn where pq.id.maNhom = :maNhom and cn.maCN = :maCN")
    List<PhanQuyen> timTheoNhomVaChucNang(@Param("maNhom") Integer maNhom, @Param("maCN") String maCN);
}
