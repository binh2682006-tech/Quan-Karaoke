package com.anh10.karaoke.service;

import com.anh10.karaoke.dto.AuthResponse;
import com.anh10.karaoke.dto.CreateStaffAccountRequest;
import com.anh10.karaoke.dto.ThamSoUpdateDto;
import com.anh10.karaoke.entity.NhanVien;
import com.anh10.karaoke.entity.NhatKy;
import com.anh10.karaoke.entity.NhomNguoiDung;
import com.anh10.karaoke.entity.TaiKhoan;
import com.anh10.karaoke.entity.ThamSo;
import com.anh10.karaoke.exception.ApiException;
import com.anh10.karaoke.repository.MasterRepositories.NhomNguoiDungRepository;
import com.anh10.karaoke.repository.MasterRepositories.ThamSoRepository;
import com.anh10.karaoke.repository.NhanVienRepository;
import com.anh10.karaoke.repository.PhienDangNhapRepository;
import com.anh10.karaoke.repository.TaiKhoanRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class QuanLyHeThongService {

    private final TaiKhoanRepository taiKhoanRepository;
    private final NhanVienRepository nhanVienRepository;
    private final NhomNguoiDungRepository nhomNguoiDungRepository;
    private final PhienDangNhapRepository phienDangNhapRepository;
    private final ThamSoRepository thamSoRepository;
    private final ThamSoService thamSoService;
    private final NhatKyService nhatKyService;
    private final PasswordEncoder passwordEncoder;

    public QuanLyHeThongService(TaiKhoanRepository taiKhoanRepository,
                                NhanVienRepository nhanVienRepository,
                                NhomNguoiDungRepository nhomNguoiDungRepository,
                                PhienDangNhapRepository phienDangNhapRepository,
                                ThamSoRepository thamSoRepository,
                                ThamSoService thamSoService,
                                NhatKyService nhatKyService,
                                PasswordEncoder passwordEncoder) {
        this.taiKhoanRepository = taiKhoanRepository;
        this.nhanVienRepository = nhanVienRepository;
        this.nhomNguoiDungRepository = nhomNguoiDungRepository;
        this.phienDangNhapRepository = phienDangNhapRepository;
        this.thamSoRepository = thamSoRepository;
        this.thamSoService = thamSoService;
        this.nhatKyService = nhatKyService;
        this.passwordEncoder = passwordEncoder;
    }

    public List<Map<String, Object>> danhSachTaiKhoan(String role) {
        String loc = role == null ? "" : role.trim().toUpperCase();
        return taiKhoanRepository.findAll().stream()
                .filter(tk -> loc.isEmpty() || "ALL".equals(loc)
                        || (tk.getNhomNguoiDung() != null
                        && loc.equalsIgnoreCase(tk.getNhomNguoiDung().getMaVaiTro())))
                .sorted((a, b) -> a.getMaTaiKhoan().compareToIgnoreCase(b.getMaTaiKhoan()))
                .map(this::toAccountMap)
                .toList();
    }

    @Transactional
    public Map<String, Object> taoTaiKhoanNhanSu(CreateStaffAccountRequest req, AuthResponse user) {
        String tenDN = req.getTenDangNhap().trim();
        if (taiKhoanRepository.existsByTenDangNhap(tenDN)) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Tên đăng nhập đã tồn tại (RB01): " + tenDN);
        }
        String maNV = req.getMaNV().trim().toUpperCase();
        if (taiKhoanRepository.existsByNhanVien_MaNV(maNV)) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Nhân viên " + maNV + " đã được cấp tài khoản khác (RB02).");
        }
        String vaiTro = req.getVaiTro().trim().toUpperCase();
        if (!"NHAN_VIEN".equals(vaiTro) && !"QUAN_LY".equals(vaiTro)) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Vai trò nhân sự chỉ chấp nhận NHAN_VIEN hoặc QUAN_LY.");
        }
        int maNhom = "QUAN_LY".equals(vaiTro) ? 3 : 2;
        NhomNguoiDung nhom = nhomNguoiDungRepository.findById(maNhom)
                .orElseThrow(() -> new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Thiếu nhóm người dùng."));

        NhanVien nv = nhanVienRepository.findById(maNV).orElseGet(() -> {
            NhanVien moi = new NhanVien(
                    maNV,
                    req.getHoTen().trim(),
                    req.getSoDienThoai() != null ? req.getSoDienThoai().trim() : "",
                    "QUAN_LY".equals(vaiTro) ? "Quản lý" : "Nhân viên",
                    LocalDate.now()
            );
            return nhanVienRepository.save(moi);
        });

        String maTK = sinhMaTaiKhoan();
        TaiKhoan tk = new TaiKhoan(
                maTK, tenDN, passwordEncoder.encode(req.getMatKhau()),
                "Hoạt động", nhom, nv, null
        );
        taiKhoanRepository.save(tk);

        nhatKyService.ghi(user, "TAO_TAI_KHOAN", "TAIKHOAN", maTK,
                "Tạo tài khoản " + tenDN + " (" + vaiTro + ") cho " + nv.getMaNV() + " - " + nv.getHoTen());
        return toAccountMap(tk);
    }

    @Transactional
    public Map<String, Object> khoaMoTaiKhoan(String maTK, AuthResponse user) {
        TaiKhoan tk = taiKhoanRepository.findById(maTK)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Không tìm thấy tài khoản: " + maTK));

        if (user != null && maTK.equals(user.getMaTaiKhoan())) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Không thể tự khóa tài khoản Quản lý đang đăng nhập của chính bạn.");
        }

        boolean dangHoatDong = "Hoạt động".equals(tk.getTrangThai());
        String trangThaiMoi = dangHoatDong ? "Đã khóa" : "Hoạt động";
        tk.setTrangThai(trangThaiMoi);
        taiKhoanRepository.save(tk);

        if (dangHoatDong) {
            phienDangNhapRepository.deleteByTaiKhoan_MaTaiKhoan(maTK);
        }

        nhatKyService.ghi(user, dangHoatDong ? "KHOA_TAI_KHOAN" : "MO_KHOA_TAI_KHOAN",
                "TAIKHOAN", maTK,
                "Tài khoản " + tk.getTenDangNhap() + ": " + (dangHoatDong ? "Hoạt động -> Đã khóa (đã thu hồi phiên)" : "Đã khóa -> Hoạt động"));
        return toAccountMap(tk);
    }

    @Transactional
    public Map<String, Object> capLaiMatKhau(String maTK, String matKhauMoi, AuthResponse user) {
        TaiKhoan tk = taiKhoanRepository.findById(maTK)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Không tìm thấy tài khoản: " + maTK));
        String mk = (matKhauMoi == null || matKhauMoi.isBlank()) ? "123456" : matKhauMoi.trim();
        if (mk.length() < 6) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Mật khẩu mới phải có ít nhất 6 ký tự.");
        }
        tk.setMatKhauHash(passwordEncoder.encode(mk));
        taiKhoanRepository.save(tk);
        phienDangNhapRepository.deleteByTaiKhoan_MaTaiKhoan(maTK);

        nhatKyService.ghi(user, "CAP_LAI_MAT_KHAU", "TAIKHOAN", maTK,
                "Đã cấp lại mật khẩu và thu hồi phiên cũ của " + tk.getTenDangNhap());

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("message", "Đã cấp lại mật khẩu thành công cho tài khoản " + tk.getTenDangNhap() + ".");
        res.put("maTaiKhoan", maTK);
        return res;
    }

    public List<ThamSo> danhSachThamSo() {
        return thamSoService.getAll();
    }

    @Transactional
    public ThamSo capNhatThamSo(ThamSoUpdateDto req, AuthResponse user) {
        if (req.getGiaTri() == null || req.getGiaTri().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Giá trị tham số phải lớn hơn 0 (RB26).");
        }
        ThamSo ts = thamSoRepository.findById(req.getMaTS())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND,
                        "Không tìm thấy tham số: " + req.getMaTS()));
        BigDecimal cu = ts.getGiaTri();
        ts.setGiaTri(req.getGiaTri());
        if (req.getGhiChu() != null) {
            ts.setGhiChu(req.getGhiChu().trim());
        }
        thamSoRepository.save(ts);

        nhatKyService.ghi(user, "CAP_NHAT_THAM_SO", "THAMSO", ts.getMaTS(),
                ts.getTenTS() + ": " + cu + " -> " + ts.getGiaTri());
        return ts;
    }

    public List<Map<String, Object>> danhSachNhatKy(String hanhDong) {
        List<NhatKy> logs = nhatKyService.traCuu(null, hanhDong, null, null);
        return logs.stream().limit(100).map(nk -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("maNK", nk.getMaNK());
            m.put("tenDangNhap", nk.getTaiKhoan() != null ? nk.getTaiKhoan().getTenDangNhap() : "Hệ thống");
            m.put("hanhDong", nk.getHanhDong());
            m.put("doiTuong", nk.getDoiTuong());
            m.put("maDoiTuong", nk.getMaDoiTuong());
            m.put("chiTiet", nk.getChiTiet());
            m.put("thoiGian", nk.getThoiGian());
            return m;
        }).toList();
    }

    private String sinhMaTaiKhoan() {
        int max = 0;
        for (TaiKhoan tk : taiKhoanRepository.findAll()) {
            try {
                if (tk.getMaTaiKhoan().startsWith("TK")) {
                    int n = Integer.parseInt(tk.getMaTaiKhoan().substring(2));
                    if (n > max) max = n;
                }
            } catch (Exception ignored) {
            }
        }
        return String.format("TK%02d", max + 1);
    }

    private Map<String, Object> toAccountMap(TaiKhoan tk) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("maTaiKhoan", tk.getMaTaiKhoan());
        m.put("tenDangNhap", tk.getTenDangNhap());
        m.put("trangThai", tk.getTrangThai());
        m.put("role", tk.getNhomNguoiDung() != null ? tk.getNhomNguoiDung().getMaVaiTro() : "");
        m.put("tenNhom", tk.getNhomNguoiDung() != null ? tk.getNhomNguoiDung().getTenNhom() : "");
        m.put("maNV", tk.getNhanVien() != null ? tk.getNhanVien().getMaNV() : null);
        m.put("maKH", tk.getKhachHang() != null ? tk.getKhachHang().getMaKH() : null);
        String hoTen = tk.getNhanVien() != null ? tk.getNhanVien().getHoTen()
                : (tk.getKhachHang() != null ? tk.getKhachHang().getHoTen() : tk.getTenDangNhap());
        String sdt = tk.getNhanVien() != null ? tk.getNhanVien().getSoDienThoai()
                : (tk.getKhachHang() != null ? tk.getKhachHang().getSoDienThoai() : "");
        m.put("hoTen", hoTen);
        m.put("soDienThoai", sdt);
        return m;
    }
}
