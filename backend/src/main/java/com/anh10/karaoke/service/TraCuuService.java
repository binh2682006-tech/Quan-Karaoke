package com.anh10.karaoke.service;

import com.anh10.karaoke.dto.PublicCatalogResponse;
import com.anh10.karaoke.dto.PublicCatalogResponse.BangGiaDto;
import com.anh10.karaoke.dto.PublicCatalogResponse.MonDto;
import com.anh10.karaoke.dto.PublicCatalogResponse.PhongDto;
import com.anh10.karaoke.dto.PublicCatalogResponse.ThongKeNhanh;
import com.anh10.karaoke.entity.DichVu;
import com.anh10.karaoke.entity.KhungGio;
import com.anh10.karaoke.entity.LoaiPhong;
import com.anh10.karaoke.entity.PhongHat;
import com.anh10.karaoke.exception.ApiException;
import com.anh10.karaoke.repository.MasterRepositories.DichVuRepository;
import com.anh10.karaoke.repository.MasterRepositories.KhungGioRepository;
import com.anh10.karaoke.repository.MasterRepositories.LoaiPhongRepository;
import com.anh10.karaoke.repository.MasterRepositories.PhongHatRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Service tổng hợp dữ liệu tra cứu công khai MH01 từ PHONGHAT, LOAIPHONG, KHUNGGIO & DICHVU.
 */
@Service
public class TraCuuService {

    public static final String TRANG_THAI_DANG_BAN = "Đang bán";
    public static final String TRANG_THAI_TRONG = "Trống";
    public static final String TRANG_THAI_DANG_HAT = "Đang hát";

    private final PhongHatRepository phongHatRepository;
    private final LoaiPhongRepository loaiPhongRepository;
    private final KhungGioRepository khungGioRepository;
    private final DichVuRepository dichVuRepository;
    private final ThamSoService thamSoService;

    public TraCuuService(PhongHatRepository phongHatRepository,
                         LoaiPhongRepository loaiPhongRepository,
                         KhungGioRepository khungGioRepository,
                         DichVuRepository dichVuRepository,
                         ThamSoService thamSoService) {
        this.phongHatRepository = phongHatRepository;
        this.loaiPhongRepository = loaiPhongRepository;
        this.khungGioRepository = khungGioRepository;
        this.dichVuRepository = dichVuRepository;
        this.thamSoService = thamSoService;
    }

    @Transactional(readOnly = true)
    public PublicCatalogResponse traCuu(String keyword, String nhom) {
        String kw = keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT);
        String nhomLoc = nhom == null ? "" : nhom.trim().toLowerCase(Locale.ROOT);

        List<PhongHat> tatCaPhong = phongHatRepository.findAll(Sort.by(Sort.Direction.ASC, "maPhong"));
        List<DichVu> tatCaMon = dichVuRepository.findAll(Sort.by(Sort.Direction.ASC, "maDichVu"));

        ThongKeNhanh thongKe = new ThongKeNhanh(
                tatCaPhong.stream().filter(p -> TRANG_THAI_TRONG.equals(p.getTrangThai())).count(),
                tatCaPhong.stream().filter(p -> TRANG_THAI_DANG_HAT.equals(p.getTrangThai())).count(),
                tatCaPhong.size(),
                tatCaMon.stream().filter(this::dangBan).count()
        );

        List<PhongDto> phongLoc = tatCaPhong.stream()
                .map(this::toPhongDto)
                .filter(p -> kw.isEmpty()
                        || contains(p.maPhong(), kw)
                        || contains(p.tenPhong(), kw)
                        || contains(p.tenLoaiPhong(), kw)
                        || contains(p.trangThai(), kw))
                .toList();

        List<BangGiaDto> bangGia = layBangGia().stream()
                .filter(b -> kw.isEmpty() || contains(b.tenLoaiPhong(), kw))
                .toList();

