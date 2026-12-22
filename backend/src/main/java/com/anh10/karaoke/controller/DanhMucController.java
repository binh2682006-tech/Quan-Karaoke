package com.anh10.karaoke.controller;

import com.anh10.karaoke.entity.HangThanhVien;
import com.anh10.karaoke.entity.KhungGio;
import com.anh10.karaoke.entity.LoaiPhong;
import com.anh10.karaoke.entity.NhaCungCap;
import com.anh10.karaoke.entity.NhomDichVu;
import com.anh10.karaoke.entity.UuDai;
import com.anh10.karaoke.repository.MasterRepositories.HangThanhVienRepository;
import com.anh10.karaoke.repository.MasterRepositories.KhungGioRepository;
import com.anh10.karaoke.repository.MasterRepositories.LoaiPhongRepository;
import com.anh10.karaoke.repository.MasterRepositories.NhaCungCapRepository;
import com.anh10.karaoke.repository.MasterRepositories.NhomDichVuRepository;
import com.anh10.karaoke.repository.MasterRepositories.UuDaiRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * API danh mục công khai (không cần đăng nhập) phục vụ dropdown và tra cứu.
 */
@RestController
@RequestMapping("/api/danh-muc")
public class DanhMucController {

    private final LoaiPhongRepository loaiPhongRepository;
    private final KhungGioRepository khungGioRepository;
    private final NhomDichVuRepository nhomDichVuRepository;
    private final HangThanhVienRepository hangThanhVienRepository;
    private final UuDaiRepository uuDaiRepository;
    private final NhaCungCapRepository nhaCungCapRepository;

    public DanhMucController(LoaiPhongRepository loaiPhongRepository,
                             KhungGioRepository khungGioRepository,
                             NhomDichVuRepository nhomDichVuRepository,
                             HangThanhVienRepository hangThanhVienRepository,
                             UuDaiRepository uuDaiRepository,
                             NhaCungCapRepository nhaCungCapRepository) {
        this.loaiPhongRepository = loaiPhongRepository;
        this.khungGioRepository = khungGioRepository;
        this.nhomDichVuRepository = nhomDichVuRepository;
        this.hangThanhVienRepository = hangThanhVienRepository;
        this.uuDaiRepository = uuDaiRepository;
        this.nhaCungCapRepository = nhaCungCapRepository;
    }

    @GetMapping("/loai-phong")
    public List<LoaiPhong> layLoaiPhong() {
        return loaiPhongRepository.findAll();
    }

    @GetMapping("/khung-gio")
    public List<KhungGio> layKhungGio() {
        return khungGioRepository.findAll();
    }

    @GetMapping("/nhom-dich-vu")
    public List<NhomDichVu> layNhomDichVu() {
        return nhomDichVuRepository.findAll();
    }

    @GetMapping("/hang-thanh-vien")
    public List<HangThanhVien> layHangThanhVien() {
        return hangThanhVienRepository.findAll();
    }

    @GetMapping("/uu-dai")
    public List<UuDai> layUuDai() {
        return uuDaiRepository.findAll();
    }

    @GetMapping("/nha-cung-cap")
    public List<NhaCungCap> layNhaCungCap() {
        return nhaCungCapRepository.findAll();
    }
}
