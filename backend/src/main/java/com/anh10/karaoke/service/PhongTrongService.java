package com.anh10.karaoke.service;

import com.anh10.karaoke.dto.PhongTrongResponse;
import com.anh10.karaoke.dto.PhongTrongResponse.PhongKhaDung;
import com.anh10.karaoke.dto.PhongTrongResponse.PhongKhongKhaDung;
import com.anh10.karaoke.dto.RoomSlotStatusDto;
import com.anh10.karaoke.entity.PhieuDatPhong;
import com.anh10.karaoke.entity.LoaiPhong;
import com.anh10.karaoke.entity.PhienPhong;
import com.anh10.karaoke.entity.PhongHat;
import com.anh10.karaoke.exception.ApiException;
import com.anh10.karaoke.repository.MasterRepositories.PhongHatRepository;
import com.anh10.karaoke.repository.PhienPhongRepository;
import com.anh10.karaoke.repository.PhieuDatPhongRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Service lõi UC KiemTraPhongTrong: đánh giá 10 phòng theo RB05 (sức chứa), RB06 (khung giờ),
 * RB07 (chống trùng lịch) và trạng thái Bảo trì / đang có khách hát.
 */
@Service
public class PhongTrongService {

    public static final String TRANG_THAI_BAO_TRI = "Bảo trì";
    public static final String TRANG_THAI_DANG_HAT = "Đang hát";

    private static final DateTimeFormatter GIO_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    private final PhongHatRepository phongHatRepository;
    private final PhieuDatPhongRepository phieuDatPhongRepository;
    private final PhienPhongRepository phienPhongRepository;
    private final ThamSoService thamSoService;

    public PhongTrongService(PhongHatRepository phongHatRepository,
                             PhieuDatPhongRepository phieuDatPhongRepository,
                             PhienPhongRepository phienPhongRepository,
                             ThamSoService thamSoService) {
        this.phongHatRepository = phongHatRepository;
        this.phieuDatPhongRepository = phieuDatPhongRepository;
        this.phienPhongRepository = phienPhongRepository;
        this.thamSoService = thamSoService;
    }

    @Transactional(readOnly = true)
    public PhongTrongResponse kiemTra(String loaiPhong, Integer soNguoi, LocalDate ngayHat,
                                      LocalTime gioBatDau, LocalTime gioKetThuc) {
        if (ngayHat == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Vui lòng chọn ngày hát.");
        }
        if (gioBatDau == null || gioKetThuc == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Vui lòng chọn giờ nhận phòng và giờ kết thúc.");
        }
        if (!gioKetThuc.isAfter(gioBatDau)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Giờ kết thúc phải sau giờ nhận phòng.");
        }
        if (soNguoi == null || soNguoi <= 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Số người phải lớn hơn 0.");
        }

        BigDecimal thoiLuongGio = tinhThoiLuongGio(gioBatDau, gioKetThuc);

        List<PhongHat> tatCaPhong = phongHatRepository.findAll(Sort.by(Sort.Direction.ASC, "maPhong"));
        List<PhongKhaDung> phongTrong = new ArrayList<>();
        List<PhongKhongKhaDung> khongKhaDung = new ArrayList<>();

        for (PhongHat phong : tatCaPhong) {
            LoaiPhong lp = phong.getLoaiPhong();
            String lyDo = lyDoKhongKhaDung(phong, loaiPhong, soNguoi, ngayHat, gioBatDau, gioKetThuc);
            if (lyDo == null) {
                phongTrong.add(new PhongKhaDung(
                        phong.getMaPhong(),
                        phong.getTenPhong(),
                        lp == null ? null : lp.getMaLoaiPhong(),
                        lp == null ? null : lp.getTenLoaiPhong(),
                        phong.getSucChua(),
                        phong.getGiaTheoGio(),
                        phong.getTrangThai(),
                        phong.getGiaTheoGio().multiply(thoiLuongGio).setScale(0, RoundingMode.HALF_UP)
                ));
            } else {
                khongKhaDung.add(new PhongKhongKhaDung(
                        phong.getMaPhong(),
                        phong.getTenPhong(),
                        lp == null ? null : lp.getMaLoaiPhong(),
                        lp == null ? null : lp.getTenLoaiPhong(),
                        phong.getSucChua(),
                        phong.getTrangThai(),
                        lyDo
                ));
            }
        }

        return new PhongTrongResponse(
                loaiPhong == null ? null : loaiPhong.trim(),
                soNguoi,
                ngayHat,
                gioBatDau,
                gioKetThuc,
                thoiLuongGio,
                phongTrong.size(),
                phongTrong,
                khongKhaDung
        );
    }

