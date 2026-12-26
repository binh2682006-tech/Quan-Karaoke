package com.anh10.karaoke.service;

import com.anh10.karaoke.dto.ApproveImportRequestDto;
import com.anh10.karaoke.dto.AuthResponse;
import com.anh10.karaoke.dto.CreateImportRequestDto;
import com.anh10.karaoke.dto.ImportSlipResponse;
import com.anh10.karaoke.entity.ChiTietPhieuNhap;
import com.anh10.karaoke.entity.DichVu;
import com.anh10.karaoke.entity.NhanVien;
import com.anh10.karaoke.entity.PhieuNhapHang;
import com.anh10.karaoke.exception.ApiException;
import com.anh10.karaoke.repository.ChiTietPhieuNhapRepository;
import com.anh10.karaoke.repository.MasterRepositories.DichVuRepository;
import com.anh10.karaoke.repository.NhanVienRepository;
import com.anh10.karaoke.repository.PhieuNhapHangRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class NhapKhoWorkflowService {

    public static final String CHO_DUYET = "Chờ duyệt";
    public static final String DA_NHAP_KHO = "Đã nhập kho";
    public static final String TU_CHOI_DUYET = "Từ chối duyệt";
    public static final String TU_CHOI_NHAN = "Từ chối nhận";

    private final PhieuNhapHangRepository phieuNhapHangRepository;
    private final ChiTietPhieuNhapRepository chiTietPhieuNhapRepository;
    private final DichVuRepository dichVuRepository;
    private final NhanVienRepository nhanVienRepository;
    private final ThamSoService thamSoService;
    private final ThongBaoService thongBaoService;
    private final NhatKyService nhatKyService;

    public NhapKhoWorkflowService(PhieuNhapHangRepository phieuNhapHangRepository,
                                  ChiTietPhieuNhapRepository chiTietPhieuNhapRepository,
                                  DichVuRepository dichVuRepository,
                                  NhanVienRepository nhanVienRepository,
                                  ThamSoService thamSoService,
                                  ThongBaoService thongBaoService,
                                  NhatKyService nhatKyService) {
        this.phieuNhapHangRepository = phieuNhapHangRepository;
        this.chiTietPhieuNhapRepository = chiTietPhieuNhapRepository;
        this.dichVuRepository = dichVuRepository;
        this.nhanVienRepository = nhanVienRepository;
        this.thamSoService = thamSoService;
        this.thongBaoService = thongBaoService;
        this.nhatKyService = nhatKyService;
    }

    /** Bước 1 — Nhân viên lập phiếu yêu cầu nhập kho (Chờ duyệt — CHƯA cộng tồn kho). */
    @Transactional
    public ImportSlipResponse nhanVienLapYeuCau(CreateImportRequestDto req, AuthResponse currentUser) {
        NhanVien nvLap = nhanVienRepository.findById(currentUser.getMaNV())
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Không tìm thấy hồ sơ nhân viên."));

        boolean tuChoiTaiKho = Boolean.TRUE.equals(req.getTuChoiNhanTaiKho());
        String maPhieu = sinhMaPhieuNhap();

        PhieuNhapHang pn = new PhieuNhapHang();
        pn.setMaPhieuNhap(maPhieu);
        pn.setNgayLap(LocalDateTime.now());
        pn.setNhaCungCapTen(req.getNhaCungCap().trim());
        String maDonGiao = (req.getMaDonGiaoHang() == null || req.getMaDonGiaoHang().isBlank())
                ? "DG-" + LocalDateTime.now().toLocalDate().toString().replace("-", "") + "-" + maPhieu.replace("NH-", "")
                : req.getMaDonGiaoHang().trim();
        pn.setMaDonGiaoHang(maDonGiao);
        pn.setNguoiGiao(req.getNguoiGiao() != null ? req.getNguoiGiao().trim() : null);
        pn.setDoiChieu(req.getDoiChieu() != null && !req.getDoiChieu().isBlank() ? req.getDoiChieu().trim() : "Khớp");
        pn.setTrangThai(tuChoiTaiKho ? TU_CHOI_NHAN : CHO_DUYET);
        pn.setGhiChu(req.getGhiChu() != null ? req.getGhiChu().trim() : null);
        pn.setNhanVienLap(nvLap);

        BigDecimal tongTien = BigDecimal.ZERO;
        List<ChiTietPhieuNhap> chiTiets = new ArrayList<>();
        for (CreateImportRequestDto.ItemDto item : req.getItems()) {
            if (item.getSoLuong() == null || item.getSoLuong() <= 0) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Số lượng nhập phải lớn hơn 0 (RB16).");
            }
            if (item.getDonGiaNhap() == null || item.getDonGiaNhap().compareTo(BigDecimal.ZERO) <= 0) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Đơn giá nhập phải lớn hơn 0 (RB17).");
            }
            DichVu dv = dichVuRepository.findById(item.getMaDichVu())
                    .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,
                            "Không tìm thấy dịch vụ: " + item.getMaDichVu()));
            BigDecimal thanhTien = item.getDonGiaNhap().multiply(BigDecimal.valueOf(item.getSoLuong()));
            tongTien = tongTien.add(thanhTien);

            ChiTietPhieuNhap ct = new ChiTietPhieuNhap();
            ct.setPhieuNhapHang(pn);
            ct.setDichVu(dv);
            ct.setSoLuong(item.getSoLuong());
            ct.setDonGiaNhap(item.getDonGiaNhap());
            ct.setChenhLech(item.getChenhLech());
            ct.setThanhTien(thanhTien);
            chiTiets.add(ct);
        }

        pn.setTongTienNhap(tuChoiTaiKho ? BigDecimal.ZERO : tongTien);
        phieuNhapHangRepository.save(pn);
        chiTietPhieuNhapRepository.saveAll(chiTiets);

        if (!tuChoiTaiKho) {
            thongBaoService.guiChoVaiTro(
                    "QUAN_LY",
                    ThongBaoService.YC_NHAP_KHO,
                    "Nhân viên " + nvLap.getHoTen() + " vừa lập phiếu yêu cầu nhập kho " + maPhieu
                            + " từ " + pn.getNhaCungCapTen() + " (chờ duyệt).",
                    maPhieu
            );
        }
        nhatKyService.ghi(currentUser, tuChoiTaiKho ? "TU_CHOI_NHAN_HANG" : "LAP_YC_NHAP_KHO",
                "PHIEUNHAPHANG", maPhieu,
                "Nhà cung cấp: " + pn.getNhaCungCapTen() + " | Tổng tiền: " + pn.getTongTienNhap());

        return toResponse(pn, chiTiets);
    }

    /** Bước 2 — Quản lý thẩm định phê duyệt (cộng tồn kho ngay) hoặc từ chối (bắt buộc nhập lý do). */
    @Transactional
    public ImportSlipResponse quanLyQuyetDinhPhieu(String maPhieu, ApproveImportRequestDto req, AuthResponse currentUser) {
        PhieuNhapHang pn = phieuNhapHangRepository.findById(maPhieu)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,
                        "Không tìm thấy phiếu nhập hàng: " + maPhieu));

        if (!CHO_DUYET.equals(pn.getTrangThai())) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Phiếu " + maPhieu + " đã được xử lý trước đó (" + pn.getTrangThai() + ").");
        }

        NhanVien ql = nhanVienRepository.findById(currentUser.getMaNV())
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Không tìm thấy hồ sơ quản lý."));

        boolean pheDuyet = Boolean.TRUE.equals(req.getPheDuyet());
        String lyDo = req.getLyDoPhanHoi() != null ? req.getLyDoPhanHoi().trim() : "";
        if (!pheDuyet && lyDo.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Bắt buộc nhập lý do khi từ chối phiếu nhập hàng.");
        }

        List<ChiTietPhieuNhap> chiTiets = chiTietPhieuNhapRepository
                .findByPhieuNhapHang_MaPhieuNhapOrderByMaChiTietNhapAsc(maPhieu);

        pn.setQuanLyDuyet(ql);
        pn.setThoiGianDuyet(LocalDateTime.now());
        pn.setLyDoPhanHoi(lyDo.isEmpty() ? "Đã kiểm tra chứng từ và phê duyệt nhập kho." : lyDo);

        if (pheDuyet) {
            for (ChiTietPhieuNhap ct : chiTiets) {
                DichVu dv = dichVuRepository.khoaTheoMaDichVu(ct.getDichVu().getMaDichVu())
                        .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,
                                "Không tìm thấy dịch vụ: " + ct.getDichVu().getMaDichVu()));
                dv.setSoLuongTon(dv.getSoLuongTon() + ct.getSoLuong());
                dichVuRepository.save(dv);
                ct.setDichVu(dv);
            }
            pn.setTrangThai(DA_NHAP_KHO);
        } else {
            pn.setTrangThai(TU_CHOI_DUYET);
        }
        phieuNhapHangRepository.save(pn);

        thongBaoService.guiChoVaiTro(
                "NHAN_VIEN",
                ThongBaoService.KQ_NHAP_KHO,
                "Quản lý " + ql.getHoTen() + (pheDuyet ? " đã PHÊ DUYỆT " : " đã TỪ CHỐI ")
                        + "phiếu nhập " + maPhieu + (pheDuyet ? " (đã cộng tồn kho)." : " — Lý do: " + lyDo),
                maPhieu
        );
        nhatKyService.ghi(currentUser, pheDuyet ? "PHE_DUYET_NHAP_KHO" : "TU_CHOI_NHAP_KHO",
                "PHIEUNHAPHANG", maPhieu, pn.getLyDoPhanHoi());

        return toResponse(pn, chiTiets);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> layTongQuanNhanVien() {
        int nguongTonThap = thamSoService.getInt("TS10");
        List<ImportSlipResponse> dsPhieu = layDanhSachTatCa();
        List<Map<String, Object>> dsDichVu = dichVuRepository.findAll().stream()
                .map(dv -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("maDichVu", dv.getMaDichVu());
                    m.put("tenDichVu", dv.getTenDichVu());
                    m.put("nhomDV", dv.getNhomDichVu() != null ? dv.getNhomDichVu().getTenNhomDV() : "");
                    m.put("donGiaBan", dv.getDonGiaBan());
                    m.put("soLuongTon", dv.getSoLuongTon());
                    m.put("trangThai", dv.getTrangThai());
                    m.put("sapHet", dv.getSoLuongTon() <= nguongTonThap);
                    return m;
                }).toList();

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("nguongTonThap", nguongTonThap);
        res.put("phieuChoDuyetCount", dsPhieu.stream().filter(p -> CHO_DUYET.equals(p.trangThai())).count());
        res.put("danhSachPhieu", dsPhieu);
        res.put("danhSachDichVu", dsDichVu);
        return res;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> layTongQuanQuanLy() {
        int nguongTonThap = thamSoService.getInt("TS10");
        List<ImportSlipResponse> dsPhieu = layDanhSachTatCa();
        long choDuyet = dsPhieu.stream().filter(p -> CHO_DUYET.equals(p.trangThai())).count();
        long daDuyet = dsPhieu.stream().filter(p -> DA_NHAP_KHO.equals(p.trangThai())).count();
        long matHangCanhBao = dichVuRepository.findAll().stream()
                .filter(dv -> dv.getSoLuongTon() <= nguongTonThap).count();

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("nguongTonThap", nguongTonThap);
        res.put("phieuChoDuyetCount", choDuyet);
        res.put("phieuDaDuyetCount", daDuyet);
        res.put("matHangCanhBaoCount", matHangCanhBao);
        res.put("phieuChoDuyet", dsPhieu.stream().filter(p -> CHO_DUYET.equals(p.trangThai())).toList());
        res.put("lichSuPhieu", dsPhieu.stream().filter(p -> !CHO_DUYET.equals(p.trangThai())).toList());
        return res;
    }

    private List<ImportSlipResponse> layDanhSachTatCa() {
        return phieuNhapHangRepository.findAllByOrderByNgayLapDescMaPhieuNhapDesc().stream()
                .map(pn -> toResponse(pn, chiTietPhieuNhapRepository
                        .findByPhieuNhapHang_MaPhieuNhapOrderByMaChiTietNhapAsc(pn.getMaPhieuNhap())))
                .toList();
    }

    private ImportSlipResponse toResponse(PhieuNhapHang pn, List<ChiTietPhieuNhap> chiTiets) {
        List<ImportSlipResponse.ItemResponse> items = chiTiets.stream().map(ct -> {
            int tonHienTai = ct.getDichVu().getSoLuongTon();
            return new ImportSlipResponse.ItemResponse(
                    ct.getMaChiTietNhap(),
                    ct.getDichVu().getMaDichVu(),
                    ct.getDichVu().getTenDichVu(),
                    tonHienTai,
                    ct.getSoLuong(),
                    tonHienTai + ct.getSoLuong(),
                    ct.getDonGiaNhap(),
                    ct.getChenhLech(),
                    ct.getThanhTien()
            );
        }).toList();

        return new ImportSlipResponse(
                pn.getMaPhieuNhap(),
                pn.getNgayLap(),
                pn.getNhaCungCapTen(),
                pn.getMaDonGiaoHang(),
                pn.getNguoiGiao(),
                pn.getDoiChieu(),
                pn.getTrangThai(),
                pn.getGhiChu(),
                pn.getTongTienNhap(),
                pn.getThoiGianDuyet(),
                pn.getLyDoPhanHoi(),
                pn.getNhanVienLap() != null ? pn.getNhanVienLap().getMaNV() : null,
                pn.getNhanVienLap() != null ? pn.getNhanVienLap().getHoTen() : null,
                pn.getQuanLyDuyet() != null ? pn.getQuanLyDuyet().getMaNV() : null,
                pn.getQuanLyDuyet() != null ? pn.getQuanLyDuyet().getHoTen() : null,
                items
        );
    }

    private String sinhMaPhieuNhap() {
        List<PhieuNhapHang> list = phieuNhapHangRepository.timTheoPrefixMoiNhat("NH-");
        int next = 1;
        for (PhieuNhapHang p : list) {
            try {
                int num = Integer.parseInt(p.getMaPhieuNhap().substring(3));
                if (num >= next) {
                    next = num + 1;
                }
            } catch (Exception ignored) {
            }
        }
        return String.format("NH-%04d", next);
    }
}
