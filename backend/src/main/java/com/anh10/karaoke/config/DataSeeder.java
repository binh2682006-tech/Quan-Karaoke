package com.anh10.karaoke.config;

import com.anh10.karaoke.entity.ChiTietGoiDichVu;
import com.anh10.karaoke.entity.ChiTietHoaDon;
import com.anh10.karaoke.entity.ChiTietKhieuNai;
import com.anh10.karaoke.entity.ChiTietPhieuNhap;
import com.anh10.karaoke.entity.ChucNang;
import com.anh10.karaoke.entity.DichVu;
import com.anh10.karaoke.entity.HangThanhVien;
import com.anh10.karaoke.entity.HoaDon;
import com.anh10.karaoke.entity.KhachHang;
import com.anh10.karaoke.entity.KhieuNai;
import com.anh10.karaoke.entity.KhungGio;
import com.anh10.karaoke.entity.LoaiPhong;
import com.anh10.karaoke.entity.NhaCungCap;
import com.anh10.karaoke.entity.NhanVien;
import com.anh10.karaoke.entity.NhomChucNang;
import com.anh10.karaoke.entity.NhomDichVu;
import com.anh10.karaoke.entity.NhomNguoiDung;
import com.anh10.karaoke.entity.PhanQuyen;
import com.anh10.karaoke.entity.PhanQuyenId;
import com.anh10.karaoke.entity.PhienPhong;
import com.anh10.karaoke.entity.PhieuGoiDichVu;
import com.anh10.karaoke.entity.PhieuNhapHang;
import com.anh10.karaoke.entity.PhongHat;
import com.anh10.karaoke.entity.TaiKhoan;
import com.anh10.karaoke.entity.ThanhToan;
import com.anh10.karaoke.entity.ThamSo;
import com.anh10.karaoke.entity.UuDai;
import com.anh10.karaoke.repository.KhachHangRepository;
import com.anh10.karaoke.repository.NhanVienRepository;
import com.anh10.karaoke.repository.TaiKhoanRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import com.anh10.karaoke.repository.ChiTietGoiDichVuRepository;
import com.anh10.karaoke.repository.ChiTietHoaDonRepository;
import com.anh10.karaoke.repository.ChiTietKhieuNaiRepository;
import com.anh10.karaoke.repository.ChiTietPhieuNhapRepository;
import com.anh10.karaoke.repository.HoaDonRepository;
import com.anh10.karaoke.repository.KhieuNaiRepository;
import com.anh10.karaoke.repository.PhieuNhapHangRepository;
import com.anh10.karaoke.repository.ThanhToanRepository;
import com.anh10.karaoke.repository.PhanQuyenRepository;
import com.anh10.karaoke.repository.PhienPhongRepository;
import com.anh10.karaoke.repository.PhieuGoiDichVuRepository;
import com.anh10.karaoke.repository.MasterRepositories.ChucNangRepository;
import com.anh10.karaoke.repository.MasterRepositories.DichVuRepository;
import com.anh10.karaoke.repository.MasterRepositories.HangThanhVienRepository;
import com.anh10.karaoke.repository.MasterRepositories.KhungGioRepository;
import com.anh10.karaoke.repository.MasterRepositories.LoaiPhongRepository;
import com.anh10.karaoke.repository.MasterRepositories.NhaCungCapRepository;
import com.anh10.karaoke.repository.MasterRepositories.NhomChucNangRepository;
import com.anh10.karaoke.repository.MasterRepositories.NhomDichVuRepository;
import com.anh10.karaoke.repository.MasterRepositories.NhomNguoiDungRepository;
import com.anh10.karaoke.repository.MasterRepositories.PhongHatRepository;
import com.anh10.karaoke.repository.MasterRepositories.ThamSoRepository;
import com.anh10.karaoke.repository.MasterRepositories.UuDaiRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Nạp dữ liệu mẫu chuẩn (idempotent): kiểm tra existsById trước khi chèn.
 * Thứ tự nạp tuân thủ khóa ngoại.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private final NhomNguoiDungRepository nhomNguoiDungRepository;
    private final HangThanhVienRepository hangThanhVienRepository;
    private final LoaiPhongRepository loaiPhongRepository;
    private final KhungGioRepository khungGioRepository;
    private final PhongHatRepository phongHatRepository;
    private final NhomDichVuRepository nhomDichVuRepository;
    private final DichVuRepository dichVuRepository;
    private final NhaCungCapRepository nhaCungCapRepository;
    private final UuDaiRepository uuDaiRepository;
    private final ThamSoRepository thamSoRepository;
    private final NhanVienRepository nhanVienRepository;
    private final KhachHangRepository khachHangRepository;
    private final TaiKhoanRepository taiKhoanRepository;
    private final NhomChucNangRepository nhomChucNangRepository;
    private final ChucNangRepository chucNangRepository;
    private final PhanQuyenRepository phanQuyenRepository;
    private final PhienPhongRepository phienPhongRepository;
    private final PhieuGoiDichVuRepository phieuGoiDichVuRepository;
    private final ChiTietGoiDichVuRepository chiTietGoiDichVuRepository;
    private final KhieuNaiRepository khieuNaiRepository;
    private final ChiTietKhieuNaiRepository chiTietKhieuNaiRepository;
    private final HoaDonRepository hoaDonRepository;
    private final ChiTietHoaDonRepository chiTietHoaDonRepository;
    private final ThanhToanRepository thanhToanRepository;
    private final PhieuNhapHangRepository phieuNhapHangRepository;
    private final ChiTietPhieuNhapRepository chiTietPhieuNhapRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(NhomNguoiDungRepository nhomNguoiDungRepository,
                      HangThanhVienRepository hangThanhVienRepository,
                      LoaiPhongRepository loaiPhongRepository,
                      KhungGioRepository khungGioRepository,
                      PhongHatRepository phongHatRepository,
                      NhomDichVuRepository nhomDichVuRepository,
                      DichVuRepository dichVuRepository,
                      NhaCungCapRepository nhaCungCapRepository,
                      UuDaiRepository uuDaiRepository,
                      ThamSoRepository thamSoRepository,
                      NhanVienRepository nhanVienRepository,
                      KhachHangRepository khachHangRepository,
                      TaiKhoanRepository taiKhoanRepository,
                      NhomChucNangRepository nhomChucNangRepository,
                      ChucNangRepository chucNangRepository,
                      PhanQuyenRepository phanQuyenRepository,
                      PhienPhongRepository phienPhongRepository,
                      PhieuGoiDichVuRepository phieuGoiDichVuRepository,
                      ChiTietGoiDichVuRepository chiTietGoiDichVuRepository,
                      KhieuNaiRepository khieuNaiRepository,
                      ChiTietKhieuNaiRepository chiTietKhieuNaiRepository,
                      HoaDonRepository hoaDonRepository,
                      ChiTietHoaDonRepository chiTietHoaDonRepository,
                      ThanhToanRepository thanhToanRepository,
                      PhieuNhapHangRepository phieuNhapHangRepository,
                      ChiTietPhieuNhapRepository chiTietPhieuNhapRepository,
                      PasswordEncoder passwordEncoder) {
        this.nhomNguoiDungRepository = nhomNguoiDungRepository;
        this.hangThanhVienRepository = hangThanhVienRepository;
        this.loaiPhongRepository = loaiPhongRepository;
        this.khungGioRepository = khungGioRepository;
        this.phongHatRepository = phongHatRepository;
        this.nhomDichVuRepository = nhomDichVuRepository;
        this.dichVuRepository = dichVuRepository;
        this.nhaCungCapRepository = nhaCungCapRepository;
        this.uuDaiRepository = uuDaiRepository;
        this.thamSoRepository = thamSoRepository;
        this.nhanVienRepository = nhanVienRepository;
        this.khachHangRepository = khachHangRepository;
        this.taiKhoanRepository = taiKhoanRepository;
        this.nhomChucNangRepository = nhomChucNangRepository;
        this.chucNangRepository = chucNangRepository;
        this.phanQuyenRepository = phanQuyenRepository;
        this.phienPhongRepository = phienPhongRepository;
        this.phieuGoiDichVuRepository = phieuGoiDichVuRepository;
        this.chiTietGoiDichVuRepository = chiTietGoiDichVuRepository;
        this.khieuNaiRepository = khieuNaiRepository;
        this.chiTietKhieuNaiRepository = chiTietKhieuNaiRepository;
        this.hoaDonRepository = hoaDonRepository;
        this.chiTietHoaDonRepository = chiTietHoaDonRepository;
        this.thanhToanRepository = thanhToanRepository;
        this.phieuNhapHangRepository = phieuNhapHangRepository;
        this.chiTietPhieuNhapRepository = chiTietPhieuNhapRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        seed();
    }

    public void seed() {
        seedNhomNguoiDung();
        seedHangThanhVien();
        seedLoaiPhong();
        seedKhungGio();
        seedPhongHat();
        seedNhomDichVu();
        seedDichVu();
        seedNhaCungCap();
        seedUuDai();
        seedThamSo();
        seedNhanVien();
        seedKhachHang();
        seedTaiKhoan();
        seedPhienPhong();
        seedPhieuGoiDichVu();
        seedKhieuNai();
        seedHoaDon();
        seedPhieuNhapHang();
        seedRbac();
    }

    private void seedNhomNguoiDung() {
        createIfMissing(nhomNguoiDungRepository, 1, new NhomNguoiDung(1, "KHACH_HANG", "Khách hàng"));
        createIfMissing(nhomNguoiDungRepository, 2, new NhomNguoiDung(2, "NHAN_VIEN", "Nhân viên"));
        createIfMissing(nhomNguoiDungRepository, 3, new NhomNguoiDung(3, "QUAN_LY", "Quản lý"));
    }

    private void seedHangThanhVien() {
        createIfMissing(hangThanhVienRepository, "THUONG", new HangThanhVien("THUONG", "Thường", 0, 0));
        createIfMissing(hangThanhVienRepository, "BAC", new HangThanhVien("BAC", "Bạc", 5, 50));
        createIfMissing(hangThanhVienRepository, "VANG", new HangThanhVien("VANG", "Vàng", 10, 150));
    }

    private void seedLoaiPhong() {
        createIfMissing(loaiPhongRepository, "LP_NHO",
                new LoaiPhong("LP_NHO", "Nhỏ", "4 - 6 người", new BigDecimal("120000")));
        createIfMissing(loaiPhongRepository, "LP_THUONG",
                new LoaiPhong("LP_THUONG", "Thường", "8 - 10 người", new BigDecimal("150000")));
        createIfMissing(loaiPhongRepository, "LP_LON",
                new LoaiPhong("LP_LON", "Lớn", "15 - 25 người", new BigDecimal("260000")));
        createIfMissing(loaiPhongRepository, "LP_VIP",
                new LoaiPhong("LP_VIP", "VIP", "12 - 22 người", new BigDecimal("250000")));
    }

    private void seedKhungGio() {
        createIfMissing(khungGioRepository, "GIO_THUONG",
                new KhungGio("GIO_THUONG", "Giờ thường (00:00 - 17:00)", "00:00", "17:00", new BigDecimal("1.00")));
        createIfMissing(khungGioRepository, "CAO_DIEM",
                new KhungGio("CAO_DIEM", "Giờ cao điểm (17:00 - 24:00)", "17:00", "24:00", new BigDecimal("1.20")));
        createIfMissing(khungGioRepository, "CUOI_TUAN",
                new KhungGio("CUOI_TUAN", "Cuối tuần / Ngày lễ", "00:00", "24:00", new BigDecimal("1.35")));
    }

    private void seedPhongHat() {
        LocalDateTime now = LocalDateTime.now();
        LoaiPhong nho = loaiPhongRepository.findById("LP_NHO").orElseThrow();
        LoaiPhong thuong = loaiPhongRepository.findById("LP_THUONG").orElseThrow();
        LoaiPhong lon = loaiPhongRepository.findById("LP_LON").orElseThrow();
        LoaiPhong vip = loaiPhongRepository.findById("LP_VIP").orElseThrow();

        createIfMissing(phongHatRepository, "P01",
                new PhongHat("P01", "Phòng 01", nho, 6, new BigDecimal("120000"), "Trống", now));
        createIfMissing(phongHatRepository, "P02",
                new PhongHat("P02", "Phòng 02", nho, 6, new BigDecimal("120000"), "Đang dọn", now));
        createIfMissing(phongHatRepository, "P03",
                new PhongHat("P03", "Phòng 03", thuong, 10, new BigDecimal("150000"), "Trống", now));
        createIfMissing(phongHatRepository, "P04",
                new PhongHat("P04", "Phòng 04", thuong, 10, new BigDecimal("150000"), "Trống", now));
        createIfMissing(phongHatRepository, "P05",
                new PhongHat("P05", "Phòng 05", thuong, 10, new BigDecimal("150000"), "Đang hát", now));
        createIfMissing(phongHatRepository, "L01",
                new PhongHat("L01", "Phòng Lớn 01", lon, 20, new BigDecimal("260000"), "Trống", now));
        createIfMissing(phongHatRepository, "L02",
                new PhongHat("L02", "Phòng Lớn 02", lon, 25, new BigDecimal("280000"), "Bảo trì", now));
        createIfMissing(phongHatRepository, "VIP01",
                new PhongHat("VIP01", "Phòng VIP 01", vip, 15, new BigDecimal("250000"), "Trống", now));
        createIfMissing(phongHatRepository, "VIP02",
                new PhongHat("VIP02", "Phòng VIP 02", vip, 20, new BigDecimal("300000"), "Đang hát", now));
        createIfMissing(phongHatRepository, "VIP03",
                new PhongHat("VIP03", "Phòng VIP 03", vip, 22, new BigDecimal("320000"), "Đang hát", now));
    }

    private void seedNhomDichVu() {
        createIfMissing(nhomDichVuRepository, "DO_AN", new NhomDichVu("DO_AN", "Đồ ăn", 1));
        createIfMissing(nhomDichVuRepository, "THUC_UONG", new NhomDichVu("THUC_UONG", "Thức uống", 2));
        createIfMissing(nhomDichVuRepository, "TRAI_CAY", new NhomDichVu("TRAI_CAY", "Trái cây", 3));
    }

    private void seedDichVu() {
        NhomDichVu doAn = nhomDichVuRepository.findById("DO_AN").orElseThrow();
        NhomDichVu thucUong = nhomDichVuRepository.findById("THUC_UONG").orElseThrow();
        NhomDichVu traiCay = nhomDichVuRepository.findById("TRAI_CAY").orElseThrow();

        createIfMissing(dichVuRepository, "DV01",
                new DichVu("DV01", "Nước suối (chai)", thucUong, new BigDecimal("10000"), 45, "Đang bán"));
        createIfMissing(dichVuRepository, "DV02",
                new DichVu("DV02", "Khoai tây chiên", doAn, new BigDecimal("45000"), 24, "Đang bán"));
        createIfMissing(dichVuRepository, "DV03",
                new DichVu("DV03", "Bia Tiger (lon)", thucUong, new BigDecimal("20000"), 64, "Đang bán"));
        createIfMissing(dichVuRepository, "DV04",
                new DichVu("DV04", "Bia Heineken (lon)", thucUong, new BigDecimal("25000"), 52, "Đang bán"));
        createIfMissing(dichVuRepository, "DV05",
                new DichVu("DV05", "Trà đào cam sả", thucUong, new BigDecimal("35000"), 18, "Đang bán"));
        createIfMissing(dichVuRepository, "DV06",
                new DichVu("DV06", "Đĩa trái cây lớn", traiCay, new BigDecimal("120000"), 7, "Đang bán"));
        createIfMissing(dichVuRepository, "DV07",
                new DichVu("DV07", "Khô bò vắt chanh", doAn, new BigDecimal("85000"), 3, "Đang bán"));
        createIfMissing(dichVuRepository, "DV08",
                new DichVu("DV08", "Khô mực nướng bơ", doAn, new BigDecimal("110000"), 12, "Đang bán"));
        createIfMissing(dichVuRepository, "DV09",
                new DichVu("DV09", "Coca-Cola (lon)", thucUong, new BigDecimal("18000"), 0, "Đang bán"));
        createIfMissing(dichVuRepository, "DV10",
                new DichVu("DV10", "Hạt hướng dương", doAn, new BigDecimal("25000"), 15, "Ngừng bán"));
    }

    private void seedNhaCungCap() {
        createIfMissing(nhaCungCapRepository, "NCC01",
                new NhaCungCap("NCC01", "Công ty TNHH Đồ uống Phương Bình", "02838221111", "12 Nguyễn Văn Cừ, Quận 5, TP.HCM"));
        createIfMissing(nhaCungCapRepository, "NCC02",
                new NhaCungCap("NCC02", "Thực phẩm Khô Sài Gòn", "02839003322", "45 Trần Phú, Quận 5, TP.HCM"));
        createIfMissing(nhaCungCapRepository, "NCC03",
                new NhaCungCap("NCC03", "Nông sản Trái cây Miền Tây", "02923774455", "78 Đại lộ Hòa Bình, Cần Thơ"));
        createIfMissing(nhaCungCapRepository, "NCC04",
                new NhaCungCap("NCC04", "Công ty CP Nước giải khát Sài Gòn", "02838226677", "201 Lý Thường Kiệt, Quận 10, TP.HCM"));
    }

    private void seedUuDai() {
        LocalDate batDau = LocalDate.of(2026, 1, 1);
        LocalDate ketThuc = LocalDate.of(2027, 12, 31);
        createIfMissing(uuDaiRepository, "KM00",
                new UuDai("KM00", "Không áp dụng khuyến mãi", "NONE", BigDecimal.ZERO, batDau, ketThuc, "Hoạt động"));
        createIfMissing(uuDaiRepository, "KM-SN",
                new UuDai("KM-SN", "Ưu đãi sinh nhật (-50.000đ)", "AMOUNT", new BigDecimal("50000"), batDau, ketThuc, "Hoạt động"));
        createIfMissing(uuDaiRepository, "KM-GV",
                new UuDai("KM-GV", "Giờ vàng buổi trưa (-10%)", "PERCENT", new BigDecimal("10"), batDau, ketThuc, "Hoạt động"));
        createIfMissing(uuDaiRepository, "KM-NHOM",
                new UuDai("KM-NHOM", "Nhóm đông trên 10 khách (-80.000đ)", "AMOUNT", new BigDecimal("80000"), batDau, ketThuc, "Hoạt động"));
    }

    private void seedThamSo() {
        createIfMissing(thamSoRepository, "TS01",
                new ThamSo("TS01", "Phút làm tròn giờ hát", new BigDecimal("15"), "Làm tròn thời lượng hát lên mốc 15 phút"));
        createIfMissing(thamSoRepository, "TS02",
                new ThamSo("TS02", "Phút giữ phòng chờ xác nhận", new BigDecimal("15"), "Tự hủy phiếu đặt phòng quá hạn giữ phòng"));
        createIfMissing(thamSoRepository, "TS03",
                new ThamSo("TS03", "Hệ số giờ cao điểm", new BigDecimal("1.20"), "Áp dụng khung 17:00 - 24:00"));
        createIfMissing(thamSoRepository, "TS04",
                new ThamSo("TS04", "Hệ số cuối tuần / ngày lễ", new BigDecimal("1.35"), "Áp dụng cuối tuần và ngày lễ"));
        createIfMissing(thamSoRepository, "TS05",
                new ThamSo("TS05", "Phần trăm giảm hạng Bạc", new BigDecimal("5"), "Ưu đãi 5% cho hạng Bạc"));
        createIfMissing(thamSoRepository, "TS06",
                new ThamSo("TS06", "Phần trăm giảm hạng Vàng", new BigDecimal("10"), "Ưu đãi 10% cho hạng Vàng"));
        createIfMissing(thamSoRepository, "TS07",
                new ThamSo("TS07", "Số tiền (đ) cho 1 điểm tích lũy", new BigDecimal("10000"), "10.000đ = 1 điểm"));
        createIfMissing(thamSoRepository, "TS08",
                new ThamSo("TS08", "Ngưỡng điểm nâng hạng Bạc", new BigDecimal("50"), "Từ 50 điểm nâng lên hạng Bạc"));
        createIfMissing(thamSoRepository, "TS09",
                new ThamSo("TS09", "Ngưỡng điểm nâng hạng Vàng", new BigDecimal("150"), "Từ 150 điểm nâng lên hạng Vàng"));
        createIfMissing(thamSoRepository, "TS10",
                new ThamSo("TS10", "Ngưỡng cảnh báo tồn kho thấp", new BigDecimal("5"), "Cảnh báo khi SoLuongTon <= 5"));
    }

    private void seedNhanVien() {
        createIfMissing(nhanVienRepository, "NV01",
                new NhanVien("NV01", "Nguyễn Xuân Huy", "0901111222", "Quản lý", LocalDate.of(2023, 1, 10)));
        createIfMissing(nhanVienRepository, "NV02",
                new NhanVien("NV02", "Phạm Thái Tùng", "0902222333", "Nhân viên", LocalDate.of(2024, 3, 15)));
        createIfMissing(nhanVienRepository, "NV03",
                new NhanVien("NV03", "Vũ Đức Huy", "0903333444", "Nhân viên", LocalDate.of(2024, 8, 1)));
        createIfMissing(nhanVienRepository, "NV04",
                new NhanVien("NV04", "Trần Minh Khoa", "0904444555", "Nhân viên", LocalDate.of(2025, 2, 20)));
    }

    private void seedKhachHang() {
        HangThanhVien thuong = hangThanhVienRepository.findById("THUONG").orElseThrow();
        HangThanhVien bac = hangThanhVienRepository.findById("BAC").orElseThrow();
        HangThanhVien vang = hangThanhVienRepository.findById("VANG").orElseThrow();

        createIfMissing(khachHangRepository, "TV-0345",
                new KhachHang("TV-0345", "Mai Giang Đông Gun", "0988123456", "donggun@gmail.com", vang, 185));
        createIfMissing(khachHangRepository, "TV-0102",
                new KhachHang("TV-0102", "Nguyễn Phương Bình", "0912345678", "phuongbinh@gmail.com", bac, 92));
        createIfMissing(khachHangRepository, "TV-0088",
                new KhachHang("TV-0088", "Lê Hoàng Nam", "0909888777", "hoangnam@gmail.com", thuong, 35));
        createIfMissing(khachHangRepository, "TV-0211",
                new KhachHang("TV-0211", "Trần Thị Minh Anh", "0934555666", "minhanh@gmail.com", vang, 210));
        createIfMissing(khachHangRepository, "TV-0254",
                new KhachHang("TV-0254", "Phạm Quốc Bảo", "0977444333", "quocbao@gmail.com", bac, 74));
        createIfMissing(khachHangRepository, "TV-0290",
                new KhachHang("TV-0290", "Võ Thị Ngọc Trâm", "0966222111", "ngoctram@gmail.com", thuong, 28));
        createIfMissing(khachHangRepository, "TV-0312",
                new KhachHang("TV-0312", "Đặng Hữu Phước", "0945111222", "huuphuoc@gmail.com", bac, 65));
        createIfMissing(khachHangRepository, "TV-0360",
                new KhachHang("TV-0360", "Huỳnh Thanh Thảo", "0981999000", "thanhthao@gmail.com", vang, 150));
    }

    private void seedTaiKhoan() {
        NhomNguoiDung khachHang = nhomNguoiDungRepository.findById(1).orElseThrow();
        NhomNguoiDung nhanVien = nhomNguoiDungRepository.findById(2).orElseThrow();
        NhomNguoiDung quanLy = nhomNguoiDungRepository.findById(3).orElseThrow();

        String hashMacDinh = passwordEncoder.encode("123456");

        createTaiKhoan("TK01", "quanly", hashMacDinh, "Hoạt động", quanLy, "NV01", null);
        createTaiKhoan("TK02", "nhanvien", hashMacDinh, "Hoạt động", nhanVien, "NV02", null);
        createTaiKhoan("TK03", "nhanvien2", hashMacDinh, "Hoạt động", nhanVien, "NV03", null);
        createTaiKhoan("TK04", "nhanvien3", hashMacDinh, "Đã khóa", nhanVien, "NV04", null);
        createTaiKhoan("TK05", "0988123456", hashMacDinh, "Hoạt động", khachHang, null, "TV-0345");
        createTaiKhoan("TK06", "0912345678", hashMacDinh, "Hoạt động", khachHang, null, "TV-0102");
        createTaiKhoan("TK07", "0909888777", hashMacDinh, "Hoạt động", khachHang, null, "TV-0088");
        createTaiKhoan("TK08", "0934555666", hashMacDinh, "Hoạt động", khachHang, null, "TV-0211");
    }

    private void createTaiKhoan(String maTaiKhoan, String tenDangNhap, String matKhauHash,
                                String trangThai, NhomNguoiDung nhom,
                                String maNV, String maKH) {
        if (taiKhoanRepository.existsById(maTaiKhoan)
                || taiKhoanRepository.existsByTenDangNhap(tenDangNhap)) {
            return;
        }
        NhanVien nv = maNV != null ? nhanVienRepository.findById(maNV).orElse(null) : null;
        KhachHang kh = maKH != null ? khachHangRepository.findById(maKH).orElse(null) : null;
        taiKhoanRepository.save(new TaiKhoan(maTaiKhoan, tenDangNhap, matKhauHash, trangThai, nhom, nv, kh));
    }

    private void seedPhienPhong() {
        NhanVien nv = nhanVienRepository.findById("NV02").orElse(null);
        taoPhienDangMo("P05", "P05-8421", "TV-0345", "Mai Giang Đông Gun", "Vàng",
                LocalTime.of(18, 30), LocalTime.of(21, 0), new BigDecimal("150000"), nv);
        taoPhienDangMo("VIP02", "VIP02-3915", "TV-0102", "Nguyễn Phương Bình", "Bạc",
                LocalTime.of(19, 0), LocalTime.of(21, 30), new BigDecimal("200000"), nv);
        taoPhienDangMo("VIP03", "VIP03-6204", "TV-0088", "Lê Hoàng Nam", "Thường",
                LocalTime.of(19, 15), LocalTime.of(21, 45), new BigDecimal("200000"), nv);
    }

    private void taoPhienDangMo(String maPhong, String maPhienCode, String maKH, String tenKhach,
                                String hangSnapshot, LocalTime gioVao, LocalTime gioRaDuKien,
                                BigDecimal tienCoc, NhanVien nhanVienMo) {
        if (phienPhongRepository.existsByMaPhienCode(maPhienCode)) {
            return;
        }
        PhongHat phong = phongHatRepository.findById(maPhong).orElse(null);
        if (phong == null) {
            return;
        }
        KhachHang khach = khachHangRepository.findById(maKH).orElse(null);
        PhienPhong phien = new PhienPhong();
        phien.setPhongHat(phong);
        phien.setPhieuDatPhong(null);
        phien.setKhachHang(khach);
        phien.setTenKhach(tenKhach);
        phien.setHangThanhVienSnapshot(hangSnapshot);
        phien.setMaPhienCode(maPhienCode);
        phien.setNgayVao(LocalDate.now());
        phien.setGioVao(gioVao);
        phien.setGioRaDuKien(gioRaDuKien);
        phien.setTienCoc(tienCoc);
        phien.setDangMo(true);
        phien.setNhanVienMo(nhanVienMo);
        phienPhongRepository.save(phien);
    }

    /** Seed 8 phiếu gọi dịch vụ mẫu DV-0001..DV-0008 giống dữ liệu demo. */
    private void seedPhieuGoiDichVu() {
        LocalDate homNay = LocalDate.now();
        taoPhieuGoiMau("DV-0008", "P05", "P05-8421", homNay.atTime(19, 25), "Online", "Chờ xác nhận",
                "TV-0345", null, "Mai Giang Đông Gun",
                new String[][]{{"DV04", "4"}, {"DV08", "1"}});
        taoPhieuGoiMau("DV-0007", "VIP02", "VIP02-3915", homNay.atTime(19, 20), "Online", "Chờ xác nhận",
                "TV-0102", null, "Nguyễn Phương Bình",
                new String[][]{{"DV05", "3"}, {"DV02", "2"}});
        taoPhieuGoiMau("DV-0006", "VIP03", "VIP03-6204", homNay.atTime(19, 30), "Tại phòng", "Đã giao",
                "TV-0088", "NV02", "Phạm Thái Tùng",
                new String[][]{{"DV03", "8"}, {"DV06", "1"}});
        taoPhieuGoiMau("DV-0005", "VIP02", "VIP02-3915", homNay.atTime(19, 10), "Tại phòng", "Đã giao",
                "TV-0102", "NV02", "Phạm Thái Tùng",
                new String[][]{{"DV03", "6"}, {"DV06", "1"}});
        taoPhieuGoiMau("DV-0004", "P05", "P05-8421", homNay.atTime(18, 45), "Online", "Đã giao",
                "TV-0345", "NV02", "Mai Giang Đông Gun",
                new String[][]{{"DV01", "2"}, {"DV02", "1"}, {"DV03", "3"}});
        taoPhieuGoiMau("DV-0003", "VIP01", null, homNay.minusDays(1).atTime(20, 10), "Tại phòng", "Đã thanh toán",
                "TV-0211", "NV02", "Phạm Thái Tùng",
                new String[][]{{"DV04", "6"}, {"DV06", "1"}});
        taoPhieuGoiMau("DV-0002", "L01", null, homNay.minusDays(2).atTime(20, 0), "Online", "Đã thanh toán",
                "TV-0360", "NV03", "Huỳnh Thanh Thảo",
                new String[][]{{"DV03", "10"}, {"DV08", "2"}});
        taoPhieuGoiMau("DV-0001", "P01", null, homNay.minusDays(3).atTime(18, 30), "Tại phòng", "Đã thanh toán",
                "TV-0102", "NV02", "Phạm Thái Tùng",
                new String[][]{{"DV01", "5"}, {"DV02", "1"}});
    }

    private void taoPhieuGoiMau(String maPhieuGoi, String maPhong, String maPhienCode,
                                LocalDateTime thoiGianGoi, String kenhGoi, String trangThai,
                                String maKH, String maNV, String nguoiGhi, String[][] items) {
        if (phieuGoiDichVuRepository.existsById(maPhieuGoi)) {
            return;
        }
        PhongHat phong = phongHatRepository.findById(maPhong).orElse(null);
        if (phong == null) {
            return;
        }
        PhieuGoiDichVu phieu = new PhieuGoiDichVu();
        phieu.setMaPhieuGoi(maPhieuGoi);
        phieu.setKenhGoi(kenhGoi);
        phieu.setThoiGianGoi(thoiGianGoi);
        phieu.setTrangThai(trangThai);
        phieu.setNguoiGhi(nguoiGhi);
        phieu.setGhiChu(null);
        phieu.setPhongHat(phong);
        if (maPhienCode != null) {
            phieu.setPhienPhong(phienPhongRepository
                    .findByMaPhienCodeIgnoreCaseAndDangMoTrue(maPhienCode).orElse(null));
        }
        if (maKH != null) {
            phieu.setKhachHang(khachHangRepository.findById(maKH).orElse(null));
        }
        if (maNV != null) {
            phieu.setNhanVienXacNhan(nhanVienRepository.findById(maNV).orElse(null));
        }
        phieuGoiDichVuRepository.save(phieu);

        for (String[] item : items) {
            DichVu dv = dichVuRepository.findById(item[0]).orElse(null);
            if (dv == null) {
                continue;
            }
            int soLuong = Integer.parseInt(item[1]);
            ChiTietGoiDichVu ct = new ChiTietGoiDichVu();
            ct.setPhieuGoiDichVu(phieu);
            ct.setDichVu(dv);
            ct.setSoLuong(soLuong);
            ct.setDonGia(dv.getDonGiaBan());
            ct.setThanhTien(dv.getDonGiaBan().multiply(BigDecimal.valueOf(soLuong)));
            chiTietGoiDichVuRepository.save(ct);
        }
    }

    /** Seed 3 phiếu khiếu nại mẫu: KN-0003 (Chờ xử lý tại VIP02), KN-0002 (Đã chấp nhận), KN-0001 (Đã từ chối). */
    private void seedKhieuNai() {
        LocalDate homNay = LocalDate.now();
        LocalDate homQua = homNay.minusDays(1);
        LocalDate haiNgayTruoc = homNay.minusDays(2);

        if (!khieuNaiRepository.existsById("KN-0003")) {
            PhongHat phong = phongHatRepository.findById("VIP02").orElse(null);
            if (phong != null) {
                PhienPhong phien = phienPhongRepository
                        .findByMaPhienCodeIgnoreCaseAndDangMoTrue("VIP02-3915").orElse(null);
                NhanVien nvGui = nhanVienRepository.findById("NV02").orElse(null);
                KhieuNai kn = new KhieuNai();
                kn.setMaKN("KN-0003");
                kn.setThoiGianGui(homNay.atTime(20, 5));
                kn.setNoiDung("Khách phản ánh phiếu DV-0005 chỉ khui dùng 4 lon Bia Tiger "
                        + "(trả lại 2 lon nguyên chưa khui), đề nghị giảm từ 6 xuống 4 lon.");
                kn.setDeXuatGioRa(LocalTime.of(21, 30));
                kn.setGioRaDuyet(null);
                kn.setTrangThai("Chờ xử lý");
                kn.setPhanHoiQuanLy(null);
                kn.setThoiGianXuLy(null);
                kn.setPhongHat(phong);
                kn.setPhienPhong(phien);
                kn.setNhanVienGui(nvGui);
                kn.setQuanLyXuLy(null);
                khieuNaiRepository.save(kn);

                for (ChiTietGoiDichVu ct : chiTietGoiDichVuRepository
                        .findByPhieuGoiDichVu_MaPhieuGoi("DV-0005")) {
                    ChiTietKhieuNai ctk = new ChiTietKhieuNai();
                    ctk.setKhieuNai(kn);
                    ctk.setChiTietGoiDichVu(ct);
                    ctk.setDichVu(ct.getDichVu());
                    ctk.setSlCu(ct.getSoLuong());
                    String maDV = ct.getDichVu() == null ? "" : ct.getDichVu().getMaDichVu();
                    ctk.setSlDeXuat("DV03".equals(maDV) ? 4 : ct.getSoLuong());
                    ctk.setSlDuyet(null);
                    chiTietKhieuNaiRepository.save(ctk);
                }
            }
        }

        if (!khieuNaiRepository.existsById("KN-0002")) {
            PhongHat phong = phongHatRepository.findById("VIP01").orElse(null);
            if (phong != null) {
                KhieuNai kn = new KhieuNai();
                kn.setMaKN("KN-0002");
                kn.setThoiGianGui(homQua.atTime(21, 20));
                kn.setNoiDung("Khách báo kết thúc hát lúc 21:30 nhưng phiếu ghi nhầm 21:50.");
                kn.setDeXuatGioRa(LocalTime.of(21, 30));
                kn.setGioRaDuyet(LocalTime.of(21, 30));
                kn.setTrangThai("Đã chấp nhận");
                kn.setPhanHoiQuanLy("Đã đối chiếu giờ đóng phiên phòng trên hệ thống, đồng ý chốt 21:30 (2.5 giờ).");
                kn.setThoiGianXuLy(homQua.atTime(21, 24));
                kn.setPhongHat(phong);
                kn.setPhienPhong(null);
                kn.setNhanVienGui(nhanVienRepository.findById("NV02").orElse(null));
                kn.setQuanLyXuLy(nhanVienRepository.findById("NV01").orElse(null));
                khieuNaiRepository.save(kn);
            }
        }

        if (!khieuNaiRepository.existsById("KN-0001")) {
            PhongHat phong = phongHatRepository.findById("L01").orElse(null);
            if (phong != null) {
                KhieuNai kn = new KhieuNai();
                kn.setMaKN("KN-0001");
                kn.setThoiGianGui(haiNgayTruoc.atTime(22, 25));
                kn.setNoiDung("Khách thắc mắc số lượng 2 phần Khô mực nướng bơ trên phiếu DV-0002.");
                kn.setDeXuatGioRa(LocalTime.of(22, 30));
                kn.setGioRaDuyet(null);
                kn.setTrangThai("Đã từ chối");
                kn.setPhanHoiQuanLy("Phiếu gọi online từ tài khoản khách lúc 20:00 đã xác nhận giao đủ 2 đĩa tại bàn.");
                kn.setThoiGianXuLy(haiNgayTruoc.atTime(22, 28));
                kn.setPhongHat(phong);
                kn.setPhienPhong(null);
                kn.setNhanVienGui(nhanVienRepository.findById("NV03").orElse(null));
                kn.setQuanLyXuLy(nhanVienRepository.findById("NV01").orElse(null));
                khieuNaiRepository.save(kn);
            }
        }
    }

    /** Seed 8 hóa đơn lịch sử HD-0011..HD-0018 khớp dữ liệu mẫu. */
    private void seedHoaDon() {
        LocalDate homNay = LocalDate.now();
        LocalDate homQua = homNay.minusDays(1);
        LocalDate haiNgayTruoc = homNay.minusDays(2);
        LocalDate baNgayTruoc = homNay.minusDays(3);
        LocalDate bonNgayTruoc = homNay.minusDays(4);

        taoHoaDonMau("HD-0018", homQua, "VIP01", "TV-0211", "19:00", "21:30", "2.5",
                "625000", "270000", "89500", "200000", "605500", "Chuyển khoản/QR", "FT2612158821", 60, "NV02",
                new String[][]{{"Bia Heineken (lon)", "6", "25000"}, {"Đĩa trái cây lớn", "1", "120000"}});
        taoHoaDonMau("HD-0017", homQua, "P03", "TV-0254", "18:00", "20:00", "2.0",
                "300000", "165000", "23250", "100000", "341750", "Tiền mặt", "", 34, "NV03",
                new String[][]{{"Bia Tiger (lon)", "6", "20000"}, {"Khoai tây chiên", "1", "45000"}});
        taoHoaDonMau("HD-0016", haiNgayTruoc, "L01", "TV-0360", "19:30", "22:30", "3.0",
                "780000", "420000", "120000", "250000", "830000", "Chuyển khoản/QR", "FT2612147102", 83, "NV03",
                new String[][]{{"Bia Tiger (lon)", "10", "20000"}, {"Khô mực nướng bơ", "2", "110000"}});
        taoHoaDonMau("HD-0015", haiNgayTruoc, "P04", "TV-0290", "15:00", "16:40", "1.75",
                "262500", "115000", "0", "0", "377500", "Tiền mặt", "", 37, "NV02",
                new String[][]{{"Trà đào cam sả", "2", "35000"}, {"Khoai tây chiên", "1", "45000"}});
        taoHoaDonMau("HD-0014", baNgayTruoc, "P01", "TV-0102", "18:00", "19:25", "1.5",
                "180000", "95000", "13750", "0", "261250", "Chuyển khoản/QR", "FT2612138812", 26, "NV02",
                new String[][]{{"Nước suối (chai)", "5", "10000"}, {"Khoai tây chiên", "1", "45000"}});
        taoHoaDonMau("HD-0013", baNgayTruoc, "VIP02", "TV-0345", "20:00", "22:00", "2.0",
                "600000", "330000", "93000", "200000", "637000", "Chuyển khoản/QR", "FT2612124409", 63, "NV03",
                new String[][]{{"Bia Heineken (lon)", "8", "25000"}, {"Khô bò vắt chanh", "1", "85000"}, {"Khoai tây chiên", "1", "45000"}});
        taoHoaDonMau("HD-0012", bonNgayTruoc, "P02", "TV-0312", "14:00", "16:00", "2.0",
                "240000", "105000", "17250", "0", "327750", "Tiền mặt", "", 32, "NV02",
                new String[][]{{"Trà đào cam sả", "3", "35000"}});
        taoHoaDonMau("HD-0011", bonNgayTruoc, "VIP01", "TV-0088", "19:00", "21:00", "2.0",
                "500000", "200000", "0", "100000", "600000", "Tiền mặt", "", 60, "NV02",
                new String[][]{{"Bia Tiger (lon)", "4", "20000"}, {"Đĩa trái cây lớn", "1", "120000"}});
    }

    private void taoHoaDonMau(String maHD, LocalDate ngayLap, String maPhong, String maKH,
                               String gioVao, String gioRa, String soGio,
                               String tienGioHat, String tienDichVu, String tienUuDai,
                               String tienCoc, String tongTien, String phuongThuc, String maGiaoDich,
                               int diemCong, String maNV, String[][] items) {
        if (hoaDonRepository.existsById(maHD)) {
            return;
        }
        PhongHat phong = phongHatRepository.findById(maPhong).orElse(null);
        if (phong == null) {
            return;
        }
        NhanVien nv = nhanVienRepository.findById(maNV).orElse(null);
        KhachHang kh = khachHangRepository.findById(maKH).orElse(null);
        LocalTime vao = LocalTime.parse(gioVao);
        LocalTime ra = LocalTime.parse(gioRa);

        HoaDon hd = new HoaDon();
        hd.setMaHoaDon(maHD);
        hd.setNgayLap(ngayLap);
        hd.setGioVao(vao);
        hd.setGioRa(ra);
        hd.setSoGioLamTron(new BigDecimal(soGio));
        hd.setTienGioHat(new BigDecimal(tienGioHat));
        hd.setTienDichVu(new BigDecimal(tienDichVu));
        hd.setTienUuDai(new BigDecimal(tienUuDai));
        hd.setTienCoc(new BigDecimal(tienCoc));
        hd.setTongTien(new BigDecimal(tongTien));
        hd.setDiemCong(diemCong);
        hd.setTrangThai("Đã thanh toán");
        hd.setPhongHat(phong);
        hd.setPhienPhong(null);
        hd.setPhieuDatPhong(null);
        hd.setKhachHang(kh);
        hd.setUuDai(uuDaiRepository.findById("KM00").orElse(null));
        hd.setNhanVienLap(nv);
        hoaDonRepository.save(hd);

        ChiTietHoaDon dongGio = new ChiTietHoaDon();
        dongGio.setHoaDon(hd);
        dongGio.setLoaiChiTiet("GIO_HAT");
        dongGio.setNoiDung("Tiền giờ hát " + gioVao + " - " + gioRa
                + " (" + new BigDecimal(soGio).stripTrailingZeros().toPlainString() + " giờ)");
        dongGio.setSoLuong(new BigDecimal(soGio));
        BigDecimal thoiLuong = new BigDecimal(soGio);
        dongGio.setDonGia(thoiLuong.signum() == 0
                ? new BigDecimal(tienGioHat)
                : new BigDecimal(tienGioHat).divide(thoiLuong, 0, java.math.RoundingMode.HALF_UP));
        dongGio.setThanhTien(new BigDecimal(tienGioHat));
        chiTietHoaDonRepository.save(dongGio);

        for (String[] it : items) {
            BigDecimal soLuong = new BigDecimal(it[1]);
            BigDecimal donGia = new BigDecimal(it[2]);
            ChiTietHoaDon ct = new ChiTietHoaDon();
            ct.setHoaDon(hd);
            ct.setLoaiChiTiet("DICH_VU");
            ct.setNoiDung(it[0]);
            ct.setSoLuong(soLuong);
            ct.setDonGia(donGia);
            ct.setThanhTien(soLuong.multiply(donGia));
            chiTietHoaDonRepository.save(ct);
        }

        ThanhToan tt = new ThanhToan();
        tt.setHoaDon(hd);
        tt.setThoiGianTT(ngayLap.atTime(ra));
        tt.setSoTien(new BigDecimal(tongTien));
        tt.setPhuongThuc(phuongThuc);
        tt.setMaGiaoDich(maGiaoDich == null || maGiaoDich.isEmpty() ? null : maGiaoDich);
        tt.setTrangThai("Thành công");
        thanhToanRepository.save(tt);
    }

    private void seedRbac() {
        createIfMissing(nhomChucNangRepository, 1,
                new NhomChucNang(1, "Vận hành quán", "Nhân viên", 1));
        createIfMissing(nhomChucNangRepository, 2,
                new NhomChucNang(2, "Giám sát & Phê duyệt", "Quản lý", 2));
        createIfMissing(nhomChucNangRepository, 3,
                new NhomChucNang(3, "Quản trị hệ thống", "Quản lý", 3));

        NhomChucNang vanHanh = nhomChucNangRepository.findById(1).orElseThrow();
        NhomChucNang giamSat = nhomChucNangRepository.findById(2).orElseThrow();
        NhomChucNang quanTri = nhomChucNangRepository.findById(3).orElseThrow();

        // Nhóm 1: Vận hành quán (Nhân viên)
        createIfMissing(chucNangRepository, "MH06",
                new ChucNang("MH06", vanHanh, "Sơ đồ phòng", "/so-do-phong", "🎤", null, 1));
        createIfMissing(chucNangRepository, "MH07",
                new ChucNang("MH07", vanHanh, "Đặt phòng", "/dat-phong", "📅", "pendingBookings", 2));
        createIfMissing(chucNangRepository, "MH08",
                new ChucNang("MH08", vanHanh, "Gọi dịch vụ", "/goi-dich-vu", "🍹", "pendingOrders", 3));
        createIfMissing(chucNangRepository, "MH09",
                new ChucNang("MH09", vanHanh, "Thanh toán & Hóa đơn", "/thanh-toan", "💳", null, 4));
        createIfMissing(chucNangRepository, "MH11",
                new ChucNang("MH11", vanHanh, "Yêu cầu nhập hàng", "/nhap-hang", "📦", null, 5));

        // Nhóm 2: Giám sát & Phê duyệt (Quản lý)
        createIfMissing(chucNangRepository, "MH10",
                new ChucNang("MH10", giamSat, "Xử lý khiếu nại", "/quan-ly-khieu-nai", "⚖️", "pendingComplaints", 1));
        createIfMissing(chucNangRepository, "MH12",
                new ChucNang("MH12", giamSat, "Duyệt phiếu nhập hàng", "/quan-ly-duyet-kho", "📋", "pendingImports", 2));

        // Nhóm 3: Quản trị hệ thống (Quản lý)
        createIfMissing(chucNangRepository, "MH13",
                new ChucNang("MH13", quanTri, "Quản lý phòng", "/quan-ly-phong", "🚪", null, 1));
        createIfMissing(chucNangRepository, "MH14",
                new ChucNang("MH14", quanTri, "Quản lý dịch vụ", "/quan-ly-dich-vu", "🍽️", null, 2));
        createIfMissing(chucNangRepository, "MH15",
                new ChucNang("MH15", quanTri, "Quản lý tài khoản", "/quan-ly-tai-khoan", "👥", null, 3));
        createIfMissing(chucNangRepository, "MH16",
                new ChucNang("MH16", quanTri, "Báo cáo thống kê", "/bao-cao", "📊", null, 4));

        // Ma trận PHANQUYEN: NHAN_VIEN (MaNhom=2) chỉ vận hành quán
        taoQuyen(2, "MH06", true, true);
        taoQuyen(2, "MH07", true, true);
        taoQuyen(2, "MH08", true, true);
        taoQuyen(2, "MH09", true, true);
        taoQuyen(2, "MH11", true, true);

        // Ma trận PHANQUYEN: QUAN_LY (MaNhom=3) giám sát (MH06 chỉ xem) & quản trị
        taoQuyen(3, "MH06", true, false);
        taoQuyen(3, "MH10", true, true);
        taoQuyen(3, "MH12", true, true);
        taoQuyen(3, "MH13", true, true);
        taoQuyen(3, "MH14", true, true);
        taoQuyen(3, "MH15", true, true);
        taoQuyen(3, "MH16", true, true);
    }

    private void taoQuyen(Integer maNhom, String maCN, boolean quyenXem, boolean quyenThaoTac) {
        PhanQuyenId id = new PhanQuyenId(maNhom, maCN);
        if (!phanQuyenRepository.existsById(id)) {
            NhomNguoiDung nhom = nhomNguoiDungRepository.findById(maNhom).orElseThrow();
            ChucNang cn = chucNangRepository.findById(maCN).orElseThrow();
            phanQuyenRepository.save(new PhanQuyen(id, nhom, cn, quyenXem, quyenThaoTac));
        }
    }

    private void seedPhieuNhapHang() {
        LocalDate homNay = LocalDate.now();
        taoPhieuNhapMau("NH-0016", homNay.atTime(17, 15), "Công ty TNHH Giải Khát Sài Gòn", "DG-2026-0916",
                "Nguyễn Văn Giao", "Khớp", "Chờ duyệt", "Bổ sung khẩn mặt hàng Coca-Cola đang hết tồn",
                "NV02", null, null, null,
                new String[][]{{"DV09", "48", "11000", null}});
        taoPhieuNhapMau("NH-0015", homNay.atTime(15, 30), "Tổng Kho Bia & Nước Ngọt Miền Nam", "DG-2026-0915",
                "Trần Văn Vận", "Khớp", "Chờ duyệt", "Bổ sung Bia Tiger và Khô bò sắp hết",
                "NV02", null, null, null,
                new String[][]{{"DV03", "48", "18000", null}, {"DV07", "20", "40000", null}});
        taoPhieuNhapMau("NH-0014", homNay.minusDays(1).atTime(10, 0), "Nhà phân phối Bia Heineken VN", "DG-2026-0914",
                "Lê Minh Tài", "Khớp", "Đã nhập kho", "Nhập định kỳ đầu tuần",
                "NV02", "NV01", homNay.minusDays(1).atTime(10, 45), "Đã đối chiếu hóa đơn đỏ.",
                new String[][]{{"DV04", "48", "21000", null}, {"DV01", "60", "6000", null}});
        taoPhieuNhapMau("NH-0013", homNay.minusDays(3).atTime(14, 20), "Nông sản Tươi Sạch Đà Lạt", "DG-2026-0913",
                "Phạm Thị Lan", "Khớp", "Đã nhập kho", "Trái cây tươi phục vụ cuối tuần",
                "NV03", "NV01", homNay.minusDays(3).atTime(15, 0), "Hàng tươi đạt chất lượng.",
                new String[][]{{"DV06", "15", "65000", null}, {"DV05", "36", "12000", null}});
        taoPhieuNhapMau("NH-0012", homNay.minusDays(5).atTime(9, 10), "Công ty Thực Phẩm Nhanh HCM", "DG-2026-0912",
                "Võ Quang Huy", "Chênh lệch", "Từ chối duyệt", "Đơn giá nhập tăng bất thường",
                "NV02", "NV01", homNay.minusDays(5).atTime(9, 50), "Đơn giá vượt mức hợp đồng 15%, đề nghị NCC báo giá lại.",
                new String[][]{{"DV02", "30", "32000", "Chênh giá +4.000đ"}});
        taoPhieuNhapMau("NH-0011", homNay.minusDays(7).atTime(16, 0), "Nhà phân phối Đồ Ăn Vặt An Phú", "DG-2026-0911",
                "Ngô Bảo Nam", "Khớp", "Đã nhập kho", "Nhập kho hạt hướng dương và mực xé",
                "NV03", "NV01", homNay.minusDays(7).atTime(16, 30), "Đã duyệt nhập đủ số lượng.",
                new String[][]{{"DV08", "25", "22000", null}, {"DV10", "40", "10000", null}});
    }

    private void taoPhieuNhapMau(String maPhieu, LocalDateTime ngayLap, String ncc, String maDonGiao,
                                 String nguoiGiao, String doiChieu, String trangThai, String ghiChu,
                                 String maNVLap, String maQLDuyet, LocalDateTime thoiGianDuyet, String lyDoPhanHoi,
                                 String[][] items) {
        if (phieuNhapHangRepository.existsById(maPhieu)) {
            return;
        }
        NhanVien nvLap = nhanVienRepository.findById(maNVLap).orElse(null);
        if (nvLap == null) {
            return;
        }
        NhanVien qlDuyet = maQLDuyet != null ? nhanVienRepository.findById(maQLDuyet).orElse(null) : null;

        PhieuNhapHang pn = new PhieuNhapHang();
        pn.setMaPhieuNhap(maPhieu);
        pn.setNgayLap(ngayLap);
        pn.setNhaCungCapTen(ncc);
        pn.setMaDonGiaoHang(maDonGiao);
        pn.setNguoiGiao(nguoiGiao);
        pn.setDoiChieu(doiChieu);
        pn.setTrangThai(trangThai);
        pn.setGhiChu(ghiChu);
        pn.setNhanVienLap(nvLap);
        pn.setQuanLyDuyet(qlDuyet);
        pn.setThoiGianDuyet(thoiGianDuyet);
        pn.setLyDoPhanHoi(lyDoPhanHoi);

        BigDecimal tongTien = BigDecimal.ZERO;
        for (String[] item : items) {
            int sl = Integer.parseInt(item[1]);
            BigDecimal gia = new BigDecimal(item[2]);
            tongTien = tongTien.add(gia.multiply(BigDecimal.valueOf(sl)));
        }
        pn.setTongTienNhap(tongTien);
        phieuNhapHangRepository.save(pn);

        for (String[] item : items) {
            DichVu dv = dichVuRepository.findById(item[0]).orElse(null);
            if (dv == null) {
                continue;
            }
            int sl = Integer.parseInt(item[1]);
            BigDecimal gia = new BigDecimal(item[2]);
            ChiTietPhieuNhap ct = new ChiTietPhieuNhap();
            ct.setPhieuNhapHang(pn);
            ct.setDichVu(dv);
            ct.setSoLuong(sl);
            ct.setDonGiaNhap(gia);
            ct.setChenhLech(item[3]);
            ct.setThanhTien(gia.multiply(BigDecimal.valueOf(sl)));
            chiTietPhieuNhapRepository.save(ct);
        }
    }

    private <T, ID> void createIfMissing(org.springframework.data.repository.CrudRepository<T, ID> repository,
                                         ID id, T entity) {
        if (!repository.existsById(id)) {
            repository.save(entity);
        }
    }
}
