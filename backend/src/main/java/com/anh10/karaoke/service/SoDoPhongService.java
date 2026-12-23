package com.anh10.karaoke.service;

import com.anh10.karaoke.dto.AuthResponse;
import com.anh10.karaoke.dto.SoDoPhongResponse;
import com.anh10.karaoke.dto.SoDoPhongResponse.LichDatSapToi;
import com.anh10.karaoke.dto.SoDoPhongResponse.PhienHienTai;
import com.anh10.karaoke.dto.SoDoPhongResponse.PhongItem;
import com.anh10.karaoke.dto.UpdateRoomStatusRequest;
import com.anh10.karaoke.entity.KhachHang;
import com.anh10.karaoke.entity.NhanVien;
import com.anh10.karaoke.entity.PhienPhong;
import com.anh10.karaoke.entity.PhieuDatPhong;
import com.anh10.karaoke.entity.PhongHat;
import com.anh10.karaoke.exception.ApiException;
import com.anh10.karaoke.repository.MasterRepositories.PhongHatRepository;
import com.anh10.karaoke.repository.NhanVienRepository;
import com.anh10.karaoke.repository.PhienPhongRepository;
import com.anh10.karaoke.repository.PhieuDatPhongRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Set;

/**
 * Service MH06: tổng hợp sơ đồ 10 phòng, chi tiết phiên hát đang mở và thực thi
 * máy trạng thái phòng (Trống / Đang hát / Đang dọn / Bảo trì).
 */
@Service
public class SoDoPhongService {

    public static final String TRONG = "Trống";
    public static final String DANG_HAT = "Đang hát";
    public static final String DANG_DON = "Đang dọn";
    public static final String BAO_TRI = "Bảo trì";

    private static final Set<String> TRANG_THAI_HOP_LE = Set.of(TRONG, DANG_HAT, DANG_DON, BAO_TRI);
    private static final List<String> TRANG_THAI_LICH_SAP_TOI = List.of("Chờ xác nhận", "Đã xác nhận");
    private static final DateTimeFormatter GIO_FORMAT = DateTimeFormatter.ofPattern("HH:mm");
    private static final SecureRandom RANDOM = new SecureRandom();

    private final PhongHatRepository phongHatRepository;
    private final PhieuDatPhongRepository phieuDatPhongRepository;
    private final PhienPhongRepository phienPhongRepository;
    private final NhanVienRepository nhanVienRepository;
    private final NhatKyService nhatKyService;
    private final ThongBaoService thongBaoService;

    public SoDoPhongService(PhongHatRepository phongHatRepository,
                            PhieuDatPhongRepository phieuDatPhongRepository,
                            PhienPhongRepository phienPhongRepository,
                            NhanVienRepository nhanVienRepository,
                            NhatKyService nhatKyService,
                            ThongBaoService thongBaoService) {
        this.phongHatRepository = phongHatRepository;
        this.phieuDatPhongRepository = phieuDatPhongRepository;
        this.phienPhongRepository = phienPhongRepository;
        this.nhanVienRepository = nhanVienRepository;
        this.nhatKyService = nhatKyService;
        this.thongBaoService = thongBaoService;
    }

    @Transactional(readOnly = true)
    public SoDoPhongResponse laySoDo() {
        List<PhongHat> tatCaPhong = phongHatRepository.findAll(Sort.by(Sort.Direction.ASC, "maPhong"));
        List<PhongItem> items = tatCaPhong.stream().map(this::toPhongItem).toList();

        int soTrong = (int) items.stream().filter(p -> TRONG.equals(p.trangThai())).count();
        int soDangHat = (int) items.stream().filter(p -> DANG_HAT.equals(p.trangThai())).count();
        int soDangDon = (int) items.stream().filter(p -> DANG_DON.equals(p.trangThai())).count();
        int soBaoTri = (int) items.stream().filter(p -> BAO_TRI.equals(p.trangThai())).count();

        return new SoDoPhongResponse(
                items.size(), soTrong, soDangHat, soDangDon, soBaoTri,
                LocalDateTime.now(), items);
    }

