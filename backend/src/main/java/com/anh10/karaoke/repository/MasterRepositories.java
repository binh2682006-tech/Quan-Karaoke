package com.anh10.karaoke.repository;

import com.anh10.karaoke.entity.ChucNang;
import com.anh10.karaoke.entity.DichVu;
import com.anh10.karaoke.entity.HangThanhVien;
import com.anh10.karaoke.entity.KhungGio;
import com.anh10.karaoke.entity.LoaiPhong;
import com.anh10.karaoke.entity.NhaCungCap;
import com.anh10.karaoke.entity.NhomChucNang;
import com.anh10.karaoke.entity.NhomDichVu;
import com.anh10.karaoke.entity.NhomNguoiDung;
import com.anh10.karaoke.entity.PhongHat;
import com.anh10.karaoke.entity.ThamSo;
import com.anh10.karaoke.entity.UuDai;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

/**
 * Bộ JPA Repository cho các bảng danh mục & tham số nền (Phần 1).
 */
public final class MasterRepositories {

    private MasterRepositories() {
    }

    public interface LoaiPhongRepository extends JpaRepository<LoaiPhong, String> {
    }

    public interface KhungGioRepository extends JpaRepository<KhungGio, String> {
    }

    public interface PhongHatRepository extends JpaRepository<PhongHat, String> {

        /** Khóa dòng phòng để kiểm tra trùng lịch tuần tự khi 2 khách đặt cùng lúc (RB07). */
        @Lock(LockModeType.PESSIMISTIC_WRITE)
        @Query("select p from PhongHat p where p.maPhong = :maPhong")
        Optional<PhongHat> khoaTheoMaPhong(@Param("maPhong") String maPhong);
    }

    public interface NhomDichVuRepository extends JpaRepository<NhomDichVu, String> {
    }

    public interface DichVuRepository extends JpaRepository<DichVu, String> {

        /** Khóa dòng dịch vụ khi trừ tồn kho (RB09, RB11). */
        @Lock(LockModeType.PESSIMISTIC_WRITE)
        @Query("select d from DichVu d where d.maDichVu = :maDichVu")
        Optional<DichVu> khoaTheoMaDichVu(@Param("maDichVu") String maDichVu);
    }

    public interface HangThanhVienRepository extends JpaRepository<HangThanhVien, String> {
    }

    public interface UuDaiRepository extends JpaRepository<UuDai, String> {
    }

    public interface NhaCungCapRepository extends JpaRepository<NhaCungCap, String> {
    }

    public interface ThamSoRepository extends JpaRepository<ThamSo, String> {
    }

    public interface NhomNguoiDungRepository extends JpaRepository<NhomNguoiDung, Integer> {
    }

    public interface NhomChucNangRepository extends JpaRepository<NhomChucNang, Integer> {
    }

    public interface ChucNangRepository extends JpaRepository<ChucNang, String> {
    }
}
