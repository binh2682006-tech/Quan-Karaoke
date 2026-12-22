package com.anh10.karaoke.service;

import com.anh10.karaoke.dto.AuthResponse;
import com.anh10.karaoke.dto.ComplaintOverviewResponse;
import com.anh10.karaoke.dto.ComplaintResponse;
import com.anh10.karaoke.dto.ComplaintResponse.Item;
import com.anh10.karaoke.dto.CreateComplaintRequest;
import com.anh10.karaoke.dto.ResolveComplaintRequest;
import com.anh10.karaoke.entity.ChiTietGoiDichVu;
import com.anh10.karaoke.entity.ChiTietKhieuNai;
import com.anh10.karaoke.entity.DichVu;
import com.anh10.karaoke.entity.KhieuNai;
import com.anh10.karaoke.entity.NhanVien;
import com.anh10.karaoke.entity.PhienPhong;
import com.anh10.karaoke.entity.PhieuGoiDichVu;
import com.anh10.karaoke.entity.PhongHat;
import com.anh10.karaoke.entity.TaiKhoan;
import com.anh10.karaoke.exception.ApiException;
import com.anh10.karaoke.repository.ChiTietGoiDichVuRepository;
import com.anh10.karaoke.repository.ChiTietKhieuNaiRepository;
import com.anh10.karaoke.repository.KhieuNaiRepository;
import com.anh10.karaoke.repository.MasterRepositories.DichVuRepository;
import com.anh10.karaoke.repository.MasterRepositories.PhongHatRepository;
import com.anh10.karaoke.repository.NhanVienRepository;
import com.anh10.karaoke.repository.PhienPhongRepository;
import com.anh10.karaoke.repository.PhieuGoiDichVuRepository;
import com.anh10.karaoke.repository.TaiKhoanRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Service điều phối luồng khiếu nại 2 bước (Phần 15):
 * Nhân viên gửi yêu cầu (tạm khóa thu tiền) → Quản lý thẩm định chấp nhận (hoàn kho, sửa phiếu) hoặc từ chối.
 */
@Service
public class KhieuNaiService {

    public static final String CHO_XU_LY = "Chờ xử lý";
    public static final String DA_CHAP_NHAN = "Đã chấp nhận";
    public static final String DA_TU_CHOI = "Đã từ chối";
    public static final String TRANG_THAI_DA_GIAO = "Đã giao";
    private static final int MA_KN_MAX = 9999;

    private final KhieuNaiRepository khieuNaiRepository;
    private final ChiTietKhieuNaiRepository chiTietKhieuNaiRepository;
    private final PhongHatRepository phongHatRepository;
    private final PhienPhongRepository phienPhongRepository;
    private final PhieuGoiDichVuRepository phieuGoiDichVuRepository;
    private final ChiTietGoiDichVuRepository chiTietGoiDichVuRepository;
    private final DichVuRepository dichVuRepository;
    private final NhanVienRepository nhanVienRepository;
    private final TaiKhoanRepository taiKhoanRepository;
    private final ThongBaoService thongBaoService;
    private final NhatKyService nhatKyService;

    public KhieuNaiService(KhieuNaiRepository khieuNaiRepository,
                           ChiTietKhieuNaiRepository chiTietKhieuNaiRepository,
                           PhongHatRepository phongHatRepository,
                           PhienPhongRepository phienPhongRepository,
                           PhieuGoiDichVuRepository phieuGoiDichVuRepository,
                           ChiTietGoiDichVuRepository chiTietGoiDichVuRepository,
                           DichVuRepository dichVuRepository,
                           NhanVienRepository nhanVienRepository,
                           TaiKhoanRepository taiKhoanRepository,
                           ThongBaoService thongBaoService,
                           NhatKyService nhatKyService) {
        this.khieuNaiRepository = khieuNaiRepository;
        this.chiTietKhieuNaiRepository = chiTietKhieuNaiRepository;
        this.phongHatRepository = phongHatRepository;
        this.phienPhongRepository = phienPhongRepository;
        this.phieuGoiDichVuRepository = phieuGoiDichVuRepository;
        this.chiTietGoiDichVuRepository = chiTietGoiDichVuRepository;
        this.dichVuRepository = dichVuRepository;
        this.nhanVienRepository = nhanVienRepository;
        this.taiKhoanRepository = taiKhoanRepository;
        this.thongBaoService = thongBaoService;
        this.nhatKyService = nhatKyService;
    }