    /**
     * Trả về lý do phòng không khả dụng, hoặc null nếu phòng đủ điều kiện đặt.
     * loaiPhong rỗng/null nghĩa là không lọc theo loại phòng.
     */
    public String lyDoKhongKhaDung(PhongHat phong, String loaiPhong, int soNguoi,
                                   LocalDate ngayHat, LocalTime gioBatDau, LocalTime gioKetThuc) {
        if (TRANG_THAI_BAO_TRI.equals(phong.getTrangThai())) {
            return "Phòng đang bảo trì";
        }
        if (!khopLoaiPhong(phong, loaiPhong)) {
            return "Khác loại phòng yêu cầu";
        }
        if (phong.getSucChua() == null || phong.getSucChua() < soNguoi) {
            return "Không đủ sức chứa (tối đa " + phong.getSucChua() + " người)";
        }
        long xungDot = phieuDatPhongRepository.demXungDot(
                phong.getMaPhong(), ngayHat, gioBatDau, gioKetThuc);
        if (xungDot > 0) {
            return "Đã có phiếu đặt trong khung giờ này";
        }
        // Phiên hát đang mở chỉ ảnh hưởng ngày hôm nay: chặn nếu khung giờ cắt [GioVao, GioRaDuKien)
        if (ngayHat.equals(LocalDate.now())) {
            PhienPhong phien = phienPhongRepository
                    .findByPhongHat_MaPhongAndDangMoTrue(phong.getMaPhong()).orElse(null);
            if (phien != null) {
                LocalTime phienVao = phien.getGioVao();
                LocalTime phienRa = phien.getGioRaDuKien();
                boolean catKhungGio = phienVao == null || phienRa == null
                        || (gioBatDau.isBefore(phienRa) && phienVao.isBefore(gioKetThuc));
                if (catKhungGio) {
                    return "Phòng đang có khách hát";
                }
            } else if (TRANG_THAI_DANG_HAT.equals(phong.getTrangThai())) {
                return "Phòng đang có khách hát";
            }
        }
        return null;
    }

