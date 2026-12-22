package com.anh10.karaoke.service;

import com.anh10.karaoke.dto.AuthResponse;
import com.anh10.karaoke.dto.CustomerServiceOrderRequest;
import com.anh10.karaoke.dto.ServiceOrderResponse;
import com.anh10.karaoke.dto.StaffServiceOrderOverviewResponse;
import com.anh10.karaoke.dto.StaffServiceOrderRequest;
import com.anh10.karaoke.dto.StaffServiceOrderOverviewResponse.ActiveRoom;
import com.anh10.karaoke.dto.StaffServiceOrderOverviewResponse.MenuItem;
import com.anh10.karaoke.dto.StockCheckResponse;
import com.anh10.karaoke.dto.StockCheckResponse.Line;
import com.anh10.karaoke.entity.ChiTietGoiDichVu;
import com.anh10.karaoke.entity.DichVu;
import com.anh10.karaoke.entity.NhanVien;
import com.anh10.karaoke.entity.PhienPhong;
import com.anh10.karaoke.entity.PhieuGoiDichVu;
import com.anh10.karaoke.entity.PhongHat;
import com.anh10.karaoke.entity.TaiKhoan;
import com.anh10.karaoke.exception.ApiException;
import com.anh10.karaoke.repository.ChiTietGoiDichVuRepository;
import com.anh10.karaoke.repository.MasterRepositories.DichVuRepository;
import com.anh10.karaoke.repository.MasterRepositories.PhongHatRepository;
import com.anh10.karaoke.repository.NhanVienRepository;
import com.anh10.karaoke.repository.PhienPhongRepository;
import com.anh10.karaoke.repository.PhieuGoiDichVuRepository;
import com.anh10.karaoke.repository.TaiKhoanRepository;
import com.anh10.karaoke.service.TonKhoValidatorService.MonHopLe;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Service MH08 dành riêng cho Nhân viên: duyệt / từ chối đơn gọi món online,
 * lập phiếu gọi món trực tiếp cho phòng đang hát và trừ tồn kho có khóa bi quan (RB09, RB10, RB11).
 */
@Service
public class NhanVienDichVuService {

    public static final String KENH_TAI_PHONG = "Tại phòng";
    public static final String TRANG_THAI_CHO_XAC_NHAN = "Chờ xác nhận";
    public static final String TRANG_THAI_DA_GIAO = "Đã giao";
    public static final String TRANG_THAI_DA_HUY = "Đã hủy";
    public static final String TRANG_THAI_PHONG_DANG_HAT = "Đang hát";
    public static final String TRANG_THAI_DANG_BAN = "Đang bán";

    private static final int MA_PHIEU_GOI_MAX = 9999;

    private final PhieuGoiDichVuRepository phieuGoiDichVuRepository;
    private final ChiTietGoiDichVuRepository chiTietGoiDichVuRepository;
    private final DichVuRepository dichVuRepository;
    private final PhongHatRepository phongHatRepository;
    private final PhienPhongRepository phienPhongRepository;
    private final NhanVienRepository nhanVienRepository;
    private final TaiKhoanRepository taiKhoanRepository;
    private final NhatKyService nhatKyService;
    private final ThongBaoService thongBaoService;
    private final ThamSoService thamSoService;
    private final TonKhoValidatorService tonKhoValidatorService;
    private final ServiceOrderMapper serviceOrderMapper;

    public NhanVienDichVuService(PhieuGoiDichVuRepository phieuGoiDichVuRepository,
                                 ChiTietGoiDichVuRepository chiTietGoiDichVuRepository,
                                 DichVuRepository dichVuRepository,
                                 PhongHatRepository phongHatRepository,
                                 PhienPhongRepository phienPhongRepository,
                                 NhanVienRepository nhanVienRepository,
                                 TaiKhoanRepository taiKhoanRepository,
                                 NhatKyService nhatKyService,
                                 ThongBaoService thongBaoService,
                                 ThamSoService thamSoService,
                                 TonKhoValidatorService tonKhoValidatorService,
                                 ServiceOrderMapper serviceOrderMapper) {
        this.phieuGoiDichVuRepository = phieuGoiDichVuRepository;
        this.chiTietGoiDichVuRepository = chiTietGoiDichVuRepository;
        this.dichVuRepository = dichVuRepository;
        this.phongHatRepository = phongHatRepository;
        this.phienPhongRepository = phienPhongRepository;
        this.nhanVienRepository = nhanVienRepository;
        this.taiKhoanRepository = taiKhoanRepository;
        this.nhatKyService = nhatKyService;
        this.thongBaoService = thongBaoService;
        this.thamSoService = thamSoService;
        this.tonKhoValidatorService = tonKhoValidatorService;
        this.serviceOrderMapper = serviceOrderMapper;
    }