        List<MonDto> thucDon = tatCaMon.stream()
                .filter(this::dangBan)
                .map(this::toMonDto)
                .filter(m -> kw.isEmpty() || contains(m.tenDichVu(), kw) || contains(m.tenNhomDV(), kw))
                .filter(m -> nhomLoc.isEmpty()
                        || contains(m.maNhomDV(), nhomLoc)
                        || contains(m.tenNhomDV(), nhomLoc))
                .toList();

        return new PublicCatalogResponse(thongKe, phongLoc, bangGia, thucDon);
    }

    @Transactional(readOnly = true)
    public PhongDto layChiTietPhong(String maPhong) {
        PhongHat phong = phongHatRepository.findById(maPhong)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Không tìm thấy phòng: " + maPhong));
        return toPhongDto(phong);
    }

    private List<BangGiaDto> layBangGia() {
        List<KhungGio> khungGios = khungGioRepository.findAll(Sort.by(Sort.Direction.ASC, "maKhungGio"));
        BigDecimal heSoThuong = heSo(khungGios, "GIO_THUONG", null);
        BigDecimal heSoCaoDiem = heSo(khungGios, "CAO_DIEM", "TS03");
        BigDecimal heSoCuoiTuan = heSo(khungGios, "CUOI_TUAN", "TS04");

        List<LoaiPhong> loaiPhongs = loaiPhongRepository.findAll(Sort.by(Sort.Direction.ASC, "maLoaiPhong"));
        List<BangGiaDto> result = new ArrayList<>();
        for (LoaiPhong lp : loaiPhongs) {
            BigDecimal chuan = lp.getGiaGioChuan();
            result.add(new BangGiaDto(
                    lp.getMaLoaiPhong(),
                    lp.getTenLoaiPhong(),
                    lp.getMoTaSucChua(),
                    chuan,
                    nhan(chuan, heSoThuong),
                    nhan(chuan, heSoCaoDiem),
                    nhan(chuan, heSoCuoiTuan)
            ));
        }
        return result;
    }

    private BigDecimal heSo(List<KhungGio> khungGios, String maKhung, String maThamSo) {
        if (maThamSo != null) {
            try {
                return thamSoService.getDecimal(maThamSo);
            } catch (IllegalArgumentException ignored) {
                // Dùng hệ số lưu trong bảng KHUNGGIO nếu chưa có tham số
            }
        }
        return khungGios.stream()
                .filter(k -> maKhung.equals(k.getMaKhungGio()))
                .map(KhungGio::getHeSoNhan)
                .findFirst()
                .orElse(BigDecimal.ONE);
    }

    private BigDecimal nhan(BigDecimal gia, BigDecimal heSo) {
        return gia.multiply(heSo).setScale(0, RoundingMode.HALF_UP);
    }

    private boolean dangBan(DichVu dv) {
        return TRANG_THAI_DANG_BAN.equals(dv.getTrangThai());
    }

    private boolean contains(String value, String kw) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(kw);
    }

    private PhongDto toPhongDto(PhongHat p) {
        LoaiPhong lp = p.getLoaiPhong();
        return new PhongDto(
                p.getMaPhong(),
                p.getTenPhong(),
                lp == null ? null : lp.getMaLoaiPhong(),
                lp == null ? null : lp.getTenLoaiPhong(),
                lp == null ? null : lp.getMoTaSucChua(),
                p.getSucChua(),
                p.getGiaTheoGio(),
                p.getTrangThai()
        );
    }

    private MonDto toMonDto(DichVu dv) {
        boolean conHang = dv.getSoLuongTon() != null && dv.getSoLuongTon() > 0;
        return new MonDto(
                dv.getMaDichVu(),
                dv.getTenDichVu(),
                dv.getNhomDichVu() == null ? null : dv.getNhomDichVu().getMaNhomDV(),
                dv.getNhomDichVu() == null ? null : dv.getNhomDichVu().getTenNhomDV(),
                dv.getDonGiaBan(),
                conHang,
                conHang ? "Sẵn sàng" : "Tạm hết"
        );
    }
}
