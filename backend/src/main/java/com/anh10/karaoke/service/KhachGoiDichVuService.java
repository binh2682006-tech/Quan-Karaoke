package com.anh10.karaoke.service;

import com.anh10.karaoke.dto.ActiveSessionResponse;
import com.anh10.karaoke.dto.AuthResponse;
import com.anh10.karaoke.dto.CustomerServiceOrderRequest;
import com.anh10.karaoke.dto.ServiceOrderResponse;
import com.anh10.karaoke.dto.SessionInfoDto;
import com.anh10.karaoke.entity.ChiTietGoiDichVu;
import com.anh10.karaoke.entity.KhachHang;
import com.anh10.karaoke.entity.PhienPhong;
import com.anh10.karaoke.entity.PhieuGoiDichVu;
import com.anh10.karaoke.exception.ApiException;
import com.anh10.karaoke.repository.ChiTietGoiDichVuRepository;
import com.anh10.karaoke.repository.KhachHangRepository;
import com.anh10.karaoke.repository.PhienPhongRepository;
import com.anh10.karaoke.repository.PhieuGoiDichVuRepository;
import com.anh10.karaoke.service.TonKhoValidatorService.MonHopLe;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Service MH04: khóa quyền gọi dịch vụ theo phiên phòng đang hát (RB20),
 * kiểm tra tồn kho (RB10, RB11) và tạo phiếu gọi món Online / Chờ xác nhận.
 */
@Service
public class KhachGoiDichVuService {

    public static final String KENH_ONLINE = "Online";
    public static final String TRANG_THAI_CHO_XAC_NHAN = "Chờ xác nhận";

    private static final int MA_PHIEU_GOI_MAX = 9999;

    private final PhienPhongRepository phienPhongRepository;
    private final PhieuGoiDichVuRepository phieuGoiDichVuRepository;
    private final ChiTietGoiDichVuRepository chiTietGoiDichVuRepository;
    private final KhachHangRepository khachHangRepository;
    private final TonKhoValidatorService tonKhoValidatorService;
    private final ThongBaoService thongBaoService;

    public KhachGoiDichVuService(PhienPhongRepository phienPhongRepository,
                                 PhieuGoiDichVuRepository phieuGoiDichVuRepository,
                                 ChiTietGoiDichVuRepository chiTietGoiDichVuRepository,
                                 KhachHangRepository khachHangRepository,
                                 TonKhoValidatorService tonKhoValidatorService,
                                 ThongBaoService thongBaoService) {
        this.phienPhongRepository = phienPhongRepository;
        this.phieuGoiDichVuRepository = phieuGoiDichVuRepository;
        this.chiTietGoiDichVuRepository = chiTietGoiDichVuRepository;
        this.khachHangRepository = khachHangRepository;
        this.tonKhoValidatorService = tonKhoValidatorService;
        this.thongBaoService = thongBaoService;
    }

    /** Tầng 1: các phòng đang hát của chính khách; nếu có mã phiên thì trả kèm phiên khớp mã. */
    @Transactional(readOnly = true)
    public ActiveSessionResponse layPhienHienTai(String maPhienCode, AuthResponse currentUser) {
        String maKH = requireMaKH(currentUser);
        List<SessionInfoDto> cuaToi = phienPhongRepository.findByKhachHang_MaKHAndDangMoTrue(maKH)
                .stream()
                .map(p -> SessionInfoDto.from(p, maKH))
                .toList();

        SessionInfoDto theoMa = null;
        if (maPhienCode != null && !maPhienCode.isBlank()) {
            PhienPhong phien = phienPhongRepository
                    .findByMaPhienCodeIgnoreCaseAndDangMoTrue(maPhienCode.trim())
                    .orElse(null);
            if (phien != null) {
                theoMa = SessionInfoDto.from(phien, maKH);
            }
        }
        return new ActiveSessionResponse(cuaToi, theoMa);
    }

