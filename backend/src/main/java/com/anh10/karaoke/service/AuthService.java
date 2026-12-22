package com.anh10.karaoke.service;

import com.anh10.karaoke.dto.AuthResponse;
import com.anh10.karaoke.dto.CustomerRegisterRequest;
import com.anh10.karaoke.dto.LoginRequest;
import com.anh10.karaoke.entity.KhachHang;
import com.anh10.karaoke.entity.NhomNguoiDung;
import com.anh10.karaoke.entity.PhienDangNhap;
import com.anh10.karaoke.entity.TaiKhoan;
import com.anh10.karaoke.exception.ApiException;
import com.anh10.karaoke.repository.KhachHangRepository;
import com.anh10.karaoke.repository.MasterRepositories.HangThanhVienRepository;
import com.anh10.karaoke.repository.MasterRepositories.NhomNguoiDungRepository;
import com.anh10.karaoke.repository.PhienDangNhapRepository;
import com.anh10.karaoke.repository.TaiKhoanRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class AuthService {

    private static final long SESSION_DAYS = 7;

    private static final int MA_KHACH_HANG_MAX = 9999;

    private final TaiKhoanRepository taiKhoanRepository;
    private final PhienDangNhapRepository phienDangNhapRepository;
    private final KhachHangRepository khachHangRepository;
    private final NhomNguoiDungRepository nhomNguoiDungRepository;
    private final HangThanhVienRepository hangThanhVienRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(TaiKhoanRepository taiKhoanRepository,
                       PhienDangNhapRepository phienDangNhapRepository,
                       KhachHangRepository khachHangRepository,
                       NhomNguoiDungRepository nhomNguoiDungRepository,
                       HangThanhVienRepository hangThanhVienRepository,
                       PasswordEncoder passwordEncoder) {
        this.taiKhoanRepository = taiKhoanRepository;
        this.phienDangNhapRepository = phienDangNhapRepository;
        this.khachHangRepository = khachHangRepository;
        this.nhomNguoiDungRepository = nhomNguoiDungRepository;
        this.hangThanhVienRepository = hangThanhVienRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public AuthResponse dangNhap(LoginRequest req) {
        String username = req.getUsername() == null ? "" : req.getUsername().trim();
        String portal = req.getPortal() == null ? "INTERNAL" : req.getPortal();

        TaiKhoan tk = taiKhoanRepository.findByTenDangNhap(username)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED,
                        "Sai tên đăng nhập hoặc mật khẩu."));

        String role = tk.getNhomNguoiDung() != null ? tk.getNhomNguoiDung().getMaVaiTro() : null;

        // Kiểm tra đúng cổng đăng nhập
        boolean isCustomer = "KHACH_HANG".equals(role);
        if ("CUSTOMER".equals(portal) && !isCustomer) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Tài khoản nội bộ không thể đăng nhập ở cổng Khách hàng.");
        }
        if ("INTERNAL".equals(portal) && isCustomer) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Tài khoản Khách hàng không thể đăng nhập ở cổng Nội bộ.");
        }

        // Kiểm tra trạng thái tài khoản
        if (!"Hoạt động".equals(tk.getTrangThai())) {
            throw new ApiException(HttpStatus.FORBIDDEN,
                    "Tài khoản đã bị khóa. Vui lòng liên hệ Quản lý.");
        }

        // Đối chiếu mật khẩu BCrypt
        if (req.getPassword() == null || !passwordEncoder.matches(req.getPassword(), tk.getMatKhauHash())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Sai tên đăng nhập hoặc mật khẩu.");
        }

        return taoPhien(tk);
    }

    @Transactional
    public AuthResponse dangKyKhachHang(CustomerRegisterRequest req) {
        String soDienThoai = req.getSoDienThoai() == null ? "" : req.getSoDienThoai().trim();
        String hoTen = req.getHoTen() == null ? "" : req.getHoTen().trim();
        String email = req.getEmail() == null ? "" : req.getEmail().trim();

        if (taiKhoanRepository.existsByTenDangNhap(soDienThoai)) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Số điện thoại " + soDienThoai
                            + " đã có tài khoản. Vui lòng chuyển sang tab Khách hàng để đăng nhập.");
        }

        // Tìm hồ sơ khách hàng cũ theo SĐT (khách từng đặt tại quầy) để kế thừa hạng & điểm
        KhachHang khachHang = khachHangRepository.findBySoDienThoai(soDienThoai).orElse(null);
        if (khachHang == null) {
            khachHang = new KhachHang();
            khachHang.setMaKH(sinhMaKhachHang());
            khachHang.setHoTen(hoTen);
            khachHang.setSoDienThoai(soDienThoai);
            khachHang.setEmail(email.isEmpty() ? null : email);
            khachHang.setHangThanhVien(hangThanhVienRepository.findById("THUONG")
                    .orElseThrow(() -> new ApiException(HttpStatus.INTERNAL_SERVER_ERROR,
                            "Chưa có hạng thành viên THUONG trong hệ thống.")));
            khachHang.setDiemTichLuy(0);
            khachHang = khachHangRepository.save(khachHang);
        }

        NhomNguoiDung nhomKhach = nhomNguoiDungRepository.findById(1)
                .orElseThrow(() -> new ApiException(HttpStatus.INTERNAL_SERVER_ERROR,
                        "Chưa có nhóm người dùng KHACH_HANG trong hệ thống."));

        TaiKhoan tk = new TaiKhoan();
        tk.setMaTaiKhoan(sinhMaTaiKhoan());
        tk.setTenDangNhap(soDienThoai);
        tk.setMatKhauHash(passwordEncoder.encode(req.getMatKhau()));
        tk.setTrangThai("Hoạt động");
        tk.setNhomNguoiDung(nhomKhach);
        tk.setKhachHang(khachHang);
        tk = taiKhoanRepository.save(tk);

        return taoPhien(tk);
    }

    private String sinhMaKhachHang() {
        int max = khachHangRepository.findTopByMaKHStartingWithOrderByMaKHDesc("TV-")
                .map(kh -> {
                    try {
                        return Integer.parseInt(kh.getMaKH().substring(3));
                    } catch (NumberFormatException ex) {
                        return 0;
                    }
                })
                .orElse(0);
        int next = Math.min(max + 1, MA_KHACH_HANG_MAX);
        return String.format("TV-%04d", next);
    }

    private String sinhMaTaiKhoan() {
        int max = taiKhoanRepository.findTopByMaTaiKhoanStartingWithOrderByMaTaiKhoanDesc("TK")
                .map(tk -> {
                    try {
                        return Integer.parseInt(tk.getMaTaiKhoan().substring(2));
                    } catch (NumberFormatException ex) {
                        return 0;
                    }
                })
                .orElse(0);
        return String.format("TK%02d", max + 1);
    }

    private AuthResponse taoPhien(TaiKhoan tk) {
        LocalDateTime now = LocalDateTime.now();
        PhienDangNhap phien = new PhienDangNhap();
        phien.setTaiKhoan(tk);
        phien.setToken(UUID.randomUUID().toString());
        phien.setTaoLuc(now);
        phien.setHetHanLuc(now.plusDays(SESSION_DAYS));
        phienDangNhapRepository.save(phien);
        return AuthResponse.from(tk, phien.getToken());
    }

    @Transactional
    public void dangXuat(String token) {
        if (token != null && !token.isEmpty()) {
            phienDangNhapRepository.deleteByToken(token);
        }
    }

    public AuthResponse layThongTinPhienHienTai(String token) {
        PhienDangNhap phien = phienDangNhapRepository.findByToken(token)
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED,
                        "Phiên đăng nhập không tồn tại hoặc đã hết hạn."));
        return AuthResponse.from(phien.getTaiKhoan(), phien.getToken());
    }
}