    /** Dữ liệu tổng quan MH08: đơn chờ xác nhận, thực đơn + cảnh báo tồn theo TS10, phòng đang hát, lịch sử. */
    @Transactional(readOnly = true)
    public StaffServiceOrderOverviewResponse layTongQuan() {
        int nguongTonThap = thamSoService.getInt("TS10");

        List<ServiceOrderResponse> donChoXacNhan = phieuGoiDichVuRepository
                .findByTrangThaiOrderByThoiGianGoiDesc(TRANG_THAI_CHO_XAC_NHAN)
                .stream()
                .map(serviceOrderMapper::toDto)
                .toList();

        List<MenuItem> thucDon = dichVuRepository.findAll(Sort.by(Sort.Direction.ASC, "maDichVu"))
                .stream()
                .map(dv -> toMenuItem(dv, nguongTonThap))
                .toList();

        List<ActiveRoom> phongDangHat = phienPhongRepository.findByDangMoTrue()
                .stream()
                .filter(p -> p.getPhongHat() != null)
                .sorted(Comparator.comparing(p -> p.getPhongHat().getMaPhong()))
                .map(p -> new ActiveRoom(
                        p.getPhongHat().getMaPhong(),
                        p.getPhongHat().getTenPhong(),
                        p.getMaPhienCode(),
                        p.getTenKhach(),
                        p.getGioVao(),
                        p.getGioRaDuKien()))
                .toList();

        List<ServiceOrderResponse> lichSu = phieuGoiDichVuRepository
                .findAll(Sort.by(Sort.Order.desc("thoiGianGoi"), Sort.Order.desc("maPhieuGoi")))
                .stream()
                .map(serviceOrderMapper::toDto)
                .toList();

        return new StaffServiceOrderOverviewResponse(donChoXacNhan, thucDon, phongDangHat, lichSu, nguongTonThap);
    }

    /** Kiểm tra tồn kho giỏ dịch vụ trước khi lập phiếu (không trừ kho). */
    @Transactional(readOnly = true)
    public StockCheckResponse kiemTraTon(StaffServiceOrderRequest req) {
        List<CustomerServiceOrderRequest.Item> items = chuyenDoiItems(req == null ? null : req.getItems());
        List<String> loi = tonKhoValidatorService.kiemTraTonKho(items);

        Map<String, Integer> gop = new LinkedHashMap<>();
        if (items != null) {
            for (CustomerServiceOrderRequest.Item it : items) {
                if (it == null || it.getMaDichVu() == null || it.getMaDichVu().isBlank()
                        || it.getSoLuong() == null || it.getSoLuong() <= 0) {
                    continue;
                }
                gop.merge(it.getMaDichVu().trim(), it.getSoLuong(), Integer::sum);
            }
        }

        List<Line> chiTiet = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : gop.entrySet()) {
            String ma = entry.getKey();
            int yeuCau = entry.getValue();
            DichVu dv = dichVuRepository.findById(ma).orElse(null);
            if (dv == null) {
                chiTiet.add(new Line(ma, ma, yeuCau, 0, false, "Không tồn tại"));
                continue;
            }
            int ton = dv.getSoLuongTon() == null ? 0 : dv.getSoLuongTon();
            boolean dangBan = TRANG_THAI_DANG_BAN.equals(dv.getTrangThai());
            boolean duTon = dangBan && yeuCau <= ton;
            String thongBao;
            if (!dangBan) {
                thongBao = "Ngừng bán";
            } else if (duTon) {
                thongBao = "Đủ tồn";
            } else {
                thongBao = "Cần " + yeuCau + ", còn " + ton;
            }
            chiTiet.add(new Line(ma, dv.getTenDichVu(), yeuCau, ton, duTon, thongBao));
        }