    /** Tầng 2: bạn đi cùng nhập mã phiên phòng đang mở để mở khóa gọi dịch vụ. */
    @Transactional(readOnly = true)
    public SessionInfoDto thamGiaPhien(String maPhienCode, AuthResponse currentUser) {
        String maKH = requireMaKH(currentUser);
        String code = maPhienCode == null ? "" : maPhienCode.trim();
        if (code.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Vui lòng nhập mã phiên phòng.");
        }
        PhienPhong phien = phienPhongRepository.findByMaPhienCodeIgnoreCaseAndDangMoTrue(code)
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST,
                        "Mã phiên phòng " + code + " không đúng hoặc phòng đã thanh toán."));
        return SessionInfoDto.from(phien, maKH);
    }

    /** Khách gửi đơn gọi dịch vụ gắn chặt phiên phòng đang mở. */
    @Transactional
    public ServiceOrderResponse goiDichVu(CustomerServiceOrderRequest req, AuthResponse currentUser) {
        String maKH = requireMaKH(currentUser);
        String maPhong = req.getMaPhong() == null ? "" : req.getMaPhong().trim();
        if (maPhong.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Vui lòng chọn phòng đang hát.");
        }

        // RB20: xác thực quyền gọi món theo Chủ phòng hoặc mã phiên phòng đang mở
        PhienPhong phien = xacThucQuyenGoiMon(maPhong, req.getMaPhienCode(), maKH);

        // RB10, RB11: kiểm tra tồn kho trước khi tạo phiếu
        List<MonHopLe> monList = tonKhoValidatorService.xacThucTonKho(req.getItems());

        KhachHang khachHang = khachHangRepository.findById(maKH)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,
                        "Không tìm thấy hồ sơ khách hàng: " + maKH));

        PhieuGoiDichVu phieu = new PhieuGoiDichVu();
        phieu.setMaPhieuGoi(sinhMaPhieuGoi());
        phieu.setKenhGoi(KENH_ONLINE);
        phieu.setThoiGianGoi(LocalDateTime.now());
        phieu.setTrangThai(TRANG_THAI_CHO_XAC_NHAN);
        phieu.setNguoiGhi(khachHang.getHoTen());
        phieu.setGhiChu(null);
        phieu.setPhongHat(phien.getPhongHat());
        phieu.setPhienPhong(phien);
        phieu.setKhachHang(khachHang);
        phieu.setNhanVienXacNhan(null);
        phieu = phieuGoiDichVuRepository.save(phieu);

        List<ServiceOrderResponse.Item> itemDtos = new ArrayList<>();
        BigDecimal tongTien = BigDecimal.ZERO;
        int tongSoLuong = 0;
        for (MonHopLe mon : monList) {
            BigDecimal donGia = mon.dichVu().getDonGiaBan();
            BigDecimal thanhTien = donGia.multiply(BigDecimal.valueOf(mon.soLuong()));
            ChiTietGoiDichVu ct = new ChiTietGoiDichVu();
            ct.setPhieuGoiDichVu(phieu);
            ct.setDichVu(mon.dichVu());
            ct.setSoLuong(mon.soLuong());
            ct.setDonGia(donGia);
            ct.setThanhTien(thanhTien);
            chiTietGoiDichVuRepository.save(ct);
            itemDtos.add(new ServiceOrderResponse.Item(
                    mon.dichVu().getMaDichVu(),
                    mon.dichVu().getTenDichVu(),
                    mon.soLuong(),
                    donGia,
                    thanhTien));
            tongTien = tongTien.add(thanhTien);
            tongSoLuong += mon.soLuong();
        }

        thongBaoService.guiChoVaiTro(
                "NHAN_VIEN",
                ThongBaoService.GOI_MON_MOI,
                "Khách hàng " + khachHang.getHoTen() + " vừa gọi " + tongSoLuong
                        + " món cho phòng " + maPhong + " (mã phiên " + phien.getMaPhienCode()
                        + ") — phiếu " + phieu.getMaPhieuGoi() + ".",
                phieu.getMaPhieuGoi());

        return new ServiceOrderResponse(
                phieu.getMaPhieuGoi(),
                phieu.getKenhGoi(),
                phieu.getThoiGianGoi(),
                phieu.getTrangThai(),
                maPhong,
                phien.getMaPhienCode(),
                maKH,
                khachHang.getHoTen(),
                phieu.getGhiChu(),
                itemDtos,
                tongTien);
    }

    /**
     * Tầng 1: khách là chủ một phòng đang hát trùng maPhong -> cho phép.
     * Tầng 2: mã phiên phòng đang mở khớp đúng phòng -> cho phép.
     * Ngược lại chặn 403/400 (RB20).
     */
    private PhienPhong xacThucQuyenGoiMon(String maPhong, String maPhienCode, String maKH) {
        List<PhienPhong> cuaToi = phienPhongRepository.findByKhachHang_MaKHAndDangMoTrue(maKH);
        for (PhienPhong p : cuaToi) {
            if (p.getPhongHat() != null && maPhong.equals(p.getPhongHat().getMaPhong())) {
                return p;
            }
        }

        String code = maPhienCode == null ? "" : maPhienCode.trim();
        if (!code.isEmpty()) {
            PhienPhong phien = phienPhongRepository.findByMaPhienCodeIgnoreCaseAndDangMoTrue(code)
                    .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST,
                            "Mã phiên phòng " + code + " không đúng hoặc phòng đã thanh toán."));
            String maPhongCuaPhien = phien.getPhongHat() == null ? null : phien.getPhongHat().getMaPhong();
            if (!maPhong.equals(maPhongCuaPhien)) {
                throw new ApiException(HttpStatus.BAD_REQUEST,
                        "Mã phiên phòng " + code + " không thuộc phòng " + maPhong + ".");
            }
            return phien;
        }

        throw new ApiException(HttpStatus.FORBIDDEN,
                "Bạn chưa có phòng đang hát. Vui lòng nhập mã phiên phòng để gọi dịch vụ.");
    }

    private String requireMaKH(AuthResponse currentUser) {
        if (currentUser == null || currentUser.getMaKH() == null || currentUser.getMaKH().isBlank()) {
            throw new ApiException(HttpStatus.FORBIDDEN,
                    "Chỉ tài khoản khách hàng được gọi dịch vụ tại phòng.");
        }
        return currentUser.getMaKH();
    }

    private String sinhMaPhieuGoi() {
        int max = phieuGoiDichVuRepository.findTopByMaPhieuGoiStartingWithOrderByMaPhieuGoiDesc("DV-")
                .map(p -> {
                    try {
                        return Integer.parseInt(p.getMaPhieuGoi().substring(3));
                    } catch (NumberFormatException ex) {
                        return 0;
                    }
                })
                .orElse(0);
        int next = Math.min(max + 1, MA_PHIEU_GOI_MAX);
        return String.format("DV-%04d", next);
    }
}
