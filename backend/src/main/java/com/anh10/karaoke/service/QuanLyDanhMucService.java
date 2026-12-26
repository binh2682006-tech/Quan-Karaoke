package com.anh10.karaoke.service;

import com.anh10.karaoke.dto.AuthResponse;
import com.anh10.karaoke.dto.RoomUpsertRequest;
import com.anh10.karaoke.dto.ServiceUpsertRequest;
import com.anh10.karaoke.entity.DichVu;
import com.anh10.karaoke.entity.LoaiPhong;
import com.anh10.karaoke.entity.NhomDichVu;
import com.anh10.karaoke.entity.PhongHat;
import com.anh10.karaoke.exception.ApiException;
import com.anh10.karaoke.repository.MasterRepositories.DichVuRepository;
import com.anh10.karaoke.repository.MasterRepositories.LoaiPhongRepository;
import com.anh10.karaoke.repository.MasterRepositories.NhomDichVuRepository;
import com.anh10.karaoke.repository.MasterRepositories.PhongHatRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class QuanLyDanhMucService {

    private final PhongHatRepository phongHatRepository;
    private final LoaiPhongRepository loaiPhongRepository;
    private final DichVuRepository dichVuRepository;
    private final NhomDichVuRepository nhomDichVuRepository;
    private final NhatKyService nhatKyService;

    public QuanLyDanhMucService(PhongHatRepository phongHatRepository,
                                LoaiPhongRepository loaiPhongRepository,
                                DichVuRepository dichVuRepository,
                                NhomDichVuRepository nhomDichVuRepository,
                                NhatKyService nhatKyService) {
        this.phongHatRepository = phongHatRepository;
        this.loaiPhongRepository = loaiPhongRepository;
        this.dichVuRepository = dichVuRepository;
        this.nhomDichVuRepository = nhomDichVuRepository;
        this.nhatKyService = nhatKyService;
    }

    // ==================== PHÒNG HÁT (MH13) ====================

    @Transactional(readOnly = true)
    public List<Map<String, Object>> danhSachPhong(String tuKhoa) {
        String kw = tuKhoa == null ? "" : tuKhoa.trim().toLowerCase();
        return phongHatRepository.findAll().stream()
                .filter(p -> kw.isEmpty()
                        || p.getMaPhong().toLowerCase().contains(kw)
                        || p.getTenPhong().toLowerCase().contains(kw))
                .sorted((a, b) -> a.getMaPhong().compareToIgnoreCase(b.getMaPhong()))
                .map(this::toRoomMap)
                .toList();
    }

    @Transactional
    public Map<String, Object> themPhong(RoomUpsertRequest req, AuthResponse user) {
        String maPhong = req.getMaPhong().trim().toUpperCase();
        if (phongHatRepository.existsById(maPhong)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Mã phòng đã tồn tại: " + maPhong);
        }
        validateRoomNumbers(req);
        LoaiPhong lp = loaiPhongRepository.findById(req.getMaLoaiPhong())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,
                        "Không tìm thấy loại phòng: " + req.getMaLoaiPhong()));

        String trangThai = (req.getTrangThai() == null || req.getTrangThai().isBlank())
                ? "Trống" : req.getTrangThai().trim();
        if ("Đang hát".equals(trangThai)) {
            trangThai = "Trống";
        }

        PhongHat p = new PhongHat();
        p.setMaPhong(maPhong);
        p.setTenPhong(req.getTenPhong().trim());
        p.setLoaiPhong(lp);
        p.setSucChua(req.getSucChua());
        p.setGiaTheoGio(req.getGiaTheoGio());
        p.setTrangThai(trangThai);
        p.setCapNhatLuc(LocalDateTime.now());
        phongHatRepository.save(p);

        nhatKyService.ghi(user, "THEM_PHONG", "PHONGHAT", maPhong,
                "Tên: " + p.getTenPhong() + " | Sức chứa: " + p.getSucChua() + " | Giá: " + p.getGiaTheoGio());
        return toRoomMap(p);
    }

    @Transactional
    public Map<String, Object> suaPhong(String maPhong, RoomUpsertRequest req, AuthResponse user) {
        PhongHat p = phongHatRepository.findById(maPhong)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,
                        "Không tìm thấy phòng: " + maPhong));
        validateRoomNumbers(req);
        LoaiPhong lp = loaiPhongRepository.findById(req.getMaLoaiPhong())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,
                        "Không tìm thấy loại phòng: " + req.getMaLoaiPhong()));

        String trangThaiMoi = (req.getTrangThai() == null || req.getTrangThai().isBlank())
                ? p.getTrangThai() : req.getTrangThai().trim();
        if ("Đang hát".equals(p.getTrangThai()) && !"Đang hát".equals(trangThaiMoi)) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Phòng " + maPhong + " đang có khách hát, không thể đổi trạng thái trong danh mục.");
        }

        BigDecimal giaCu = p.getGiaTheoGio();
        p.setTenPhong(req.getTenPhong().trim());
        p.setLoaiPhong(lp);
        p.setSucChua(req.getSucChua());
        p.setGiaTheoGio(req.getGiaTheoGio());
        p.setTrangThai(trangThaiMoi);
        p.setCapNhatLuc(LocalDateTime.now());
        phongHatRepository.save(p);

        nhatKyService.ghi(user, "SUA_PHONG", "PHONGHAT", maPhong,
                "Giá: " + giaCu + " -> " + p.getGiaTheoGio() + " | Trạng thái: " + p.getTrangThai());
        return toRoomMap(p);
    }

    @Transactional
    public Map<String, Object> xoaPhong(String maPhong, AuthResponse user) {
        PhongHat p = phongHatRepository.findById(maPhong)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,
                        "Không tìm thấy phòng: " + maPhong));
        if ("Đang hát".equals(p.getTrangThai())) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Phòng " + maPhong + " đang có khách hát, không thể xóa.");
        }
        try {
            phongHatRepository.delete(p);
            phongHatRepository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Không thể xóa phòng " + maPhong + " vì đã phát sinh lịch sử đặt phòng/hóa đơn. Vui lòng chuyển phòng sang trạng thái Bảo trì.");
        }
        nhatKyService.ghi(user, "XOA_PHONG", "PHONGHAT", maPhong,
                "Xóa phòng " + p.getTenPhong() + " (" + maPhong + ")");
        return Map.of("message", "Đã xóa phòng " + maPhong + ".", "maPhong", maPhong);
    }

    private void validateRoomNumbers(RoomUpsertRequest req) {
        if (req.getSucChua() == null || req.getSucChua() <= 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Sức chứa phòng phải lớn hơn 0 (RB03).");
        }
        if (req.getGiaTheoGio() == null || req.getGiaTheoGio().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Giá thuê theo giờ phải lớn hơn 0 (RB04).");
        }
    }

    private Map<String, Object> toRoomMap(PhongHat p) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("maPhong", p.getMaPhong());
        m.put("tenPhong", p.getTenPhong());
        m.put("maLoaiPhong", p.getLoaiPhong() != null ? p.getLoaiPhong().getMaLoaiPhong() : null);
        m.put("tenLoaiPhong", p.getLoaiPhong() != null ? p.getLoaiPhong().getTenLoaiPhong() : "");
        m.put("sucChua", p.getSucChua());
        m.put("giaTheoGio", p.getGiaTheoGio());
        m.put("trangThai", p.getTrangThai());
        m.put("capNhatLuc", p.getCapNhatLuc());
        return m;
    }

    // ==================== DỊCH VỤ (MH14) ====================

    @Transactional(readOnly = true)
    public List<Map<String, Object>> danhSachDichVu(String maNhomDV) {
        String loc = maNhomDV == null ? "" : maNhomDV.trim();
        return dichVuRepository.findAll().stream()
                .filter(d -> loc.isEmpty() || "ALL".equalsIgnoreCase(loc)
                        || (d.getNhomDichVu() != null && loc.equalsIgnoreCase(d.getNhomDichVu().getMaNhomDV())))
                .sorted((a, b) -> a.getMaDichVu().compareToIgnoreCase(b.getMaDichVu()))
                .map(this::toServiceMap)
                .toList();
    }

    @Transactional
    public Map<String, Object> themDichVu(ServiceUpsertRequest req, AuthResponse user) {
        String ten = req.getTenDichVu().trim();
        boolean trungTen = dichVuRepository.findAll().stream()
                .anyMatch(d -> d.getTenDichVu().equalsIgnoreCase(ten));
        if (trungTen) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Tên dịch vụ đã tồn tại: " + ten);
        }
        validateServiceNumbers(req);
        NhomDichVu nhom = nhomDichVuRepository.findById(req.getMaNhomDV())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,
                        "Không tìm thấy nhóm dịch vụ: " + req.getMaNhomDV()));

        String maDV = sinhMaDichVu();
        DichVu dv = new DichVu();
        dv.setMaDichVu(maDV);
        dv.setTenDichVu(ten);
        dv.setNhomDichVu(nhom);
        dv.setDonGiaBan(req.getDonGiaBan());
        dv.setSoLuongTon(req.getSoLuongTon());
        dv.setTrangThai((req.getTrangThai() == null || req.getTrangThai().isBlank())
                ? "Đang bán" : req.getTrangThai().trim());
        dichVuRepository.save(dv);

        nhatKyService.ghi(user, "THEM_DICH_VU", "DICHVU", maDV,
                "Tên: " + ten + " | Giá: " + dv.getDonGiaBan() + " | Tồn: " + dv.getSoLuongTon());
        return toServiceMap(dv);
    }

    @Transactional
    public Map<String, Object> suaDichVu(String maDV, ServiceUpsertRequest req, AuthResponse user) {
        DichVu dv = dichVuRepository.findById(maDV)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,
                        "Không tìm thấy dịch vụ: " + maDV));
        String ten = req.getTenDichVu().trim();
        boolean trungTen = dichVuRepository.findAll().stream()
                .anyMatch(d -> !d.getMaDichVu().equalsIgnoreCase(maDV) && d.getTenDichVu().equalsIgnoreCase(ten));
        if (trungTen) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Tên dịch vụ đã tồn tại: " + ten);
        }
        validateServiceNumbers(req);
        NhomDichVu nhom = nhomDichVuRepository.findById(req.getMaNhomDV())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,
                        "Không tìm thấy nhóm dịch vụ: " + req.getMaNhomDV()));

        BigDecimal giaCu = dv.getDonGiaBan();
        dv.setTenDichVu(ten);
        dv.setNhomDichVu(nhom);
        dv.setDonGiaBan(req.getDonGiaBan());
        dv.setSoLuongTon(req.getSoLuongTon());
        if (req.getTrangThai() != null && !req.getTrangThai().isBlank()) {
            dv.setTrangThai(req.getTrangThai().trim());
        }
        dichVuRepository.save(dv);

        nhatKyService.ghi(user, "SUA_DICH_VU", "DICHVU", maDV,
                "Giá: " + giaCu + " -> " + dv.getDonGiaBan() + " | Tồn: " + dv.getSoLuongTon());
        return toServiceMap(dv);
    }

    @Transactional
    public Map<String, Object> doiTrangThaiDichVu(String maDV, String trangThaiMoi, AuthResponse user) {
        DichVu dv = dichVuRepository.findById(maDV)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,
                        "Không tìm thấy dịch vụ: " + maDV));
        String cu = dv.getTrangThai();
        String moi = (trangThaiMoi == null || trangThaiMoi.isBlank())
                ? ("Đang bán".equals(cu) ? "Ngừng bán" : "Đang bán")
                : trangThaiMoi.trim();
        dv.setTrangThai(moi);
        dichVuRepository.save(dv);

        nhatKyService.ghi(user, "DOI_TRANG_THAI_DV", "DICHVU", maDV, cu + " -> " + moi);
        return toServiceMap(dv);
    }

    @Transactional
    public Map<String, Object> xoaDichVu(String maDV, AuthResponse user) {
        DichVu dv = dichVuRepository.findById(maDV)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,
                        "Không tìm thấy dịch vụ: " + maDV));
        try {
            dichVuRepository.delete(dv);
            dichVuRepository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Không thể xóa dịch vụ " + maDV + " vì đã phát sinh trong đơn gọi món/phiếu nhập. Vui lòng chuyển sang Ngừng bán.");
        }
        nhatKyService.ghi(user, "XOA_DICH_VU", "DICHVU", maDV,
                "Xóa dịch vụ " + dv.getTenDichVu() + " (" + maDV + ")");
        return Map.of("message", "Đã xóa dịch vụ " + maDV + ".", "maDichVu", maDV);
    }

    private void validateServiceNumbers(ServiceUpsertRequest req) {
        if (req.getDonGiaBan() == null || req.getDonGiaBan().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Đơn giá bán phải lớn hơn 0 (RB08).");
        }
        if (req.getSoLuongTon() == null || req.getSoLuongTon() < 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Số lượng tồn kho không được âm (RB09).");
        }
    }

    private String sinhMaDichVu() {
        int max = 0;
        for (DichVu dv : dichVuRepository.findAll()) {
            try {
                if (dv.getMaDichVu().startsWith("DV")) {
                    int n = Integer.parseInt(dv.getMaDichVu().substring(2));
                    if (n > max) max = n;
                }
            } catch (Exception ignored) {
            }
        }
        return String.format("DV%02d", max + 1);
    }

    private Map<String, Object> toServiceMap(DichVu d) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("maDichVu", d.getMaDichVu());
        m.put("tenDichVu", d.getTenDichVu());
        m.put("maNhomDV", d.getNhomDichVu() != null ? d.getNhomDichVu().getMaNhomDV() : null);
        m.put("tenNhomDV", d.getNhomDichVu() != null ? d.getNhomDichVu().getTenNhomDV() : "");
        m.put("donGiaBan", d.getDonGiaBan());
        m.put("soLuongTon", d.getSoLuongTon());
        m.put("trangThai", d.getTrangThai());
        return m;
    }
}