        return new StockCheckResponse(loi.isEmpty(), loi, chiTiet);
    }

    /** Duyệt đơn online: khóa dòng DICHVU, kiểm tra RB11, trừ kho và chuyển Đã giao. */
    @Transactional
    public ServiceOrderResponse xacNhanDonOnline(String maPhieu, AuthResponse currentUser) {
        NhanVien nv = requireNhanVien(currentUser);
        PhieuGoiDichVu phieu = timPhieu(maPhieu);
        if (!TRANG_THAI_CHO_XAC_NHAN.equals(phieu.getTrangThai())) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Đơn " + phieu.getMaPhieuGoi() + " không còn ở trạng thái Chờ xác nhận.");
        }

        List<ChiTietGoiDichVu> chiTiets = chiTietGoiDichVuRepository
                .findByPhieuGoiDichVu_MaPhieuGoi(phieu.getMaPhieuGoi());
        if (chiTiets.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Đơn " + phieu.getMaPhieuGoi() + " không có món nào để giao.");
        }

        Map<String, Integer> gop = new LinkedHashMap<>();
        for (ChiTietGoiDichVu ct : chiTiets) {
            String maDichVu = ct.getDichVu().getMaDichVu();
            int soLuong = ct.getSoLuong() == null ? 0 : ct.getSoLuong();
            gop.merge(maDichVu, soLuong, Integer::sum);
        }
        List<CustomerServiceOrderRequest.Item> items = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : gop.entrySet()) {
            CustomerServiceOrderRequest.Item it = new CustomerServiceOrderRequest.Item();
            it.setMaDichVu(entry.getKey());
            it.setSoLuong(entry.getValue());
            items.add(it);
        }

        truKhoTheoYeuCau(items);

        phieu.setTrangThai(TRANG_THAI_DA_GIAO);
        phieu.setNhanVienXacNhan(nv);
        phieu = phieuGoiDichVuRepository.save(phieu);

        // Giảm badge đơn chờ duyệt bên Nhân viên
        thongBaoService.danhDauDaDocTheoThamChieu(ThongBaoService.GOI_MON_MOI, phieu.getMaPhieuGoi());

        nhatKyService.ghi(currentUser, "XAC_NHAN_GOI_DICH_VU", "PHIEUGOIDICHVU", phieu.getMaPhieuGoi(),
                "Nhân viên " + nv.getMaNV() + " xác nhận & giao đơn " + phieu.getMaPhieuGoi()
                        + " cho phòng " + maPhongCua(phieu) + " và trừ kho.");

        guiThongBaoKhach(phieu, "Đơn dịch vụ " + phieu.getMaPhieuGoi() + " (phòng " + maPhongCua(phieu)
                + ") đã được xác nhận và giao lên phòng.");

        return serviceOrderMapper.toDto(phieu);
    }

    /** Từ chối đơn online: chuyển Đã hủy, không trừ kho, báo cho khách. */
    @Transactional
    public ServiceOrderResponse tuChoiDonOnline(String maPhieu, String lyDo, AuthResponse currentUser) {
        NhanVien nv = requireNhanVien(currentUser);
        PhieuGoiDichVu phieu = timPhieu(maPhieu);
        if (!TRANG_THAI_CHO_XAC_NHAN.equals(phieu.getTrangThai())) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Đơn " + phieu.getMaPhieuGoi() + " không còn ở trạng thái Chờ xác nhận.");
        }

        String lyDoTuChoi = (lyDo == null || lyDo.isBlank())
                ? "Nhân viên từ chối đơn" : lyDo.trim();
        phieu.setTrangThai(TRANG_THAI_DA_HUY);
        phieu.setNhanVienXacNhan(nv);
        String ghiChuMoi = "Từ chối bởi NV " + nv.getMaNV() + ": " + lyDoTuChoi;
        String ghiChuCu = phieu.getGhiChu();
        String gop = (ghiChuCu == null || ghiChuCu.isBlank()) ? ghiChuMoi : ghiChuCu + " | " + ghiChuMoi;
        phieu.setGhiChu(gop.length() > 255 ? gop.substring(0, 255) : gop);
        phieu = phieuGoiDichVuRepository.save(phieu);

        thongBaoService.danhDauDaDocTheoThamChieu(ThongBaoService.GOI_MON_MOI, phieu.getMaPhieuGoi());

        nhatKyService.ghi(currentUser, "TU_CHOI_GOI_DICH_VU", "PHIEUGOIDICHVU", phieu.getMaPhieuGoi(),
                "Nhân viên " + nv.getMaNV() + " từ chối đơn " + phieu.getMaPhieuGoi()
                        + " của phòng " + maPhongCua(phieu) + ": " + lyDoTuChoi);

        guiThongBaoKhach(phieu, "Đơn dịch vụ " + phieu.getMaPhieuGoi() + " (phòng " + maPhongCua(phieu)
                + ") đã bị từ chối: " + lyDoTuChoi);

        return serviceOrderMapper.toDto(phieu);
    }

    /** Nhân viên lập phiếu gọi món trực tiếp cho phòng đang hát: trừ kho ngay, lưu Đã giao. */
    @Transactional
    public ServiceOrderResponse lapPhieuTrucTiep(StaffServiceOrderRequest req, AuthResponse currentUser) {
        NhanVien nv = requireNhanVien(currentUser);
        String maPhong = req.getMaPhong() == null ? "" : req.getMaPhong().trim();
        if (maPhong.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Vui lòng chọn phòng đang hát.");
        }

        PhongHat phong = phongHatRepository.khoaTheoMaPhong(maPhong)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,
                        "Không tìm thấy phòng: " + maPhong));
        if (!TRANG_THAI_PHONG_DANG_HAT.equals(phong.getTrangThai())) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Phòng " + maPhong + " đang ở trạng thái " + phong.getTrangThai()
                            + ". Chỉ lập phiếu gọi dịch vụ cho phòng đang hát.");
        }
        PhienPhong phien = phienPhongRepository
                .findByPhongHat_MaPhongAndDangMoTrue(phong.getMaPhong())
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST,
                        "Phòng " + maPhong + " chưa có phiên hát đang mở."));

        List<CustomerServiceOrderRequest.Item> items = chuyenDoiItems(req.getItems());
        List<MonHopLe> monList = truKhoTheoYeuCau(items);

        PhieuGoiDichVu phieu = new PhieuGoiDichVu();
        phieu.setMaPhieuGoi(sinhMaPhieuGoi());
        phieu.setKenhGoi(KENH_TAI_PHONG);
        phieu.setThoiGianGoi(LocalDateTime.now());
        phieu.setTrangThai(TRANG_THAI_DA_GIAO);
        phieu.setNguoiGhi(nv.getHoTen());
        phieu.setGhiChu(null);
        phieu.setPhongHat(phong);
        phieu.setPhienPhong(phien);
        phieu.setKhachHang(phien.getKhachHang());
        phieu.setNhanVienXacNhan(nv);
        phieu = phieuGoiDichVuRepository.save(phieu);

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
        }

        nhatKyService.ghi(currentUser, "LAP_PHIEU_GOI_DICH_VU", "PHIEUGOIDICHVU", phieu.getMaPhieuGoi(),
                "Nhân viên " + nv.getMaNV() + " lập phiếu gọi dịch vụ trực tiếp " + phieu.getMaPhieuGoi()
                        + " cho phòng " + phong.getMaPhong() + " (mã phiên " + phien.getMaPhienCode() + ").");

        return serviceOrderMapper.toDto(phieu);
    }

    /**
     * Khóa bi quan từng dòng DICHVU theo thứ tự mã, kiểm tra lại RB11 và trừ tồn kho.
     * Nếu có món không đủ tồn / ngừng bán thì không trừ bất kỳ món nào và ném 400 kèm chi tiết.
     */
    private List<MonHopLe> truKhoTheoYeuCau(List<CustomerServiceOrderRequest.Item> items) {
        List<MonHopLe> monList = tonKhoValidatorService.xacThucTonKho(items);
        List<MonHopLe> sapXep = new ArrayList<>(monList);
        sapXep.sort(Comparator.comparing(m -> m.dichVu().getMaDichVu()));

        List<String> loi = new ArrayList<>();
        Map<String, DichVu> daKhoa = new LinkedHashMap<>();
        for (MonHopLe mon : sapXep) {
            String maDichVu = mon.dichVu().getMaDichVu();
            DichVu dv = dichVuRepository.khoaTheoMaDichVu(maDichVu)
                    .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,
                            "Không tìm thấy dịch vụ: " + maDichVu));
            int ton = dv.getSoLuongTon() == null ? 0 : dv.getSoLuongTon();
            if (!TRANG_THAI_DANG_BAN.equals(dv.getTrangThai())) {
                loi.add("Món " + dv.getTenDichVu() + " đã ngừng bán.");
            } else if (mon.soLuong() > ton) {
                loi.add("Món " + dv.getTenDichVu() + " cần " + mon.soLuong() + ", còn " + ton + ".");
            }
            daKhoa.put(maDichVu, dv);
        }
        if (!loi.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Không đủ tồn kho để giao: " + String.join(" ", loi));
        }

        for (MonHopLe mon : sapXep) {
            DichVu dv = daKhoa.get(mon.dichVu().getMaDichVu());
            int ton = dv.getSoLuongTon() == null ? 0 : dv.getSoLuongTon();
            dv.setSoLuongTon(ton - mon.soLuong());
            dichVuRepository.save(dv);
        }
        return monList;
    }

    private MenuItem toMenuItem(DichVu dv, int nguongTonThap) {
        int ton = dv.getSoLuongTon() == null ? 0 : dv.getSoLuongTon();
        String maCanhBao = null;
        String nhanCanhBao = null;
        if (ton == 0) {
            maCanhBao = "HET_HANG";
            nhanCanhBao = "Hết hàng (0)";
        } else if (ton <= nguongTonThap) {
            maCanhBao = "SAP_HET";
            nhanCanhBao = "Sắp hết (≤ " + nguongTonThap + ")";
        }
        return new MenuItem(
                dv.getMaDichVu(),
                dv.getTenDichVu(),
                dv.getNhomDichVu() == null ? null : dv.getNhomDichVu().getMaNhomDV(),
                dv.getNhomDichVu() == null ? null : dv.getNhomDichVu().getTenNhomDV(),
                dv.getDonGiaBan(),
                ton,
                dv.getTrangThai(),
                maCanhBao,
                nhanCanhBao);
    }

    private List<CustomerServiceOrderRequest.Item> chuyenDoiItems(List<StaffServiceOrderRequest.Item> items) {
        List<CustomerServiceOrderRequest.Item> kq = new ArrayList<>();
        if (items == null) {
            return kq;
        }
        for (StaffServiceOrderRequest.Item it : items) {
            if (it == null) {
                kq.add(null);
                continue;
            }
            CustomerServiceOrderRequest.Item c = new CustomerServiceOrderRequest.Item();
            c.setMaDichVu(it.getMaDichVu());
            c.setSoLuong(it.getSoLuong());
            kq.add(c);
        }
        return kq;
    }

    private NhanVien requireNhanVien(AuthResponse currentUser) {
        if (currentUser == null || currentUser.getMaNV() == null || currentUser.getMaNV().isBlank()) {
            throw new ApiException(HttpStatus.FORBIDDEN,
                    "Chỉ tài khoản Nhân viên được thao tác phiếu gọi dịch vụ.");
        }
        return nhanVienRepository.findById(currentUser.getMaNV())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,
                        "Không tìm thấy hồ sơ nhân viên: " + currentUser.getMaNV()));
    }

    private PhieuGoiDichVu timPhieu(String maPhieu) {
        if (maPhieu == null || maPhieu.isBlank()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Thiếu mã phiếu gọi dịch vụ.");
        }
        return phieuGoiDichVuRepository.findById(maPhieu.trim())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,
                        "Không tìm thấy phiếu gọi dịch vụ: " + maPhieu));
    }

    private String maPhongCua(PhieuGoiDichVu phieu) {
        return phieu.getPhongHat() == null ? "?" : phieu.getPhongHat().getMaPhong();
    }

    private void guiThongBaoKhach(PhieuGoiDichVu phieu, String noiDung) {
        String maKH = null;
        if (phieu.getKhachHang() != null) {
            maKH = phieu.getKhachHang().getMaKH();
        } else if (phieu.getPhienPhong() != null && phieu.getPhienPhong().getKhachHang() != null) {
            maKH = phieu.getPhienPhong().getKhachHang().getMaKH();
        }
        if (maKH == null) {
            return;
        }
        TaiKhoan tk = taiKhoanRepository.findByKhachHang_MaKH(maKH).orElse(null);
        if (tk == null) {
            return;
        }
        thongBaoService.guiChoTaiKhoan(tk.getMaTaiKhoan(), ThongBaoService.KQ_GOI_DICH_VU,
                noiDung, phieu.getMaPhieuGoi());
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
