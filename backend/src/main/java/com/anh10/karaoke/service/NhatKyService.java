package com.anh10.karaoke.service;

import com.anh10.karaoke.dto.AuthResponse;
import com.anh10.karaoke.entity.NhatKy;
import com.anh10.karaoke.entity.TaiKhoan;
import com.anh10.karaoke.repository.NhatKyRepository;
import com.anh10.karaoke.repository.TaiKhoanRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Dịch vụ ghi nhật ký kiểm toán (NHATKY) dùng chung cho mọi thao tác phê duyệt / quản trị.
 */
@Service
public class NhatKyService {

    private final NhatKyRepository nhatKyRepository;
    private final TaiKhoanRepository taiKhoanRepository;

    public NhatKyService(NhatKyRepository nhatKyRepository, TaiKhoanRepository taiKhoanRepository) {
        this.nhatKyRepository = nhatKyRepository;
        this.taiKhoanRepository = taiKhoanRepository;
    }

    @Transactional
    public NhatKy ghi(AuthResponse nguoiThucHien, String hanhDong, String doiTuong,
                      String maDoiTuong, String chiTiet) {
        String maTK = nguoiThucHien != null ? nguoiThucHien.getMaTaiKhoan() : null;
        return ghiTheoMaTaiKhoan(maTK, hanhDong, doiTuong, maDoiTuong, chiTiet);
    }

    @Transactional
    public NhatKy ghiTheoMaTaiKhoan(String maTaiKhoan, String hanhDong, String doiTuong,
                                    String maDoiTuong, String chiTiet) {
        TaiKhoan tk = null;
        if (maTaiKhoan != null && !maTaiKhoan.isBlank()) {
            tk = taiKhoanRepository.findById(maTaiKhoan).orElse(null);
        }
        NhatKy nk = new NhatKy();
        nk.setTaiKhoan(tk);
        nk.setHanhDong(hanhDong);
        nk.setDoiTuong(doiTuong);
        nk.setMaDoiTuong(maDoiTuong);
        nk.setChiTiet(chiTiet);
        nk.setThoiGian(LocalDateTime.now());
        return nhatKyRepository.save(nk);
    }

    public List<NhatKy> traCuu(String maTaiKhoan, String hanhDong,
                               LocalDateTime tuThoiGian, LocalDateTime denThoiGian) {
        String maTK = (maTaiKhoan == null || maTaiKhoan.isBlank()) ? null : maTaiKhoan.trim();
        String hanhDongLoc = (hanhDong == null || hanhDong.isBlank()) ? null : hanhDong.trim();
        return nhatKyRepository.timKiem(maTK, hanhDongLoc, tuThoiGian, denThoiGian);
    }
}