    /**
     * Đánh giá cả 10 phòng cho lưới đặt phòng theo màu (MH07 - Tab 1).
     * Mỗi phòng trả về mã màu AVAIL / SINGING / CONFLICT / MAINT kèm nhãn & lý do chi tiết.
     */
    @Transactional(readOnly = true)
    public List<RoomSlotStatusDto> danhGiaLuoi10Phong(LocalDate ngayHat, LocalTime gioBatDau,
                                                      LocalTime gioKetThuc, Integer soNguoi,
                                                      String loaiFilter) {
        if (ngayHat == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Vui lòng chọn ngày hát.");
        }
        if (gioBatDau == null || gioKetThuc == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Vui lòng chọn giờ nhận phòng và giờ kết thúc.");
        }
        if (!gioKetThuc.isAfter(gioBatDau)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Giờ kết thúc phải sau giờ nhận phòng.");
        }
        int soKhach = (soNguoi == null || soNguoi <= 0) ? 1 : soNguoi;
        boolean laHomNay = ngayHat.equals(LocalDate.now());

        List<PhongHat> tatCaPhong = phongHatRepository.findAll(Sort.by(Sort.Direction.ASC, "maPhong"));
        List<RoomSlotStatusDto> ketQua = new ArrayList<>();

        for (PhongHat phong : tatCaPhong) {
            LoaiPhong lp = phong.getLoaiPhong();
            String maLoai = lp == null ? null : lp.getMaLoaiPhong();
            String tenLoai = lp == null ? null : lp.getTenLoaiPhong();
            int sucChua = phong.getSucChua() == null ? 0 : phong.getSucChua();

            // 1. Bảo trì
            if (TRANG_THAI_BAO_TRI.equals(phong.getTrangThai())) {
                ketQua.add(new RoomSlotStatusDto(phong.getMaPhong(), phong.getTenPhong(), tenLoai,
                        sucChua, phong.getGiaTheoGio(), false, RoomSlotStatusDto.MAU_MAINT,
                        "Đang bảo trì", "Phòng tạm ngưng nhận khách"));
                continue;
            }

            // 2. Hôm nay và phòng đang có khách hát trùng khung giờ
            if (laHomNay) {
                PhienPhong phien = phienPhongRepository
                        .findByPhongHat_MaPhongAndDangMoTrue(phong.getMaPhong()).orElse(null);
                if (phien != null) {
                    LocalTime phienVao = phien.getGioVao();
                    LocalTime phienRa = phien.getGioRaDuKien();
                    boolean catKhungGio = phienVao == null || phienRa == null
                            || (gioBatDau.isBefore(phienRa) && phienVao.isBefore(gioKetThuc));
                    if (catKhungGio) {
                        String khoangGio = (phienVao == null ? "--:--" : phienVao.format(GIO_FORMAT))
                                + " - " + (phienRa == null ? "..." : phienRa.format(GIO_FORMAT));
                        String tenKhach = phien.getTenKhach() == null ? "Khách" : phien.getTenKhach();
                        ketQua.add(new RoomSlotStatusDto(phong.getMaPhong(), phong.getTenPhong(), tenLoai,
                                sucChua, phong.getGiaTheoGio(), false, RoomSlotStatusDto.MAU_SINGING,
                                "Đang hát", tenKhach + " (" + khoangGio + ")"));
                        continue;
                    }
                } else if (TRANG_THAI_DANG_HAT.equals(phong.getTrangThai())) {
                    ketQua.add(new RoomSlotStatusDto(phong.getMaPhong(), phong.getTenPhong(), tenLoai,
                            sucChua, phong.getGiaTheoGio(), false, RoomSlotStatusDto.MAU_SINGING,
                            "Đang hát", "Phòng đang có khách hát"));
                    continue;
                }
            }

            // 3. Trùng lịch đặt (RB07)
            List<PhieuDatPhong> xungDot = phieuDatPhongRepository.timXungDot(
                    phong.getMaPhong(), ngayHat, gioBatDau, gioKetThuc);
            if (!xungDot.isEmpty()) {
                PhieuDatPhong b = xungDot.get(0);
                String trangThaiNhan = "Chờ xác nhận".equals(b.getTrangThai()) ? "Chờ duyệt" : "Đã đặt";
                String khoangGio = b.getGioBatDau().format(GIO_FORMAT) + "-" + b.getGioKetThuc().format(GIO_FORMAT);
                String tenKhach = b.getKhachHang() == null ? "" : b.getKhachHang().getHoTen();
                ketQua.add(new RoomSlotStatusDto(phong.getMaPhong(), phong.getTenPhong(), tenLoai,
                        sucChua, phong.getGiaTheoGio(), false, RoomSlotStatusDto.MAU_CONFLICT,
                        trangThaiNhan + " " + khoangGio,
                        (b.getMaPhieuDat() == null ? "" : b.getMaPhieuDat() + " • ") + tenKhach));
                continue;
            }

            // 4. Thiếu sức chứa (RB05)
            if (sucChua < soKhach) {
                ketQua.add(new RoomSlotStatusDto(phong.getMaPhong(), phong.getTenPhong(), tenLoai,
                        sucChua, phong.getGiaTheoGio(), false, RoomSlotStatusDto.MAU_MAINT,
                        "Thiếu chỗ (Tối đa " + sucChua + ")", "Yêu cầu " + soKhach + " khách"));
                continue;
            }

            // 5. Khác loại phòng đang lọc
            if (!khopLoaiPhong(phong, loaiFilter)) {
                ketQua.add(new RoomSlotStatusDto(phong.getMaPhong(), phong.getTenPhong(), tenLoai,
                        sucChua, phong.getGiaTheoGio(), false, RoomSlotStatusDto.MAU_MAINT,
                        "Khác loại phòng", "Khác loại phòng yêu cầu"));
                continue;
            }

            // 6. Khả dụng
            boolean dangDon = laHomNay && "Đang dọn".equals(phong.getTrangThai());
            ketQua.add(new RoomSlotStatusDto(phong.getMaPhong(), phong.getTenPhong(), tenLoai,
                    sucChua, phong.getGiaTheoGio(), true, RoomSlotStatusDto.MAU_AVAIL,
                    dangDon ? "Đang dọn • Đặt trước được" : "Khả dụng",
                    dangDon ? "Đang dọn (sắp xong)" : "Trống khung giờ này"));
        }

        return ketQua;
    }

    /** Làm tròn thời lượng lên mốc phút trong tham số TS01 (mặc định 15 phút). */
    public BigDecimal tinhThoiLuongGio(LocalTime gioBatDau, LocalTime gioKetThuc) {
        long phut = Duration.between(gioBatDau, gioKetThuc).toMinutes();
        int buocPhut = 15;
        try {
            int ts = thamSoService.getInt("TS01");
            if (ts > 0) {
                buocPhut = ts;
            }
        } catch (IllegalArgumentException ignored) {
            // Dùng mốc mặc định 15 phút
        }
        long soMoc = (phut + buocPhut - 1) / buocPhut;
        long phutLamTron = soMoc * buocPhut;
        return BigDecimal.valueOf(phutLamTron).divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP);
    }

    private boolean khopLoaiPhong(PhongHat phong, String loaiPhong) {
        if (loaiPhong == null || loaiPhong.isBlank()) {
            return true;
        }
        String loc = loaiPhong.trim().toLowerCase(Locale.ROOT);
        LoaiPhong lp = phong.getLoaiPhong();
        if (lp == null) {
            return false;
        }
        return loc.equals(lp.getTenLoaiPhong() == null ? "" : lp.getTenLoaiPhong().trim().toLowerCase(Locale.ROOT))
                || loc.equals(lp.getMaLoaiPhong() == null ? "" : lp.getMaLoaiPhong().trim().toLowerCase(Locale.ROOT));
    }
}