    /** Nhân viên gửi phiếu khiếu nại: chỉ lưu phiếu Chờ xử lý, chưa sửa món và chưa hoàn kho. */
    @Transactional
    public ComplaintResponse nhanVienGuiKhieuNai(CreateComplaintRequest req, AuthResponse currentUser) {
        NhanVien nvGui = requireNhanVien(currentUser);
        String maPhong = req.getMaPhong() == null ? "" : req.getMaPhong().trim();
        PhongHat phong = phongHatRepository.findById(maPhong)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,
                        "Không tìm thấy phòng: " + maPhong));
        PhienPhong phien = phienPhongRepository
                .findByPhongHat_MaPhongAndDangMoTrue(phong.getMaPhong())
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST,
                        "Phòng " + maPhong + " chưa có phiên hát đang mở để gửi khiếu nại."));
        if (khieuNaiRepository.existsByPhienPhong_MaPhienPhongAndTrangThai(
                phien.getMaPhienPhong(), CHO_XU_LY)) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Phòng " + maPhong + " đã có phiếu khiếu nại đang chờ Quản lý xử lý.");
        }

        LocalTime deXuatGioRa = parseGio(req.getDeXuatGioRa(), "giờ ra đề xuất");

        // Tập dòng phiếu gọi món Đã giao hợp lệ thuộc phiên phòng hiện tại
        Map<Integer, ChiTietGoiDichVu> dongHopLe = new LinkedHashMap<>();
        List<PhieuGoiDichVu> phieuList = phieuGoiDichVuRepository
                .findByPhienPhong_MaPhienPhongOrderByThoiGianGoiDesc(phien.getMaPhienPhong());
        for (PhieuGoiDichVu phieu : phieuList) {
            if (!TRANG_THAI_DA_GIAO.equals(phieu.getTrangThai())) {
                continue;
            }
            for (ChiTietGoiDichVu ct : chiTietGoiDichVuRepository
                    .findByPhieuGoiDichVu_MaPhieuGoi(phieu.getMaPhieuGoi())) {
                dongHopLe.put(ct.getMaChiTietGoi(), ct);
            }
        }

        List<ChiTietKhieuNai> chiTiets = new ArrayList<>();
        if (req.getDeXuatItems() != null) {
            for (CreateComplaintRequest.Item it : req.getDeXuatItems()) {
                if (it == null || it.getMaChiTietGoi() == null || it.getSlDeXuat() == null) {
                    continue;
                }
                ChiTietGoiDichVu ct = dongHopLe.get(it.getMaChiTietGoi());
                if (ct == null) {
                    throw new ApiException(HttpStatus.BAD_REQUEST,
                            "Dòng phiếu gọi món #" + it.getMaChiTietGoi()
                                    + " không thuộc phiếu Đã giao của phòng " + maPhong + ".");
                }
                int slCu = ct.getSoLuong() == null ? 0 : ct.getSoLuong();
                if (it.getSlDeXuat() < 0 || it.getSlDeXuat() > slCu) {
                    throw new ApiException(HttpStatus.BAD_REQUEST,
                            "Số lượng đề xuất cho " + tenDichVu(ct) + " phải từ 0 đến " + slCu + ".");
                }
                ChiTietKhieuNai ctk = new ChiTietKhieuNai();
                ctk.setChiTietGoiDichVu(ct);
                ctk.setDichVu(ct.getDichVu());
                ctk.setSlCu(slCu);
                ctk.setSlDeXuat(it.getSlDeXuat());
                chiTiets.add(ctk);
            }
        }

        KhieuNai kn = new KhieuNai();
        kn.setMaKN(sinhMaKN());
        kn.setThoiGianGui(LocalDateTime.now());
        kn.setNoiDung(req.getNoiDung().trim());
        kn.setDeXuatGioRa(deXuatGioRa);
        kn.setGioRaDuyet(null);
        kn.setTrangThai(CHO_XU_LY);
        kn.setPhanHoiQuanLy(null);
        kn.setThoiGianXuLy(null);
        kn.setPhongHat(phong);
        kn.setPhienPhong(phien);
        kn.setNhanVienGui(nvGui);
        kn.setQuanLyXuLy(null);
        kn = khieuNaiRepository.save(kn);

        for (ChiTietKhieuNai ctk : chiTiets) {
            ctk.setKhieuNai(kn);
            chiTietKhieuNaiRepository.save(ctk);
        }

        nhatKyService.ghi(currentUser, "GUI_KHIEU_NAI", "KHIEUNAI", kn.getMaKN(),
                "Nhân viên " + nvGui.getMaNV() + " gửi yêu cầu khiếu nại cho phòng " + phong.getMaPhong()
                        + " (phiên " + phien.getMaPhienCode() + ").");

        thongBaoService.guiChoVaiTro("QUAN_LY", ThongBaoService.KHIEU_NAI_MOI,
                "Khiếu nại mới " + kn.getMaKN() + " từ phòng " + phong.getMaPhong()
                        + " đang chờ Quản lý thẩm định.",
                kn.getMaKN());

        return toResponse(kn);
    }

    /** Quản lý thẩm định: Chấp nhận điều chỉnh (sửa món, hoàn kho, cập nhật giờ ra) hoặc Từ chối. */
    @Transactional
    public ComplaintResponse quanLyXuLyKhieuNai(String maKN, ResolveComplaintRequest req,
                                                AuthResponse currentUser) {
        NhanVien nvXuLy = requireQuanLy(currentUser);
        String ma = maKN == null ? "" : maKN.trim();
        KhieuNai kn = khieuNaiRepository.findById(ma)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,
                        "Không tìm thấy phiếu khiếu nại: " + ma));
        if (!CHO_XU_LY.equals(kn.getTrangThai())) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Phiếu khiếu nại " + ma + " đã được xử lý trước đó.");
        }

        List<ChiTietKhieuNai> chiTiets = chiTietKhieuNaiRepository.findByKhieuNai_MaKN(kn.getMaKN());
        Map<Integer, Integer> duyetMap = new LinkedHashMap<>();
        if (req.getDuyetItems() != null) {
            for (ResolveComplaintRequest.Item it : req.getDuyetItems()) {
                if (it != null && it.getMaCTKN() != null && it.getSlDuyet() != null) {
                    duyetMap.put(it.getMaCTKN(), it.getSlDuyet());
                }
            }
        }

        boolean chapNhan = Boolean.TRUE.equals(req.getChapNhan());
        String phanHoi = req.getPhanHoiQuanLy().trim();

        if (chapNhan) {
            LocalTime gioRaDuyet = parseGio(req.getGioRaDuyet(), "giờ ra duyệt");
            if (gioRaDuyet == null) {
                gioRaDuyet = kn.getDeXuatGioRa();
            }

            for (ChiTietKhieuNai ctk : chiTiets) {
                int slCu = ctk.getSlCu() == null ? 0 : ctk.getSlCu();
                int slDuyet = duyetMap.containsKey(ctk.getMaCTKN())
                        ? duyetMap.get(ctk.getMaCTKN()) : slCu;
                if (slDuyet < 0 || slDuyet > slCu) {
                    throw new ApiException(HttpStatus.BAD_REQUEST,
                            "Số lượng duyệt cho " + tenDichVuCua(ctk) + " phải từ 0 đến " + slCu + ".");
                }
                ctk.setSlDuyet(slDuyet);

                ChiTietGoiDichVu ctGoi = ctk.getChiTietGoiDichVu();
                if (ctGoi != null) {
                    int hienTai = ctGoi.getSoLuong() == null ? slCu : ctGoi.getSoLuong();
                    int chenhLech = hienTai - slDuyet;
                    if (chenhLech > 0) {
                        hoanTonKho(ctk.getDichVu() != null ? ctk.getDichVu() : ctGoi.getDichVu(), chenhLech);
                    }
                    if (slDuyet == 0) {
                        // Gỡ tham chiếu trước khi xóa dòng chi tiết phiếu gọi món
                        ctk.setChiTietGoiDichVu(null);
                        chiTietKhieuNaiRepository.save(ctk);
                        chiTietGoiDichVuRepository.delete(ctGoi);
                    } else {
                        BigDecimal donGia = ctGoi.getDonGia() == null ? BigDecimal.ZERO : ctGoi.getDonGia();
                        ctGoi.setSoLuong(slDuyet);
                        ctGoi.setThanhTien(donGia.multiply(BigDecimal.valueOf(slDuyet))
                                .setScale(0, RoundingMode.HALF_UP));
                        chiTietGoiDichVuRepository.save(ctGoi);
                        chiTietKhieuNaiRepository.save(ctk);
                    }
                } else {
                    chiTietKhieuNaiRepository.save(ctk);
                }
            }

            kn.setTrangThai(DA_CHAP_NHAN);
            kn.setGioRaDuyet(gioRaDuyet);
            if (gioRaDuyet != null && kn.getPhienPhong() != null) {
                PhienPhong phien = kn.getPhienPhong();
                phien.setGioRaDuKien(gioRaDuyet);
                phienPhongRepository.save(phien);
            }
        } else {
            for (ChiTietKhieuNai ctk : chiTiets) {
                ctk.setSlDuyet(ctk.getSlCu());
                chiTietKhieuNaiRepository.save(ctk);
            }
            kn.setTrangThai(DA_TU_CHOI);
            kn.setGioRaDuyet(null);
        }

        kn.setPhanHoiQuanLy(phanHoi);
        kn.setThoiGianXuLy(LocalDateTime.now());
        kn.setQuanLyXuLy(nvXuLy);
        kn = khieuNaiRepository.save(kn);

        thongBaoService.danhDauDaDocTheoThamChieu(ThongBaoService.KHIEU_NAI_MOI, kn.getMaKN());

        nhatKyService.ghi(currentUser, chapNhan ? "CHAP_NHAN_KHIEU_NAI" : "TU_CHOI_KHIEU_NAI",
                "KHIEUNAI", kn.getMaKN(),
                "Quản lý " + nvXuLy.getMaNV() + (chapNhan ? " chấp nhận điều chỉnh" : " từ chối")
                        + " khiếu nại " + kn.getMaKN() + " của phòng "
                        + (kn.getPhongHat() == null ? "?" : kn.getPhongHat().getMaPhong())
                        + ": " + phanHoi);

        if (kn.getNhanVienGui() != null) {
            TaiKhoan tkNv = taiKhoanRepository
                    .findByNhanVien_MaNV(kn.getNhanVienGui().getMaNV()).orElse(null);
            if (tkNv != null) {
                thongBaoService.guiChoTaiKhoan(tkNv.getMaTaiKhoan(), ThongBaoService.KQ_KHIEU_NAI,
                        "Quản lý đã " + (chapNhan ? "chấp nhận" : "từ chối") + " khiếu nại "
                                + kn.getMaKN() + " của phòng "
                                + (kn.getPhongHat() == null ? "?" : kn.getPhongHat().getMaPhong())
                                + ": " + phanHoi,
                        kn.getMaKN());
            }
        }

        return toResponse(kn);
    }

    @Transactional(readOnly = true)
    public ComplaintOverviewResponse layTongQuan() {
        List<KhieuNai> tatCa = khieuNaiRepository.findAllByOrderByThoiGianGuiDesc();
        List<ComplaintResponse> choXuLy = tatCa.stream()
                .filter(k -> CHO_XU_LY.equals(k.getTrangThai()))
                .map(this::toResponse)
                .toList();
        List<ComplaintResponse> lichSu = tatCa.stream()
                .filter(k -> !CHO_XU_LY.equals(k.getTrangThai()))
                .map(this::toResponse)
                .toList();
        long soChapNhan = tatCa.stream().filter(k -> DA_CHAP_NHAN.equals(k.getTrangThai())).count();
        long soTuChoi = tatCa.stream().filter(k -> DA_TU_CHOI.equals(k.getTrangThai())).count();
        return new ComplaintOverviewResponse(choXuLy, lichSu, choXuLy.size(), soChapNhan, soTuChoi);
    }

    private void hoanTonKho(DichVu dichVu, int soLuongHoan) {
        if (dichVu == null) {
            return;
        }
        DichVu dv = dichVuRepository.khoaTheoMaDichVu(dichVu.getMaDichVu())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,
                        "Không tìm thấy dịch vụ: " + dichVu.getMaDichVu()));
        int ton = dv.getSoLuongTon() == null ? 0 : dv.getSoLuongTon();
        dv.setSoLuongTon(ton + soLuongHoan);
        dichVuRepository.save(dv);
    }

    private ComplaintResponse toResponse(KhieuNai kn) {
        List<Item> items = new ArrayList<>();
        for (ChiTietKhieuNai ctk : chiTietKhieuNaiRepository.findByKhieuNai_MaKN(kn.getMaKN())) {
            ChiTietGoiDichVu ctGoi = ctk.getChiTietGoiDichVu();
            DichVu dv = ctk.getDichVu() != null ? ctk.getDichVu() : (ctGoi == null ? null : ctGoi.getDichVu());
            BigDecimal donGia;
            if (ctGoi != null && ctGoi.getDonGia() != null) {
                donGia = ctGoi.getDonGia();
            } else if (dv != null) {
                donGia = dv.getDonGiaBan();
            } else {
                donGia = BigDecimal.ZERO;
            }
            items.add(new Item(
                    ctk.getMaCTKN(),
                    ctGoi == null || ctGoi.getPhieuGoiDichVu() == null
                            ? null : ctGoi.getPhieuGoiDichVu().getMaPhieuGoi(),
                    dv == null ? null : dv.getMaDichVu(),
                    dv == null ? null : dv.getTenDichVu(),
                    ctk.getSlCu(),
                    ctk.getSlDeXuat(),
                    ctk.getSlDuyet(),
                    donGia));
        }
        return new ComplaintResponse(
                kn.getMaKN(),
                kn.getThoiGianGui(),
                kn.getPhongHat() == null ? null : kn.getPhongHat().getMaPhong(),
                kn.getPhongHat() == null ? null : kn.getPhongHat().getTenPhong(),
                kn.getPhienPhong() == null ? null : kn.getPhienPhong().getMaPhienCode(),
                kn.getPhienPhong() == null ? null : kn.getPhienPhong().getTenKhach(),
                kn.getNoiDung(),
                kn.getDeXuatGioRa(),
                kn.getGioRaDuyet(),
                kn.getPhienPhong() == null ? null : kn.getPhienPhong().getGioRaDuKien(),
                kn.getTrangThai(),
                kn.getPhanHoiQuanLy(),
                kn.getThoiGianXuLy(),
                kn.getNhanVienGui() == null ? null : kn.getNhanVienGui().getHoTen(),
                kn.getQuanLyXuLy() == null ? null : kn.getQuanLyXuLy().getHoTen(),
                items);
    }

    private String sinhMaKN() {
        List<KhieuNai> ds = khieuNaiRepository.timTheoPrefixMoiNhat("KN-");
        int max = 0;
        if (!ds.isEmpty()) {
            try {
                max = Integer.parseInt(ds.get(0).getMaKN().substring(3));
            } catch (NumberFormatException ex) {
                max = 0;
            }
        }
        int next = Math.min(max + 1, MA_KN_MAX);
        return String.format("KN-%04d", next);
    }

    private String tenDichVu(ChiTietGoiDichVu ct) {
        if (ct == null || ct.getDichVu() == null) {
            return "dịch vụ";
        }
        return ct.getDichVu().getTenDichVu();
    }

    private String tenDichVuCua(ChiTietKhieuNai ctk) {
        DichVu dv = ctk.getDichVu();
        if (dv == null && ctk.getChiTietGoiDichVu() != null) {
            dv = ctk.getChiTietGoiDichVu().getDichVu();
        }
        return dv == null ? "dịch vụ" : dv.getTenDichVu();
    }

    private LocalTime parseGio(String value, String nhan) {
        if (value == null || value.isBlank()) {
            return null;
        }
        String s = value.trim();
        try {
            if (s.length() == 4 && s.charAt(1) == ':') {
                s = "0" + s;
            }
            return LocalTime.parse(s);
        } catch (DateTimeParseException ex) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Định dạng " + nhan + " không hợp lệ. Vui lòng nhập HH:mm.");
        }
    }

    private NhanVien requireNhanVien(AuthResponse currentUser) {
        if (currentUser == null || currentUser.getMaNV() == null || currentUser.getMaNV().isBlank()) {
            throw new ApiException(HttpStatus.FORBIDDEN,
                    "Chỉ tài khoản Nhân viên được gửi yêu cầu khiếu nại.");
        }
        return nhanVienRepository.findById(currentUser.getMaNV())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,
                        "Không tìm thấy hồ sơ nhân viên: " + currentUser.getMaNV()));
    }

    private NhanVien requireQuanLy(AuthResponse currentUser) {
        if (currentUser == null || !"QUAN_LY".equals(currentUser.getRole())
                || currentUser.getMaNV() == null || currentUser.getMaNV().isBlank()) {
            throw new ApiException(HttpStatus.FORBIDDEN,
                    "Chỉ tài khoản Quản lý được thẩm định khiếu nại.");
        }
        return nhanVienRepository.findById(currentUser.getMaNV())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,
                        "Không tìm thấy hồ sơ nhân viên: " + currentUser.getMaNV()));
    }
}