    @Transactional
    public PhongItem capNhatTrangThai(String maPhong, UpdateRoomStatusRequest req, AuthResponse currentUser) {
        String trangThaiMoi = req.getTrangThaiMoi() == null ? "" : req.getTrangThaiMoi().trim();
        if (!TRANG_THAI_HOP_LE.contains(trangThaiMoi)) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Trạng thái phòng không hợp lệ. Chỉ chấp nhận: Trống, Đang hát, Đang dọn, Bảo trì.");
        }

        PhongHat phong = phongHatRepository.khoaTheoMaPhong(maPhong == null ? "" : maPhong.trim())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Không tìm thấy phòng: " + maPhong));

        String trangThaiCu = phong.getTrangThai();

        // Chặn đóng phòng khi chưa thanh toán (phiên Đang hát phải thanh toán ở MH09 trước)
        if (DANG_HAT.equals(trangThaiCu) && !DANG_HAT.equals(trangThaiMoi)) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Phòng " + phong.getMaPhong() + " đang có khách và chưa thanh toán. "
                            + "Vui lòng hoàn tất thanh toán trước khi chuyển trạng thái.");
        }

        // Chặn nhận khách vào phòng Bảo trì
        if (BAO_TRI.equals(trangThaiCu) && DANG_HAT.equals(trangThaiMoi)) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Phòng đang Bảo trì cần chuyển về Trống sau khi hoàn tất kiểm tra trước khi nhận khách.");
        }

        if (DANG_HAT.equals(trangThaiMoi) && !DANG_HAT.equals(trangThaiCu)) {
            moPhienHat(phong, req, currentUser);
        } else if (!trangThaiMoi.equals(trangThaiCu)) {
            phong.setTrangThai(trangThaiMoi);
            phong.setCapNhatLuc(LocalDateTime.now());
            phongHatRepository.save(phong);
        }

        nhatKyService.ghi(currentUser, "CAP_NHAT_TRANG_THAI_PHONG", "PHONGHAT", phong.getMaPhong(),
                "Chuyển trạng thái phòng " + phong.getMaPhong() + ": " + trangThaiCu + " -> " + trangThaiMoi);

        return toPhongItem(phong);
    }

    private void moPhienHat(PhongHat phong, UpdateRoomStatusRequest req, AuthResponse currentUser) {
        if (phienPhongRepository.findByPhongHat_MaPhongAndDangMoTrue(phong.getMaPhong()).isPresent()) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Phòng " + phong.getMaPhong() + " đang có phiên hát mở.");
        }

        PhieuDatPhong phieuDat = null;
        KhachHang khachHang = null;
        String tenKhach;
        String hangSnapshot;
        LocalTime gioVao;
        LocalTime gioRaDuKien;
        LocalDate ngayVao;
        java.math.BigDecimal tienCoc;

        if (req.getMaPhieuDat() != null && !req.getMaPhieuDat().isBlank()) {
            phieuDat = phieuDatPhongRepository.findById(req.getMaPhieuDat().trim())
                    .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST,
                            "Không tìm thấy phiếu đặt: " + req.getMaPhieuDat()));
            if (!phong.getMaPhong().equals(phieuDat.getPhongHat().getMaPhong())) {
                throw new ApiException(HttpStatus.BAD_REQUEST,
                        "Phiếu " + phieuDat.getMaPhieuDat() + " không thuộc phòng " + phong.getMaPhong() + ".");
            }
            if (!"Đã xác nhận".equals(phieuDat.getTrangThai())) {
                throw new ApiException(HttpStatus.BAD_REQUEST,
                        "Chỉ nhận khách từ phiếu đang ở trạng thái Đã xác nhận.");
            }
            khachHang = phieuDat.getKhachHang();
            tenKhach = khachHang != null ? khachHang.getHoTen() : req.getTenKhach();
            hangSnapshot = khachHang != null && khachHang.getHangThanhVien() != null
                    ? khachHang.getHangThanhVien().getTenHang() : null;
            LocalDateTime bayGio = LocalDateTime.now().withSecond(0).withNano(0);
            LocalDateTime somNhat = ThoiGianRangBuocUtil.gioNhanSomNhat(phieuDat);
            LocalDateTime muonNhat = ThoiGianRangBuocUtil.gioNhanMuonNhat(phieuDat);
            LocalDateTime mocVao;
            if (req.getGioVao() != null) {
                mocVao = ThoiGianRangBuocUtil.phanGiaiGioTrongKhoang(req.getGioVao(), somNhat, muonNhat);
                if (mocVao == null) {
                    LocalDateTime ganNhat = ThoiGianRangBuocUtil.mocGanNhat(req.getGioVao(), somNhat, muonNhat);
                    if (ganNhat != null && ganNhat.isBefore(somNhat)) {
                        throw new ApiException(HttpStatus.BAD_REQUEST,
                                "Chỉ được nhận phòng sớm tối đa 60 phút (từ "
                                        + ThoiGianRangBuocUtil.fmtNgayGio(somNhat)
                                        + "). Vui lòng tạo đơn mới nếu khách muốn bắt đầu sớm hơn.");
                    }
                    throw new ApiException(HttpStatus.BAD_REQUEST,
                            "Đã quá giờ nhận phòng của phiếu (kết thúc "
                                    + ThoiGianRangBuocUtil.fmtNgayGio(muonNhat)
                                    + "). Vui lòng tạo đơn mới.");
                }
            } else {
                mocVao = bayGio;
            }
            if (mocVao.isBefore(somNhat)) {
                throw new ApiException(HttpStatus.BAD_REQUEST,
                        "Chỉ được nhận phòng sớm tối đa 60 phút (từ "
                                + ThoiGianRangBuocUtil.fmtNgayGio(somNhat)
                                + "). Vui lòng tạo đơn mới nếu khách muốn bắt đầu sớm hơn.");
            }
            if (mocVao.isAfter(muonNhat)) {
                throw new ApiException(HttpStatus.BAD_REQUEST,
                        "Đã quá giờ nhận phòng của phiếu (kết thúc "
                                + ThoiGianRangBuocUtil.fmtNgayGio(muonNhat)
                                + "). Vui lòng tạo đơn mới.");
            }
            if (mocVao.isAfter(bayGio.plusMinutes(ThoiGianRangBuocUtil.SAI_SO_TUONG_LAI_PHUT))) {
                throw new ApiException(HttpStatus.BAD_REQUEST,
                        "Giờ bắt đầu hát không được ở tương lai. Vui lòng chọn giờ hiện tại hoặc trong khung cho phép.");
            }
            gioVao = mocVao.toLocalTime();
            ngayVao = mocVao.toLocalDate();
            gioRaDuKien = phieuDat.getGioKetThuc();
            tienCoc = phieuDat.getTienCoc() == null ? java.math.BigDecimal.ZERO : phieuDat.getTienCoc();
        } else {
            if (req.getTenKhach() == null || req.getTenKhach().isBlank()) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Vui lòng nhập tên khách vào hát.");
            }
            if (req.getGioVao() == null) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Vui lòng nhập giờ bắt đầu hát.");
            }
            tenKhach = req.getTenKhach().trim();
            hangSnapshot = "Thường";
            gioVao = req.getGioVao();
            ngayVao = LocalDate.now();
            gioRaDuKien = gioVao.plusHours(2);
            tienCoc = java.math.BigDecimal.ZERO;
        }

        PhienPhong phien = new PhienPhong();
        phien.setPhongHat(phong);
        phien.setPhieuDatPhong(phieuDat);
        phien.setKhachHang(khachHang);
        phien.setTenKhach(tenKhach);
        phien.setHangThanhVienSnapshot(hangSnapshot);
        phien.setMaPhienCode(sinhMaPhienCode(phong.getMaPhong()));
        phien.setNgayVao(ngayVao);
        phien.setGioVao(gioVao);
        phien.setGioRaDuKien(gioRaDuKien);
        phien.setTienCoc(tienCoc);
        phien.setDangMo(true);
        if (currentUser != null && currentUser.getMaNV() != null) {
            NhanVien nv = nhanVienRepository.findById(currentUser.getMaNV()).orElse(null);
            phien.setNhanVienMo(nv);
        }
        phienPhongRepository.save(phien);

        if (phieuDat != null) {
            phieuDat.setTrangThai("Đã nhận phòng");
            phieuDatPhongRepository.save(phieuDat);

            // Báo cho khách hàng: phiên đã mở kèm Mã phiên phòng và giờ vào
            KhachHang khachPhieu = phieuDat.getKhachHang();
            if (khachPhieu != null && khachPhieu.getMaKH() != null) {
                String gioVaoText = gioVao == null ? "--:--" : gioVao.format(GIO_FORMAT);
                thongBaoService.guiChoKhachHang(
                        khachPhieu.getMaKH(),
                        ThongBaoService.PHONG_DANG_HAT,
                        "Phòng " + phong.getMaPhong() + " (" + phong.getTenPhong() + ") đã bắt đầu hát. "
                                + "Mã phiên phòng của bạn: " + phien.getMaPhienCode()
                                + " • Giờ vào: " + gioVaoText + ".",
                        phien.getMaPhienCode());
            }
        }

        phong.setTrangThai(DANG_HAT);
        phong.setCapNhatLuc(LocalDateTime.now());
        phongHatRepository.save(phong);
    }

    /** Sinh mã phiên <MAPHONG>-<4_SO> duy nhất, VD P03-4821. */
    private String sinhMaPhienCode(String maPhong) {
        for (int i = 0; i < 100; i++) {
            int so = 1000 + RANDOM.nextInt(9000);
            String code = maPhong + "-" + so;
            if (!phienPhongRepository.existsByMaPhienCode(code)) {
                return code;
            }
        }
        throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Không sinh được mã phiên phòng duy nhất.");
    }

    private PhongItem toPhongItem(PhongHat phong) {
        PhienHienTai phienHienTai = phienPhongRepository
                .findByPhongHat_MaPhongAndDangMoTrue(phong.getMaPhong())
                .map(this::toPhienHienTai)
                .orElse(null);

        LocalDate homNay = LocalDate.now();
        List<LichDatSapToi> lichSapToi = phieuDatPhongRepository
                .findByPhongHat_MaPhongAndTrangThaiInOrderByNgayHatAscGioBatDauAsc(
                        phong.getMaPhong(), TRANG_THAI_LICH_SAP_TOI)
                .stream()
                .filter(p -> !p.getNgayHat().isBefore(homNay))
                .map(p -> new LichDatSapToi(
                        p.getMaPhieuDat(),
                        p.getKhachHang() == null ? null : p.getKhachHang().getHoTen(),
                        p.getKhachHang() == null ? null : p.getKhachHang().getSoDienThoai(),
                        p.getKhachHang() == null || p.getKhachHang().getHangThanhVien() == null
                                ? null : p.getKhachHang().getHangThanhVien().getTenHang(),
                        p.getNgayHat(),
                        p.getGioBatDau(),
                        p.getGioKetThuc(),
                        p.getTrangThai(),
                        p.getTienCoc()))
                .toList();

        return new PhongItem(
                phong.getMaPhong(),
                phong.getTenPhong(),
                phong.getLoaiPhong() == null ? null : phong.getLoaiPhong().getMaLoaiPhong(),
                phong.getLoaiPhong() == null ? null : phong.getLoaiPhong().getTenLoaiPhong(),
                phong.getSucChua() == null ? 0 : phong.getSucChua(),
                phong.getGiaTheoGio(),
                phong.getTrangThai(),
                phong.getCapNhatLuc(),
                phienHienTai,
                lichSapToi);
    }

    private PhienHienTai toPhienHienTai(PhienPhong phien) {
        return new PhienHienTai(
                phien.getMaPhienPhong(),
                phien.getMaPhienCode(),
                phien.getPhieuDatPhong() == null ? null : phien.getPhieuDatPhong().getMaPhieuDat(),
                phien.getKhachHang() == null ? null : phien.getKhachHang().getMaKH(),
                phien.getTenKhach(),
                phien.getHangThanhVienSnapshot(),
                phien.getGioVao() == null ? null : phien.getGioVao().format(GIO_FORMAT),
                phien.getGioRaDuKien() == null ? null : phien.getGioRaDuKien().format(GIO_FORMAT),
                ThoiGianRangBuocUtil.gioRaToiDa(phien) == null ? null
                        : ThoiGianRangBuocUtil.gioRaToiDa(phien).format(GIO_FORMAT),
                phien.getTienCoc());
    }
}
