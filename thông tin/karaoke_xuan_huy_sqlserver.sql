-- =========================================================================
-- KARAOKE XUAN HUY - Microsoft SQL Server (T-SQL) Script
-- Converted from Docker MySQL 8.4 dump (karaoke_xuan_huy_mysql.sql)
-- 30 tables + Primary Keys + Filtered Unique Indexes + Foreign Keys + Data
-- =========================================================================

IF DB_ID(N'karaoke_xuan_huy') IS NULL
BEGIN
    CREATE DATABASE [karaoke_xuan_huy];
END
GO

USE [karaoke_xuan_huy];
GO

-- Drop existing Foreign Keys if re-running script
DECLARE @sql NVARCHAR(MAX) = N'';
SELECT @sql += N'ALTER TABLE ' + QUOTENAME(OBJECT_SCHEMA_NAME(parent_object_id)) + N'.' + QUOTENAME(OBJECT_NAME(parent_object_id)) + N' DROP CONSTRAINT ' + QUOTENAME(name) + N';' + CHAR(13) + CHAR(10)
FROM sys.foreign_keys;
EXEC sp_executesql @sql;
GO

IF OBJECT_ID(N'[dbo].[CHITIETGOIDICHVU]', N'U') IS NOT NULL DROP TABLE [dbo].[CHITIETGOIDICHVU];
CREATE TABLE [dbo].[CHITIETGOIDICHVU] (
    [MaChiTietGoi] INT IDENTITY(1,1) NOT NULL,
    [DonGia] DECIMAL(12,2) NOT NULL,
    [SoLuong] INT NOT NULL,
    [ThanhTien] DECIMAL(12,2) NOT NULL,
    [MaDichVu] NVARCHAR(10) NOT NULL,
    [MaPhieuGoi] NVARCHAR(10) NOT NULL,
    CONSTRAINT [PK_CHITIETGOIDICHVU] PRIMARY KEY ([MaChiTietGoi])
);
GO

IF OBJECT_ID(N'[dbo].[CHITIETHOADON]', N'U') IS NOT NULL DROP TABLE [dbo].[CHITIETHOADON];
CREATE TABLE [dbo].[CHITIETHOADON] (
    [MaChiTietHD] INT IDENTITY(1,1) NOT NULL,
    [DonGia] DECIMAL(12,2) NOT NULL,
    [LoaiChiTiet] NVARCHAR(20) NOT NULL,
    [NoiDung] NVARCHAR(255) NOT NULL,
    [SoLuong] DECIMAL(10,2) NOT NULL,
    [ThanhTien] DECIMAL(12,2) NOT NULL,
    [MaHoaDon] NVARCHAR(10) NOT NULL,
    CONSTRAINT [PK_CHITIETHOADON] PRIMARY KEY ([MaChiTietHD])
);
GO

IF OBJECT_ID(N'[dbo].[CHITIETKHIEUNAI]', N'U') IS NOT NULL DROP TABLE [dbo].[CHITIETKHIEUNAI];
CREATE TABLE [dbo].[CHITIETKHIEUNAI] (
    [MaCTKN] INT IDENTITY(1,1) NOT NULL,
    [SL_Cu] INT NOT NULL,
    [SL_DeXuat] INT NOT NULL,
    [SL_Duyet] INT NULL,
    [MaChiTietGoi] INT NULL,
    [MaDichVu] NVARCHAR(10) NULL,
    [MaKN] NVARCHAR(10) NOT NULL,
    CONSTRAINT [PK_CHITIETKHIEUNAI] PRIMARY KEY ([MaCTKN])
);
GO

IF OBJECT_ID(N'[dbo].[CHITIETPHIEUNHAP]', N'U') IS NOT NULL DROP TABLE [dbo].[CHITIETPHIEUNHAP];
CREATE TABLE [dbo].[CHITIETPHIEUNHAP] (
    [MaChiTietNhap] INT IDENTITY(1,1) NOT NULL,
    [ChenhLech] NVARCHAR(150) NULL,
    [DonGiaNhap] DECIMAL(12,2) NOT NULL,
    [SoLuong] INT NOT NULL,
    [ThanhTien] DECIMAL(14,2) NOT NULL,
    [MaDichVu] NVARCHAR(10) NOT NULL,
    [MaPhieuNhap] NVARCHAR(20) NOT NULL,
    CONSTRAINT [PK_CHITIETPHIEUNHAP] PRIMARY KEY ([MaChiTietNhap])
);
GO

IF OBJECT_ID(N'[dbo].[CHUCNANG]', N'U') IS NOT NULL DROP TABLE [dbo].[CHUCNANG];
CREATE TABLE [dbo].[CHUCNANG] (
    [MaCN] NVARCHAR(10) NOT NULL,
    [BadgeKey] NVARCHAR(50) NULL,
    [DuongDanURL] NVARCHAR(100) NOT NULL,
    [Icon] NVARCHAR(50) NULL,
    [TenMenu] NVARCHAR(100) NOT NULL,
    [ThuTu] INT NOT NULL,
    [MaNhomCN] INT NOT NULL,
    CONSTRAINT [PK_CHUCNANG] PRIMARY KEY ([MaCN])
);
GO

IF OBJECT_ID(N'[dbo].[DICHVU]', N'U') IS NOT NULL DROP TABLE [dbo].[DICHVU];
CREATE TABLE [dbo].[DICHVU] (
    [MaDichVu] NVARCHAR(10) NOT NULL,
    [DonGiaBan] DECIMAL(12,2) NOT NULL,
    [SoLuongTon] INT NOT NULL,
    [TenDichVu] NVARCHAR(100) NOT NULL,
    [TrangThai] NVARCHAR(20) NOT NULL,
    [MaNhomDV] NVARCHAR(20) NOT NULL,
    CONSTRAINT [PK_DICHVU] PRIMARY KEY ([MaDichVu])
);
GO

IF OBJECT_ID(N'[dbo].[HANGTHANHVIEN]', N'U') IS NOT NULL DROP TABLE [dbo].[HANGTHANHVIEN];
CREATE TABLE [dbo].[HANGTHANHVIEN] (
    [MaHang] NVARCHAR(20) NOT NULL,
    [DiemToiThieu] INT NOT NULL,
    [PhanTramGiam] INT NOT NULL,
    [TenHang] NVARCHAR(50) NOT NULL,
    CONSTRAINT [PK_HANGTHANHVIEN] PRIMARY KEY ([MaHang])
);
GO

IF OBJECT_ID(N'[dbo].[HOADON]', N'U') IS NOT NULL DROP TABLE [dbo].[HOADON];
CREATE TABLE [dbo].[HOADON] (
    [MaHoaDon] NVARCHAR(10) NOT NULL,
    [DiemCong] INT NOT NULL,
    [GioRa] TIME NOT NULL,
    [GioVao] TIME NOT NULL,
    [NgayLap] DATE NOT NULL,
    [SoGioLamTron] DECIMAL(6,2) NOT NULL,
    [TienCoc] DECIMAL(12,2) NOT NULL,
    [TienDichVu] DECIMAL(12,2) NOT NULL,
    [TienGioHat] DECIMAL(12,2) NOT NULL,
    [TienUuDai] DECIMAL(12,2) NOT NULL,
    [TongTien] DECIMAL(12,2) NOT NULL,
    [TrangThai] NVARCHAR(20) NOT NULL,
    [MaKH] NVARCHAR(10) NULL,
    [MaNV] NVARCHAR(10) NULL,
    [MaPhienPhong] INT NULL,
    [MaPhieuDat] NVARCHAR(10) NULL,
    [MaPhong] NVARCHAR(10) NOT NULL,
    [MaUuDai] NVARCHAR(20) NULL,
    CONSTRAINT [PK_HOADON] PRIMARY KEY ([MaHoaDon])
);
GO

IF OBJECT_ID(N'[dbo].[KHACHHANG]', N'U') IS NOT NULL DROP TABLE [dbo].[KHACHHANG];
CREATE TABLE [dbo].[KHACHHANG] (
    [MaKH] NVARCHAR(10) NOT NULL,
    [DiemTichLuy] INT NOT NULL,
    [Email] NVARCHAR(100) NULL,
    [HoTen] NVARCHAR(100) NOT NULL,
    [SoDienThoai] NVARCHAR(15) NOT NULL,
    [MaHang] NVARCHAR(20) NOT NULL,
    CONSTRAINT [PK_KHACHHANG] PRIMARY KEY ([MaKH])
);
GO

IF OBJECT_ID(N'[dbo].[KHIEUNAI]', N'U') IS NOT NULL DROP TABLE [dbo].[KHIEUNAI];
CREATE TABLE [dbo].[KHIEUNAI] (
    [MaKN] NVARCHAR(10) NOT NULL,
    [DeXuatGioRa] TIME NULL,
    [GioRaDuyet] TIME NULL,
    [NoiDung] NVARCHAR(500) NOT NULL,
    [PhanHoiQuanLy] NVARCHAR(500) NULL,
    [ThoiGianGui] DATETIME2(6) NOT NULL,
    [ThoiGianXuLy] DATETIME2(6) NULL,
    [TrangThai] NVARCHAR(20) NOT NULL,
    [MaNVGui] NVARCHAR(10) NULL,
    [MaPhienPhong] INT NULL,
    [MaPhong] NVARCHAR(10) NOT NULL,
    [MaNVXuLy] NVARCHAR(10) NULL,
    CONSTRAINT [PK_KHIEUNAI] PRIMARY KEY ([MaKN])
);
GO

IF OBJECT_ID(N'[dbo].[KHUNGGIO]', N'U') IS NOT NULL DROP TABLE [dbo].[KHUNGGIO];
CREATE TABLE [dbo].[KHUNGGIO] (
    [MaKhungGio] NVARCHAR(20) NOT NULL,
    [GioBatDau] NVARCHAR(5) NOT NULL,
    [GioKetThuc] NVARCHAR(5) NOT NULL,
    [HeSoNhan] DECIMAL(4,2) NOT NULL,
    [TenKhungGio] NVARCHAR(100) NOT NULL,
    CONSTRAINT [PK_KHUNGGIO] PRIMARY KEY ([MaKhungGio])
);
GO

IF OBJECT_ID(N'[dbo].[LOAIPHONG]', N'U') IS NOT NULL DROP TABLE [dbo].[LOAIPHONG];
CREATE TABLE [dbo].[LOAIPHONG] (
    [MaLoaiPhong] NVARCHAR(20) NOT NULL,
    [GiaGioChuan] DECIMAL(12,2) NOT NULL,
    [MoTaSucChua] NVARCHAR(100) NULL,
    [TenLoaiPhong] NVARCHAR(50) NOT NULL,
    CONSTRAINT [PK_LOAIPHONG] PRIMARY KEY ([MaLoaiPhong])
);
GO

IF OBJECT_ID(N'[dbo].[NHACUNGCAP]', N'U') IS NOT NULL DROP TABLE [dbo].[NHACUNGCAP];
CREATE TABLE [dbo].[NHACUNGCAP] (
    [MaNCC] NVARCHAR(10) NOT NULL,
    [DiaChi] NVARCHAR(255) NULL,
    [SoDienThoai] NVARCHAR(15) NULL,
    [TenNCC] NVARCHAR(150) NOT NULL,
    CONSTRAINT [PK_NHACUNGCAP] PRIMARY KEY ([MaNCC])
);
GO

IF OBJECT_ID(N'[dbo].[NHANVIEN]', N'U') IS NOT NULL DROP TABLE [dbo].[NHANVIEN];
CREATE TABLE [dbo].[NHANVIEN] (
    [MaNV] NVARCHAR(10) NOT NULL,
    [ChucDanh] NVARCHAR(50) NOT NULL,
    [HoTen] NVARCHAR(100) NOT NULL,
    [NgayVaoLam] DATE NULL,
    [SoDienThoai] NVARCHAR(15) NULL,
    CONSTRAINT [PK_NHANVIEN] PRIMARY KEY ([MaNV])
);
GO

IF OBJECT_ID(N'[dbo].[NHATKY]', N'U') IS NOT NULL DROP TABLE [dbo].[NHATKY];
CREATE TABLE [dbo].[NHATKY] (
    [MaNK] INT IDENTITY(1,1) NOT NULL,
    [ChiTiet] NVARCHAR(MAX) NULL,
    [DoiTuong] NVARCHAR(50) NULL,
    [HanhDong] NVARCHAR(100) NOT NULL,
    [MaDoiTuong] NVARCHAR(30) NULL,
    [ThoiGian] DATETIME2(6) NOT NULL,
    [MaTaiKhoan] NVARCHAR(10) NULL,
    CONSTRAINT [PK_NHATKY] PRIMARY KEY ([MaNK])
);
GO

IF OBJECT_ID(N'[dbo].[NHOMCHUCNANG]', N'U') IS NOT NULL DROP TABLE [dbo].[NHOMCHUCNANG];
CREATE TABLE [dbo].[NHOMCHUCNANG] (
    [MaNhomCN] INT NOT NULL,
    [NhanVaiTro] NVARCHAR(50) NOT NULL,
    [TenNhomCN] NVARCHAR(100) NOT NULL,
    [ThuTu] INT NOT NULL,
    CONSTRAINT [PK_NHOMCHUCNANG] PRIMARY KEY ([MaNhomCN])
);
GO

IF OBJECT_ID(N'[dbo].[NHOMDICHVU]', N'U') IS NOT NULL DROP TABLE [dbo].[NHOMDICHVU];
CREATE TABLE [dbo].[NHOMDICHVU] (
    [MaNhomDV] NVARCHAR(20) NOT NULL,
    [TenNhomDV] NVARCHAR(50) NOT NULL,
    [ThuTu] INT NOT NULL,
    CONSTRAINT [PK_NHOMDICHVU] PRIMARY KEY ([MaNhomDV])
);
GO

IF OBJECT_ID(N'[dbo].[NHOMNGUOIDUNG]', N'U') IS NOT NULL DROP TABLE [dbo].[NHOMNGUOIDUNG];
CREATE TABLE [dbo].[NHOMNGUOIDUNG] (
    [MaNhom] INT NOT NULL,
    [MaVaiTro] NVARCHAR(20) NOT NULL,
    [TenNhom] NVARCHAR(50) NOT NULL,
    CONSTRAINT [PK_NHOMNGUOIDUNG] PRIMARY KEY ([MaNhom])
);
GO

IF OBJECT_ID(N'[dbo].[PHANQUYEN]', N'U') IS NOT NULL DROP TABLE [dbo].[PHANQUYEN];
CREATE TABLE [dbo].[PHANQUYEN] (
    [MaCN] NVARCHAR(10) NOT NULL,
    [MaNhom] INT NOT NULL,
    [QuyenThaoTac] BIT NOT NULL,
    [QuyenXem] BIT NOT NULL,
    CONSTRAINT [PK_PHANQUYEN] PRIMARY KEY ([MaCN], [MaNhom])
);
GO

IF OBJECT_ID(N'[dbo].[PHIENDANGNHAP]', N'U') IS NOT NULL DROP TABLE [dbo].[PHIENDANGNHAP];
CREATE TABLE [dbo].[PHIENDANGNHAP] (
    [MaPhien] BIGINT IDENTITY(1,1) NOT NULL,
    [HetHanLuc] DATETIME2(6) NOT NULL,
    [TaoLuc] DATETIME2(6) NOT NULL,
    [Token] NVARCHAR(64) NOT NULL,
    [MaTaiKhoan] NVARCHAR(10) NOT NULL,
    CONSTRAINT [PK_PHIENDANGNHAP] PRIMARY KEY ([MaPhien])
);
GO

IF OBJECT_ID(N'[dbo].[PHIENPHONG]', N'U') IS NOT NULL DROP TABLE [dbo].[PHIENPHONG];
CREATE TABLE [dbo].[PHIENPHONG] (
    [MaPhienPhong] INT IDENTITY(1,1) NOT NULL,
    [DangMo] BIT NOT NULL,
    [GioRaDuKien] TIME NULL,
    [GioVao] TIME NOT NULL,
    [HangThanhVienSnapshot] NVARCHAR(30) NULL,
    [MaPhienCode] NVARCHAR(20) NOT NULL,
    [TenKhach] NVARCHAR(100) NOT NULL,
    [TienCoc] DECIMAL(12,2) NOT NULL,
    [MaKH] NVARCHAR(10) NULL,
    [MaNV] NVARCHAR(10) NULL,
    [MaPhieuDat] NVARCHAR(10) NULL,
    [MaPhong] NVARCHAR(10) NOT NULL,
    [NgayVao] DATE NULL,
    CONSTRAINT [PK_PHIENPHONG] PRIMARY KEY ([MaPhienPhong])
);
GO

IF OBJECT_ID(N'[dbo].[PHIEUDATPHONG]', N'U') IS NOT NULL DROP TABLE [dbo].[PHIEUDATPHONG];
CREATE TABLE [dbo].[PHIEUDATPHONG] (
    [MaPhieuDat] NVARCHAR(10) NOT NULL,
    [GhiChu] NVARCHAR(255) NULL,
    [GioBatDau] TIME NOT NULL,
    [GioKetThuc] TIME NOT NULL,
    [KenhDat] NVARCHAR(20) NOT NULL,
    [NgayHat] DATE NOT NULL,
    [NgayLap] DATETIME2(6) NOT NULL,
    [SoNguoi] INT NOT NULL,
    [TienCoc] DECIMAL(12,2) NOT NULL,
    [TrangThai] NVARCHAR(20) NOT NULL,
    [XacNhanQua] NVARCHAR(10) NULL,
    [MaKH] NVARCHAR(10) NOT NULL,
    [MaNV] NVARCHAR(10) NULL,
    [MaPhong] NVARCHAR(10) NOT NULL,
    CONSTRAINT [PK_PHIEUDATPHONG] PRIMARY KEY ([MaPhieuDat])
);
GO

IF OBJECT_ID(N'[dbo].[PHIEUGOIDICHVU]', N'U') IS NOT NULL DROP TABLE [dbo].[PHIEUGOIDICHVU];
CREATE TABLE [dbo].[PHIEUGOIDICHVU] (
    [MaPhieuGoi] NVARCHAR(10) NOT NULL,
    [GhiChu] NVARCHAR(255) NULL,
    [KenhGoi] NVARCHAR(20) NOT NULL,
    [NguoiGhi] NVARCHAR(100) NULL,
    [ThoiGianGoi] DATETIME2(6) NOT NULL,
    [TrangThai] NVARCHAR(20) NOT NULL,
    [MaKH] NVARCHAR(10) NULL,
    [MaNV] NVARCHAR(10) NULL,
    [MaPhienPhong] INT NULL,
    [MaPhong] NVARCHAR(10) NOT NULL,
    CONSTRAINT [PK_PHIEUGOIDICHVU] PRIMARY KEY ([MaPhieuGoi])
);
GO

IF OBJECT_ID(N'[dbo].[PHIEUNHAPHANG]', N'U') IS NOT NULL DROP TABLE [dbo].[PHIEUNHAPHANG];
CREATE TABLE [dbo].[PHIEUNHAPHANG] (
    [MaPhieuNhap] NVARCHAR(20) NOT NULL,
    [DoiChieu] NVARCHAR(30) NOT NULL,
    [GhiChu] NVARCHAR(MAX) NULL,
    [LyDoPhanHoi] NVARCHAR(MAX) NULL,
    [MaDonGiaoHang] NVARCHAR(50) NOT NULL,
    [NgayLap] DATETIME2(6) NOT NULL,
    [NguoiGiao] NVARCHAR(100) NULL,
    [NhaCungCapTen] NVARCHAR(150) NOT NULL,
    [ThoiGianDuyet] DATETIME2(6) NULL,
    [TongTienNhap] DECIMAL(14,2) NOT NULL,
    [TrangThai] NVARCHAR(30) NOT NULL,
    [MaNVLap] NVARCHAR(10) NOT NULL,
    [MaQLDuyet] NVARCHAR(10) NULL,
    CONSTRAINT [PK_PHIEUNHAPHANG] PRIMARY KEY ([MaPhieuNhap])
);
GO

IF OBJECT_ID(N'[dbo].[PHONGHAT]', N'U') IS NOT NULL DROP TABLE [dbo].[PHONGHAT];
CREATE TABLE [dbo].[PHONGHAT] (
    [MaPhong] NVARCHAR(10) NOT NULL,
    [CapNhatLuc] DATETIME2(6) NULL,
    [GiaTheoGio] DECIMAL(12,2) NOT NULL,
    [SucChua] INT NOT NULL,
    [TenPhong] NVARCHAR(50) NOT NULL,
    [TrangThai] NVARCHAR(20) NOT NULL,
    [MaLoaiPhong] NVARCHAR(20) NOT NULL,
    CONSTRAINT [PK_PHONGHAT] PRIMARY KEY ([MaPhong])
);
GO

IF OBJECT_ID(N'[dbo].[TAIKHOAN]', N'U') IS NOT NULL DROP TABLE [dbo].[TAIKHOAN];
CREATE TABLE [dbo].[TAIKHOAN] (
    [MaTaiKhoan] NVARCHAR(10) NOT NULL,
    [MatKhauHash] NVARCHAR(100) NOT NULL,
    [TenDangNhap] NVARCHAR(50) NOT NULL,
    [TrangThai] NVARCHAR(20) NOT NULL,
    [MaKH] NVARCHAR(10) NULL,
    [MaNV] NVARCHAR(10) NULL,
    [MaNhom] INT NOT NULL,
    CONSTRAINT [PK_TAIKHOAN] PRIMARY KEY ([MaTaiKhoan])
);
GO

IF OBJECT_ID(N'[dbo].[THAMSO]', N'U') IS NOT NULL DROP TABLE [dbo].[THAMSO];
CREATE TABLE [dbo].[THAMSO] (
    [MaTS] NVARCHAR(10) NOT NULL,
    [GhiChu] NVARCHAR(255) NULL,
    [GiaTri] DECIMAL(18,2) NOT NULL,
    [TenTS] NVARCHAR(150) NOT NULL,
    CONSTRAINT [PK_THAMSO] PRIMARY KEY ([MaTS])
);
GO

IF OBJECT_ID(N'[dbo].[THANHTOAN]', N'U') IS NOT NULL DROP TABLE [dbo].[THANHTOAN];
CREATE TABLE [dbo].[THANHTOAN] (
    [MaThanhToan] INT IDENTITY(1,1) NOT NULL,
    [MaGiaoDich] NVARCHAR(60) NULL,
    [PhuongThuc] NVARCHAR(30) NOT NULL,
    [SoTien] DECIMAL(12,2) NOT NULL,
    [ThoiGianTT] DATETIME2(6) NOT NULL,
    [TrangThai] NVARCHAR(20) NOT NULL,
    [MaHoaDon] NVARCHAR(10) NOT NULL,
    CONSTRAINT [PK_THANHTOAN] PRIMARY KEY ([MaThanhToan])
);
GO

IF OBJECT_ID(N'[dbo].[THONGBAO]', N'U') IS NOT NULL DROP TABLE [dbo].[THONGBAO];
CREATE TABLE [dbo].[THONGBAO] (
    [MaTB] INT IDENTITY(1,1) NOT NULL,
    [DaDoc] BIT NOT NULL,
    [LoaiSuKien] NVARCHAR(30) NOT NULL,
    [MaThamChieu] NVARCHAR(30) NULL,
    [NoiDung] NVARCHAR(500) NOT NULL,
    [ThoiGian] DATETIME2(6) NOT NULL,
    [MaTaiKhoan] NVARCHAR(10) NOT NULL,
    CONSTRAINT [PK_THONGBAO] PRIMARY KEY ([MaTB])
);
GO

IF OBJECT_ID(N'[dbo].[UUDAI]', N'U') IS NOT NULL DROP TABLE [dbo].[UUDAI];
CREATE TABLE [dbo].[UUDAI] (
    [MaUuDai] NVARCHAR(20) NOT NULL,
    [GiaTri] DECIMAL(12,2) NOT NULL,
    [LoaiUuDai] NVARCHAR(10) NOT NULL,
    [NgayBatDau] DATE NOT NULL,
    [NgayKetThuc] DATE NOT NULL,
    [TenUuDai] NVARCHAR(100) NOT NULL,
    [TrangThai] NVARCHAR(20) NOT NULL,
    CONSTRAINT [PK_UUDAI] PRIMARY KEY ([MaUuDai])
);
GO

-- =========================================================================
-- UNIQUE INDEXES (Filtered WHERE IS NOT NULL for nullable columns)
-- =========================================================================
CREATE UNIQUE NONCLUSTERED INDEX [UQ_DICHVU_TenDichVu] ON [dbo].[DICHVU] ([TenDichVu]) WHERE [TenDichVu] IS NOT NULL;
CREATE UNIQUE NONCLUSTERED INDEX [UQ_KHACHHANG_SoDienThoai] ON [dbo].[KHACHHANG] ([SoDienThoai]) WHERE [SoDienThoai] IS NOT NULL;
CREATE UNIQUE NONCLUSTERED INDEX [UQ_LOAIPHONG_TenLoaiPhong] ON [dbo].[LOAIPHONG] ([TenLoaiPhong]) WHERE [TenLoaiPhong] IS NOT NULL;
CREATE UNIQUE NONCLUSTERED INDEX [UQ_NHACUNGCAP_TenNCC] ON [dbo].[NHACUNGCAP] ([TenNCC]) WHERE [TenNCC] IS NOT NULL;
CREATE UNIQUE NONCLUSTERED INDEX [UQ_NHOMDICHVU_TenNhomDV] ON [dbo].[NHOMDICHVU] ([TenNhomDV]) WHERE [TenNhomDV] IS NOT NULL;
CREATE UNIQUE NONCLUSTERED INDEX [UQ_NHOMNGUOIDUNG_MaVaiTro] ON [dbo].[NHOMNGUOIDUNG] ([MaVaiTro]) WHERE [MaVaiTro] IS NOT NULL;
CREATE UNIQUE NONCLUSTERED INDEX [UQ_PHIENDANGNHAP_Token] ON [dbo].[PHIENDANGNHAP] ([Token]) WHERE [Token] IS NOT NULL;
CREATE UNIQUE NONCLUSTERED INDEX [UQ_PHIENPHONG_MaPhienCode] ON [dbo].[PHIENPHONG] ([MaPhienCode]) WHERE [MaPhienCode] IS NOT NULL;
CREATE UNIQUE NONCLUSTERED INDEX [UQ_TAIKHOAN_TenDangNhap] ON [dbo].[TAIKHOAN] ([TenDangNhap]) WHERE [TenDangNhap] IS NOT NULL;
CREATE UNIQUE NONCLUSTERED INDEX [UQ_TAIKHOAN_MaKH] ON [dbo].[TAIKHOAN] ([MaKH]) WHERE [MaKH] IS NOT NULL;
CREATE UNIQUE NONCLUSTERED INDEX [UQ_TAIKHOAN_MaNV] ON [dbo].[TAIKHOAN] ([MaNV]) WHERE [MaNV] IS NOT NULL;
GO

-- =========================================================================
-- DATA (INSERTED BEFORE FOREIGN KEYS)
-- =========================================================================
SET IDENTITY_INSERT [dbo].[CHITIETGOIDICHVU] ON;
INSERT INTO [dbo].[CHITIETGOIDICHVU] ([MaChiTietGoi], [DonGia], [SoLuong], [ThanhTien], [MaDichVu], [MaPhieuGoi]) VALUES (1, 25000.00, 4, 100000.00, N'DV04', N'DV-0008');
INSERT INTO [dbo].[CHITIETGOIDICHVU] ([MaChiTietGoi], [DonGia], [SoLuong], [ThanhTien], [MaDichVu], [MaPhieuGoi]) VALUES (2, 110000.00, 1, 110000.00, N'DV08', N'DV-0008');
INSERT INTO [dbo].[CHITIETGOIDICHVU] ([MaChiTietGoi], [DonGia], [SoLuong], [ThanhTien], [MaDichVu], [MaPhieuGoi]) VALUES (3, 35000.00, 3, 105000.00, N'DV05', N'DV-0007');
INSERT INTO [dbo].[CHITIETGOIDICHVU] ([MaChiTietGoi], [DonGia], [SoLuong], [ThanhTien], [MaDichVu], [MaPhieuGoi]) VALUES (4, 45000.00, 2, 90000.00, N'DV02', N'DV-0007');
INSERT INTO [dbo].[CHITIETGOIDICHVU] ([MaChiTietGoi], [DonGia], [SoLuong], [ThanhTien], [MaDichVu], [MaPhieuGoi]) VALUES (5, 20000.00, 8, 160000.00, N'DV03', N'DV-0006');
INSERT INTO [dbo].[CHITIETGOIDICHVU] ([MaChiTietGoi], [DonGia], [SoLuong], [ThanhTien], [MaDichVu], [MaPhieuGoi]) VALUES (6, 120000.00, 1, 120000.00, N'DV06', N'DV-0006');
INSERT INTO [dbo].[CHITIETGOIDICHVU] ([MaChiTietGoi], [DonGia], [SoLuong], [ThanhTien], [MaDichVu], [MaPhieuGoi]) VALUES (7, 20000.00, 6, 120000.00, N'DV03', N'DV-0005');
INSERT INTO [dbo].[CHITIETGOIDICHVU] ([MaChiTietGoi], [DonGia], [SoLuong], [ThanhTien], [MaDichVu], [MaPhieuGoi]) VALUES (8, 120000.00, 1, 120000.00, N'DV06', N'DV-0005');
INSERT INTO [dbo].[CHITIETGOIDICHVU] ([MaChiTietGoi], [DonGia], [SoLuong], [ThanhTien], [MaDichVu], [MaPhieuGoi]) VALUES (9, 10000.00, 2, 20000.00, N'DV01', N'DV-0004');
INSERT INTO [dbo].[CHITIETGOIDICHVU] ([MaChiTietGoi], [DonGia], [SoLuong], [ThanhTien], [MaDichVu], [MaPhieuGoi]) VALUES (10, 45000.00, 1, 45000.00, N'DV02', N'DV-0004');
INSERT INTO [dbo].[CHITIETGOIDICHVU] ([MaChiTietGoi], [DonGia], [SoLuong], [ThanhTien], [MaDichVu], [MaPhieuGoi]) VALUES (11, 20000.00, 3, 60000.00, N'DV03', N'DV-0004');
INSERT INTO [dbo].[CHITIETGOIDICHVU] ([MaChiTietGoi], [DonGia], [SoLuong], [ThanhTien], [MaDichVu], [MaPhieuGoi]) VALUES (12, 25000.00, 6, 150000.00, N'DV04', N'DV-0003');
INSERT INTO [dbo].[CHITIETGOIDICHVU] ([MaChiTietGoi], [DonGia], [SoLuong], [ThanhTien], [MaDichVu], [MaPhieuGoi]) VALUES (13, 120000.00, 1, 120000.00, N'DV06', N'DV-0003');
INSERT INTO [dbo].[CHITIETGOIDICHVU] ([MaChiTietGoi], [DonGia], [SoLuong], [ThanhTien], [MaDichVu], [MaPhieuGoi]) VALUES (14, 20000.00, 10, 200000.00, N'DV03', N'DV-0002');
INSERT INTO [dbo].[CHITIETGOIDICHVU] ([MaChiTietGoi], [DonGia], [SoLuong], [ThanhTien], [MaDichVu], [MaPhieuGoi]) VALUES (15, 110000.00, 2, 220000.00, N'DV08', N'DV-0002');
INSERT INTO [dbo].[CHITIETGOIDICHVU] ([MaChiTietGoi], [DonGia], [SoLuong], [ThanhTien], [MaDichVu], [MaPhieuGoi]) VALUES (16, 10000.00, 5, 50000.00, N'DV01', N'DV-0001');
INSERT INTO [dbo].[CHITIETGOIDICHVU] ([MaChiTietGoi], [DonGia], [SoLuong], [ThanhTien], [MaDichVu], [MaPhieuGoi]) VALUES (17, 45000.00, 1, 45000.00, N'DV02', N'DV-0001');
INSERT INTO [dbo].[CHITIETGOIDICHVU] ([MaChiTietGoi], [DonGia], [SoLuong], [ThanhTien], [MaDichVu], [MaPhieuGoi]) VALUES (18, 2000000.00, 2, 4000000.00, N'DV11', N'DV-0009');
INSERT INTO [dbo].[CHITIETGOIDICHVU] ([MaChiTietGoi], [DonGia], [SoLuong], [ThanhTien], [MaDichVu], [MaPhieuGoi]) VALUES (19, 45000.00, 1, 45000.00, N'DV02', N'DV-0010');
INSERT INTO [dbo].[CHITIETGOIDICHVU] ([MaChiTietGoi], [DonGia], [SoLuong], [ThanhTien], [MaDichVu], [MaPhieuGoi]) VALUES (20, 20000.00, 12, 240000.00, N'DV03', N'DV-0010');
INSERT INTO [dbo].[CHITIETGOIDICHVU] ([MaChiTietGoi], [DonGia], [SoLuong], [ThanhTien], [MaDichVu], [MaPhieuGoi]) VALUES (21, 110000.00, 1, 110000.00, N'DV08', N'DV-0010');
INSERT INTO [dbo].[CHITIETGOIDICHVU] ([MaChiTietGoi], [DonGia], [SoLuong], [ThanhTien], [MaDichVu], [MaPhieuGoi]) VALUES (22, 2000000.00, 3, 6000000.00, N'DV11', N'DV-0011');
INSERT INTO [dbo].[CHITIETGOIDICHVU] ([MaChiTietGoi], [DonGia], [SoLuong], [ThanhTien], [MaDichVu], [MaPhieuGoi]) VALUES (23, 20000.00, 24, 480000.00, N'DV03', N'DV-0011');
SET IDENTITY_INSERT [dbo].[CHITIETGOIDICHVU] OFF;
GO

SET IDENTITY_INSERT [dbo].[CHITIETHOADON] ON;
INSERT INTO [dbo].[CHITIETHOADON] ([MaChiTietHD], [DonGia], [LoaiChiTiet], [NoiDung], [SoLuong], [ThanhTien], [MaHoaDon]) VALUES (1, 250000.00, N'GIO_HAT', N'Tiền giờ hát 19:00 - 21:30 (2.5 giờ)', 2.50, 625000.00, N'HD-0018');
INSERT INTO [dbo].[CHITIETHOADON] ([MaChiTietHD], [DonGia], [LoaiChiTiet], [NoiDung], [SoLuong], [ThanhTien], [MaHoaDon]) VALUES (2, 25000.00, N'DICH_VU', N'Bia Heineken (lon)', 6.00, 150000.00, N'HD-0018');
INSERT INTO [dbo].[CHITIETHOADON] ([MaChiTietHD], [DonGia], [LoaiChiTiet], [NoiDung], [SoLuong], [ThanhTien], [MaHoaDon]) VALUES (3, 120000.00, N'DICH_VU', N'Đĩa trái cây lớn', 1.00, 120000.00, N'HD-0018');
INSERT INTO [dbo].[CHITIETHOADON] ([MaChiTietHD], [DonGia], [LoaiChiTiet], [NoiDung], [SoLuong], [ThanhTien], [MaHoaDon]) VALUES (4, 150000.00, N'GIO_HAT', N'Tiền giờ hát 18:00 - 20:00 (2 giờ)', 2.00, 300000.00, N'HD-0017');
INSERT INTO [dbo].[CHITIETHOADON] ([MaChiTietHD], [DonGia], [LoaiChiTiet], [NoiDung], [SoLuong], [ThanhTien], [MaHoaDon]) VALUES (5, 20000.00, N'DICH_VU', N'Bia Tiger (lon)', 6.00, 120000.00, N'HD-0017');
INSERT INTO [dbo].[CHITIETHOADON] ([MaChiTietHD], [DonGia], [LoaiChiTiet], [NoiDung], [SoLuong], [ThanhTien], [MaHoaDon]) VALUES (6, 45000.00, N'DICH_VU', N'Khoai tây chiên', 1.00, 45000.00, N'HD-0017');
INSERT INTO [dbo].[CHITIETHOADON] ([MaChiTietHD], [DonGia], [LoaiChiTiet], [NoiDung], [SoLuong], [ThanhTien], [MaHoaDon]) VALUES (7, 260000.00, N'GIO_HAT', N'Tiền giờ hát 19:30 - 22:30 (3 giờ)', 3.00, 780000.00, N'HD-0016');
INSERT INTO [dbo].[CHITIETHOADON] ([MaChiTietHD], [DonGia], [LoaiChiTiet], [NoiDung], [SoLuong], [ThanhTien], [MaHoaDon]) VALUES (8, 20000.00, N'DICH_VU', N'Bia Tiger (lon)', 10.00, 200000.00, N'HD-0016');
INSERT INTO [dbo].[CHITIETHOADON] ([MaChiTietHD], [DonGia], [LoaiChiTiet], [NoiDung], [SoLuong], [ThanhTien], [MaHoaDon]) VALUES (9, 110000.00, N'DICH_VU', N'Khô mực nướng bơ', 2.00, 220000.00, N'HD-0016');
INSERT INTO [dbo].[CHITIETHOADON] ([MaChiTietHD], [DonGia], [LoaiChiTiet], [NoiDung], [SoLuong], [ThanhTien], [MaHoaDon]) VALUES (10, 150000.00, N'GIO_HAT', N'Tiền giờ hát 15:00 - 16:40 (1.75 giờ)', 1.75, 262500.00, N'HD-0015');
INSERT INTO [dbo].[CHITIETHOADON] ([MaChiTietHD], [DonGia], [LoaiChiTiet], [NoiDung], [SoLuong], [ThanhTien], [MaHoaDon]) VALUES (11, 35000.00, N'DICH_VU', N'Trà đào cam sả', 2.00, 70000.00, N'HD-0015');
INSERT INTO [dbo].[CHITIETHOADON] ([MaChiTietHD], [DonGia], [LoaiChiTiet], [NoiDung], [SoLuong], [ThanhTien], [MaHoaDon]) VALUES (12, 45000.00, N'DICH_VU', N'Khoai tây chiên', 1.00, 45000.00, N'HD-0015');
INSERT INTO [dbo].[CHITIETHOADON] ([MaChiTietHD], [DonGia], [LoaiChiTiet], [NoiDung], [SoLuong], [ThanhTien], [MaHoaDon]) VALUES (13, 120000.00, N'GIO_HAT', N'Tiền giờ hát 18:00 - 19:25 (1.5 giờ)', 1.50, 180000.00, N'HD-0014');
INSERT INTO [dbo].[CHITIETHOADON] ([MaChiTietHD], [DonGia], [LoaiChiTiet], [NoiDung], [SoLuong], [ThanhTien], [MaHoaDon]) VALUES (14, 10000.00, N'DICH_VU', N'Nước suối (chai)', 5.00, 50000.00, N'HD-0014');
INSERT INTO [dbo].[CHITIETHOADON] ([MaChiTietHD], [DonGia], [LoaiChiTiet], [NoiDung], [SoLuong], [ThanhTien], [MaHoaDon]) VALUES (15, 45000.00, N'DICH_VU', N'Khoai tây chiên', 1.00, 45000.00, N'HD-0014');
INSERT INTO [dbo].[CHITIETHOADON] ([MaChiTietHD], [DonGia], [LoaiChiTiet], [NoiDung], [SoLuong], [ThanhTien], [MaHoaDon]) VALUES (16, 300000.00, N'GIO_HAT', N'Tiền giờ hát 20:00 - 22:00 (2 giờ)', 2.00, 600000.00, N'HD-0013');
INSERT INTO [dbo].[CHITIETHOADON] ([MaChiTietHD], [DonGia], [LoaiChiTiet], [NoiDung], [SoLuong], [ThanhTien], [MaHoaDon]) VALUES (17, 25000.00, N'DICH_VU', N'Bia Heineken (lon)', 8.00, 200000.00, N'HD-0013');
INSERT INTO [dbo].[CHITIETHOADON] ([MaChiTietHD], [DonGia], [LoaiChiTiet], [NoiDung], [SoLuong], [ThanhTien], [MaHoaDon]) VALUES (18, 85000.00, N'DICH_VU', N'Khô bò vắt chanh', 1.00, 85000.00, N'HD-0013');
INSERT INTO [dbo].[CHITIETHOADON] ([MaChiTietHD], [DonGia], [LoaiChiTiet], [NoiDung], [SoLuong], [ThanhTien], [MaHoaDon]) VALUES (19, 45000.00, N'DICH_VU', N'Khoai tây chiên', 1.00, 45000.00, N'HD-0013');
INSERT INTO [dbo].[CHITIETHOADON] ([MaChiTietHD], [DonGia], [LoaiChiTiet], [NoiDung], [SoLuong], [ThanhTien], [MaHoaDon]) VALUES (20, 120000.00, N'GIO_HAT', N'Tiền giờ hát 14:00 - 16:00 (2 giờ)', 2.00, 240000.00, N'HD-0012');
INSERT INTO [dbo].[CHITIETHOADON] ([MaChiTietHD], [DonGia], [LoaiChiTiet], [NoiDung], [SoLuong], [ThanhTien], [MaHoaDon]) VALUES (21, 35000.00, N'DICH_VU', N'Trà đào cam sả', 3.00, 105000.00, N'HD-0012');
INSERT INTO [dbo].[CHITIETHOADON] ([MaChiTietHD], [DonGia], [LoaiChiTiet], [NoiDung], [SoLuong], [ThanhTien], [MaHoaDon]) VALUES (22, 250000.00, N'GIO_HAT', N'Tiền giờ hát 19:00 - 21:00 (2 giờ)', 2.00, 500000.00, N'HD-0011');
INSERT INTO [dbo].[CHITIETHOADON] ([MaChiTietHD], [DonGia], [LoaiChiTiet], [NoiDung], [SoLuong], [ThanhTien], [MaHoaDon]) VALUES (23, 20000.00, N'DICH_VU', N'Bia Tiger (lon)', 4.00, 80000.00, N'HD-0011');
INSERT INTO [dbo].[CHITIETHOADON] ([MaChiTietHD], [DonGia], [LoaiChiTiet], [NoiDung], [SoLuong], [ThanhTien], [MaHoaDon]) VALUES (24, 120000.00, N'DICH_VU', N'Đĩa trái cây lớn', 1.00, 120000.00, N'HD-0011');
INSERT INTO [dbo].[CHITIETHOADON] ([MaChiTietHD], [DonGia], [LoaiChiTiet], [NoiDung], [SoLuong], [ThanhTien], [MaHoaDon]) VALUES (25, 150000.00, N'GIO_HAT', N'Tiền giờ hát 18:30 - 21:00 (2.5 giờ)', 2.50, 375000.00, N'HD-0019');
INSERT INTO [dbo].[CHITIETHOADON] ([MaChiTietHD], [DonGia], [LoaiChiTiet], [NoiDung], [SoLuong], [ThanhTien], [MaHoaDon]) VALUES (26, 10000.00, N'DICH_VU', N'Nước suối (chai)', 2.00, 20000.00, N'HD-0019');
INSERT INTO [dbo].[CHITIETHOADON] ([MaChiTietHD], [DonGia], [LoaiChiTiet], [NoiDung], [SoLuong], [ThanhTien], [MaHoaDon]) VALUES (27, 45000.00, N'DICH_VU', N'Khoai tây chiên', 1.00, 45000.00, N'HD-0019');
INSERT INTO [dbo].[CHITIETHOADON] ([MaChiTietHD], [DonGia], [LoaiChiTiet], [NoiDung], [SoLuong], [ThanhTien], [MaHoaDon]) VALUES (28, 20000.00, N'DICH_VU', N'Bia Tiger (lon)', 3.00, 60000.00, N'HD-0019');
INSERT INTO [dbo].[CHITIETHOADON] ([MaChiTietHD], [DonGia], [LoaiChiTiet], [NoiDung], [SoLuong], [ThanhTien], [MaHoaDon]) VALUES (29, 2000000.00, N'DICH_VU', N'Đào tiên', 2.00, 4000000.00, N'HD-0019');
INSERT INTO [dbo].[CHITIETHOADON] ([MaChiTietHD], [DonGia], [LoaiChiTiet], [NoiDung], [SoLuong], [ThanhTien], [MaHoaDon]) VALUES (30, 45000.00, N'DICH_VU', N'Khoai tây chiên', 1.00, 45000.00, N'HD-0019');
INSERT INTO [dbo].[CHITIETHOADON] ([MaChiTietHD], [DonGia], [LoaiChiTiet], [NoiDung], [SoLuong], [ThanhTien], [MaHoaDon]) VALUES (31, 20000.00, N'DICH_VU', N'Bia Tiger (lon)', 12.00, 240000.00, N'HD-0019');
INSERT INTO [dbo].[CHITIETHOADON] ([MaChiTietHD], [DonGia], [LoaiChiTiet], [NoiDung], [SoLuong], [ThanhTien], [MaHoaDon]) VALUES (32, 110000.00, N'DICH_VU', N'Khô mực nướng bơ', 1.00, 110000.00, N'HD-0019');
INSERT INTO [dbo].[CHITIETHOADON] ([MaChiTietHD], [DonGia], [LoaiChiTiet], [NoiDung], [SoLuong], [ThanhTien], [MaHoaDon]) VALUES (33, 250000.00, N'GIO_HAT', N'Tiền giờ hát 09:30 - 12:00 (2.5 giờ)', 2.50, 625000.00, N'HD-0020');
INSERT INTO [dbo].[CHITIETHOADON] ([MaChiTietHD], [DonGia], [LoaiChiTiet], [NoiDung], [SoLuong], [ThanhTien], [MaHoaDon]) VALUES (34, 2000000.00, N'DICH_VU', N'Đào tiên', 3.00, 6000000.00, N'HD-0020');
INSERT INTO [dbo].[CHITIETHOADON] ([MaChiTietHD], [DonGia], [LoaiChiTiet], [NoiDung], [SoLuong], [ThanhTien], [MaHoaDon]) VALUES (35, 20000.00, N'DICH_VU', N'Bia Tiger (lon)', 24.00, 480000.00, N'HD-0020');
SET IDENTITY_INSERT [dbo].[CHITIETHOADON] OFF;
GO

SET IDENTITY_INSERT [dbo].[CHITIETKHIEUNAI] ON;
INSERT INTO [dbo].[CHITIETKHIEUNAI] ([MaCTKN], [SL_Cu], [SL_DeXuat], [SL_Duyet], [MaChiTietGoi], [MaDichVu], [MaKN]) VALUES (1, 6, 4, NULL, 7, N'DV03', N'KN-0003');
INSERT INTO [dbo].[CHITIETKHIEUNAI] ([MaCTKN], [SL_Cu], [SL_DeXuat], [SL_Duyet], [MaChiTietGoi], [MaDichVu], [MaKN]) VALUES (2, 1, 1, NULL, 8, N'DV06', N'KN-0003');
SET IDENTITY_INSERT [dbo].[CHITIETKHIEUNAI] OFF;
GO

SET IDENTITY_INSERT [dbo].[CHITIETPHIEUNHAP] ON;
INSERT INTO [dbo].[CHITIETPHIEUNHAP] ([MaChiTietNhap], [ChenhLech], [DonGiaNhap], [SoLuong], [ThanhTien], [MaDichVu], [MaPhieuNhap]) VALUES (1, NULL, 11000.00, 48, 528000.00, N'DV09', N'NH-0016');
INSERT INTO [dbo].[CHITIETPHIEUNHAP] ([MaChiTietNhap], [ChenhLech], [DonGiaNhap], [SoLuong], [ThanhTien], [MaDichVu], [MaPhieuNhap]) VALUES (2, NULL, 18000.00, 48, 864000.00, N'DV03', N'NH-0015');
INSERT INTO [dbo].[CHITIETPHIEUNHAP] ([MaChiTietNhap], [ChenhLech], [DonGiaNhap], [SoLuong], [ThanhTien], [MaDichVu], [MaPhieuNhap]) VALUES (3, NULL, 40000.00, 20, 800000.00, N'DV07', N'NH-0015');
INSERT INTO [dbo].[CHITIETPHIEUNHAP] ([MaChiTietNhap], [ChenhLech], [DonGiaNhap], [SoLuong], [ThanhTien], [MaDichVu], [MaPhieuNhap]) VALUES (4, NULL, 21000.00, 48, 1008000.00, N'DV04', N'NH-0014');
INSERT INTO [dbo].[CHITIETPHIEUNHAP] ([MaChiTietNhap], [ChenhLech], [DonGiaNhap], [SoLuong], [ThanhTien], [MaDichVu], [MaPhieuNhap]) VALUES (5, NULL, 6000.00, 60, 360000.00, N'DV01', N'NH-0014');
INSERT INTO [dbo].[CHITIETPHIEUNHAP] ([MaChiTietNhap], [ChenhLech], [DonGiaNhap], [SoLuong], [ThanhTien], [MaDichVu], [MaPhieuNhap]) VALUES (6, NULL, 65000.00, 15, 975000.00, N'DV06', N'NH-0013');
INSERT INTO [dbo].[CHITIETPHIEUNHAP] ([MaChiTietNhap], [ChenhLech], [DonGiaNhap], [SoLuong], [ThanhTien], [MaDichVu], [MaPhieuNhap]) VALUES (7, NULL, 12000.00, 36, 432000.00, N'DV05', N'NH-0013');
INSERT INTO [dbo].[CHITIETPHIEUNHAP] ([MaChiTietNhap], [ChenhLech], [DonGiaNhap], [SoLuong], [ThanhTien], [MaDichVu], [MaPhieuNhap]) VALUES (8, N'Chênh giá +4.000đ', 32000.00, 30, 960000.00, N'DV02', N'NH-0012');
INSERT INTO [dbo].[CHITIETPHIEUNHAP] ([MaChiTietNhap], [ChenhLech], [DonGiaNhap], [SoLuong], [ThanhTien], [MaDichVu], [MaPhieuNhap]) VALUES (9, NULL, 22000.00, 25, 550000.00, N'DV08', N'NH-0011');
INSERT INTO [dbo].[CHITIETPHIEUNHAP] ([MaChiTietNhap], [ChenhLech], [DonGiaNhap], [SoLuong], [ThanhTien], [MaDichVu], [MaPhieuNhap]) VALUES (10, NULL, 10000.00, 40, 400000.00, N'DV10', N'NH-0011');
SET IDENTITY_INSERT [dbo].[CHITIETPHIEUNHAP] OFF;
GO

INSERT INTO [dbo].[CHUCNANG] ([MaCN], [BadgeKey], [DuongDanURL], [Icon], [TenMenu], [ThuTu], [MaNhomCN]) VALUES (N'MH06', NULL, N'/so-do-phong', N'🎤', N'Sơ đồ phòng', 1, 1);
INSERT INTO [dbo].[CHUCNANG] ([MaCN], [BadgeKey], [DuongDanURL], [Icon], [TenMenu], [ThuTu], [MaNhomCN]) VALUES (N'MH07', N'pendingBookings', N'/dat-phong', N'📅', N'Đặt phòng', 2, 1);
INSERT INTO [dbo].[CHUCNANG] ([MaCN], [BadgeKey], [DuongDanURL], [Icon], [TenMenu], [ThuTu], [MaNhomCN]) VALUES (N'MH08', N'pendingOrders', N'/goi-dich-vu', N'🍹', N'Gọi dịch vụ', 3, 1);
INSERT INTO [dbo].[CHUCNANG] ([MaCN], [BadgeKey], [DuongDanURL], [Icon], [TenMenu], [ThuTu], [MaNhomCN]) VALUES (N'MH09', NULL, N'/thanh-toan', N'💳', N'Thanh toán & Hóa đơn', 4, 1);
INSERT INTO [dbo].[CHUCNANG] ([MaCN], [BadgeKey], [DuongDanURL], [Icon], [TenMenu], [ThuTu], [MaNhomCN]) VALUES (N'MH10', N'pendingComplaints', N'/quan-ly-khieu-nai', N'⚖️', N'Xử lý khiếu nại', 1, 2);
INSERT INTO [dbo].[CHUCNANG] ([MaCN], [BadgeKey], [DuongDanURL], [Icon], [TenMenu], [ThuTu], [MaNhomCN]) VALUES (N'MH11', NULL, N'/nhap-hang', N'📦', N'Yêu cầu nhập hàng', 5, 1);
INSERT INTO [dbo].[CHUCNANG] ([MaCN], [BadgeKey], [DuongDanURL], [Icon], [TenMenu], [ThuTu], [MaNhomCN]) VALUES (N'MH12', N'pendingImports', N'/quan-ly-duyet-kho', N'📋', N'Duyệt phiếu nhập hàng', 2, 2);
INSERT INTO [dbo].[CHUCNANG] ([MaCN], [BadgeKey], [DuongDanURL], [Icon], [TenMenu], [ThuTu], [MaNhomCN]) VALUES (N'MH13', NULL, N'/quan-ly-phong', N'🚪', N'Quản lý phòng', 1, 3);
INSERT INTO [dbo].[CHUCNANG] ([MaCN], [BadgeKey], [DuongDanURL], [Icon], [TenMenu], [ThuTu], [MaNhomCN]) VALUES (N'MH14', NULL, N'/quan-ly-dich-vu', N'🍽️', N'Quản lý dịch vụ', 2, 3);
INSERT INTO [dbo].[CHUCNANG] ([MaCN], [BadgeKey], [DuongDanURL], [Icon], [TenMenu], [ThuTu], [MaNhomCN]) VALUES (N'MH15', NULL, N'/quan-ly-tai-khoan', N'👥', N'Quản lý tài khoản', 3, 3);
INSERT INTO [dbo].[CHUCNANG] ([MaCN], [BadgeKey], [DuongDanURL], [Icon], [TenMenu], [ThuTu], [MaNhomCN]) VALUES (N'MH16', NULL, N'/bao-cao', N'📊', N'Báo cáo thống kê', 4, 3);
GO

INSERT INTO [dbo].[DICHVU] ([MaDichVu], [DonGiaBan], [SoLuongTon], [TenDichVu], [TrangThai], [MaNhomDV]) VALUES (N'DV01', 10000.00, 45, N'Nước suối (chai)', N'Đang bán', N'THUC_UONG');
INSERT INTO [dbo].[DICHVU] ([MaDichVu], [DonGiaBan], [SoLuongTon], [TenDichVu], [TrangThai], [MaNhomDV]) VALUES (N'DV02', 45000.00, 23, N'Khoai tây chiên', N'Đang bán', N'DO_AN');
INSERT INTO [dbo].[DICHVU] ([MaDichVu], [DonGiaBan], [SoLuongTon], [TenDichVu], [TrangThai], [MaNhomDV]) VALUES (N'DV03', 20000.00, 76, N'Bia Tiger (lon)', N'Đang bán', N'THUC_UONG');
INSERT INTO [dbo].[DICHVU] ([MaDichVu], [DonGiaBan], [SoLuongTon], [TenDichVu], [TrangThai], [MaNhomDV]) VALUES (N'DV04', 25000.00, 52, N'Bia Heineken (lon)', N'Đang bán', N'THUC_UONG');
INSERT INTO [dbo].[DICHVU] ([MaDichVu], [DonGiaBan], [SoLuongTon], [TenDichVu], [TrangThai], [MaNhomDV]) VALUES (N'DV05', 35000.00, 18, N'Trà đào cam sả', N'Đang bán', N'THUC_UONG');
INSERT INTO [dbo].[DICHVU] ([MaDichVu], [DonGiaBan], [SoLuongTon], [TenDichVu], [TrangThai], [MaNhomDV]) VALUES (N'DV06', 120000.00, 7, N'Đĩa trái cây lớn', N'Đang bán', N'TRAI_CAY');
INSERT INTO [dbo].[DICHVU] ([MaDichVu], [DonGiaBan], [SoLuongTon], [TenDichVu], [TrangThai], [MaNhomDV]) VALUES (N'DV07', 85000.00, 23, N'Khô bò vắt chanh', N'Đang bán', N'DO_AN');
INSERT INTO [dbo].[DICHVU] ([MaDichVu], [DonGiaBan], [SoLuongTon], [TenDichVu], [TrangThai], [MaNhomDV]) VALUES (N'DV08', 110000.00, 11, N'Khô mực nướng bơ', N'Đang bán', N'DO_AN');
INSERT INTO [dbo].[DICHVU] ([MaDichVu], [DonGiaBan], [SoLuongTon], [TenDichVu], [TrangThai], [MaNhomDV]) VALUES (N'DV09', 18000.00, 0, N'Coca-Cola (lon)', N'Đang bán', N'THUC_UONG');
INSERT INTO [dbo].[DICHVU] ([MaDichVu], [DonGiaBan], [SoLuongTon], [TenDichVu], [TrangThai], [MaNhomDV]) VALUES (N'DV10', 25000.00, 15, N'Hạt hướng dương', N'Ngừng bán', N'DO_AN');
INSERT INTO [dbo].[DICHVU] ([MaDichVu], [DonGiaBan], [SoLuongTon], [TenDichVu], [TrangThai], [MaNhomDV]) VALUES (N'DV11', 2000000.00, 5, N'Đào tiên', N'Đang bán', N'DO_AN');
GO

INSERT INTO [dbo].[HANGTHANHVIEN] ([MaHang], [DiemToiThieu], [PhanTramGiam], [TenHang]) VALUES (N'BAC', 50, 5, N'Bạc');
INSERT INTO [dbo].[HANGTHANHVIEN] ([MaHang], [DiemToiThieu], [PhanTramGiam], [TenHang]) VALUES (N'THUONG', 0, 0, N'Thường');
INSERT INTO [dbo].[HANGTHANHVIEN] ([MaHang], [DiemToiThieu], [PhanTramGiam], [TenHang]) VALUES (N'VANG', 150, 10, N'Vàng');
GO

INSERT INTO [dbo].[HOADON] ([MaHoaDon], [DiemCong], [GioRa], [GioVao], [NgayLap], [SoGioLamTron], [TienCoc], [TienDichVu], [TienGioHat], [TienUuDai], [TongTien], [TrangThai], [MaKH], [MaNV], [MaPhienPhong], [MaPhieuDat], [MaPhong], [MaUuDai]) VALUES (N'HD-0011', 60, N'21:00:00', N'19:00:00', N'2026-12-19', 2.00, 100000.00, 200000.00, 500000.00, 0.00, 600000.00, N'Đã thanh toán', N'TV-0088', N'NV02', NULL, NULL, N'VIP01', N'KM00');
INSERT INTO [dbo].[HOADON] ([MaHoaDon], [DiemCong], [GioRa], [GioVao], [NgayLap], [SoGioLamTron], [TienCoc], [TienDichVu], [TienGioHat], [TienUuDai], [TongTien], [TrangThai], [MaKH], [MaNV], [MaPhienPhong], [MaPhieuDat], [MaPhong], [MaUuDai]) VALUES (N'HD-0012', 32, N'16:00:00', N'14:00:00', N'2026-12-19', 2.00, 0.00, 105000.00, 240000.00, 17250.00, 327750.00, N'Đã thanh toán', N'TV-0312', N'NV02', NULL, NULL, N'P02', N'KM00');
INSERT INTO [dbo].[HOADON] ([MaHoaDon], [DiemCong], [GioRa], [GioVao], [NgayLap], [SoGioLamTron], [TienCoc], [TienDichVu], [TienGioHat], [TienUuDai], [TongTien], [TrangThai], [MaKH], [MaNV], [MaPhienPhong], [MaPhieuDat], [MaPhong], [MaUuDai]) VALUES (N'HD-0013', 63, N'22:00:00', N'20:00:00', N'2026-12-20', 2.00, 200000.00, 330000.00, 600000.00, 93000.00, 637000.00, N'Đã thanh toán', N'TV-0345', N'NV03', NULL, NULL, N'VIP02', N'KM00');
INSERT INTO [dbo].[HOADON] ([MaHoaDon], [DiemCong], [GioRa], [GioVao], [NgayLap], [SoGioLamTron], [TienCoc], [TienDichVu], [TienGioHat], [TienUuDai], [TongTien], [TrangThai], [MaKH], [MaNV], [MaPhienPhong], [MaPhieuDat], [MaPhong], [MaUuDai]) VALUES (N'HD-0014', 26, N'19:25:00', N'18:00:00', N'2026-12-20', 1.50, 0.00, 95000.00, 180000.00, 13750.00, 261250.00, N'Đã thanh toán', N'TV-0102', N'NV02', NULL, NULL, N'P01', N'KM00');
INSERT INTO [dbo].[HOADON] ([MaHoaDon], [DiemCong], [GioRa], [GioVao], [NgayLap], [SoGioLamTron], [TienCoc], [TienDichVu], [TienGioHat], [TienUuDai], [TongTien], [TrangThai], [MaKH], [MaNV], [MaPhienPhong], [MaPhieuDat], [MaPhong], [MaUuDai]) VALUES (N'HD-0015', 37, N'16:40:00', N'15:00:00', N'2026-12-21', 1.75, 0.00, 115000.00, 262500.00, 0.00, 377500.00, N'Đã thanh toán', N'TV-0290', N'NV02', NULL, NULL, N'P04', N'KM00');
INSERT INTO [dbo].[HOADON] ([MaHoaDon], [DiemCong], [GioRa], [GioVao], [NgayLap], [SoGioLamTron], [TienCoc], [TienDichVu], [TienGioHat], [TienUuDai], [TongTien], [TrangThai], [MaKH], [MaNV], [MaPhienPhong], [MaPhieuDat], [MaPhong], [MaUuDai]) VALUES (N'HD-0016', 83, N'22:30:00', N'19:30:00', N'2026-12-21', 3.00, 250000.00, 420000.00, 780000.00, 120000.00, 830000.00, N'Đã thanh toán', N'TV-0360', N'NV03', NULL, NULL, N'L01', N'KM00');
INSERT INTO [dbo].[HOADON] ([MaHoaDon], [DiemCong], [GioRa], [GioVao], [NgayLap], [SoGioLamTron], [TienCoc], [TienDichVu], [TienGioHat], [TienUuDai], [TongTien], [TrangThai], [MaKH], [MaNV], [MaPhienPhong], [MaPhieuDat], [MaPhong], [MaUuDai]) VALUES (N'HD-0017', 34, N'20:00:00', N'18:00:00', N'2026-12-22', 2.00, 100000.00, 165000.00, 300000.00, 23250.00, 341750.00, N'Đã thanh toán', N'TV-0254', N'NV03', NULL, NULL, N'P03', N'KM00');
INSERT INTO [dbo].[HOADON] ([MaHoaDon], [DiemCong], [GioRa], [GioVao], [NgayLap], [SoGioLamTron], [TienCoc], [TienDichVu], [TienGioHat], [TienUuDai], [TongTien], [TrangThai], [MaKH], [MaNV], [MaPhienPhong], [MaPhieuDat], [MaPhong], [MaUuDai]) VALUES (N'HD-0018', 60, N'21:30:00', N'19:00:00', N'2026-12-22', 2.50, 200000.00, 270000.00, 625000.00, 89500.00, 605500.00, N'Đã thanh toán', N'TV-0211', N'NV02', NULL, NULL, N'VIP01', N'KM00');
INSERT INTO [dbo].[HOADON] ([MaHoaDon], [DiemCong], [GioRa], [GioVao], [NgayLap], [SoGioLamTron], [TienCoc], [TienDichVu], [TienGioHat], [TienUuDai], [TongTien], [TrangThai], [MaKH], [MaNV], [MaPhienPhong], [MaPhieuDat], [MaPhong], [MaUuDai]) VALUES (N'HD-0019', 425, N'21:00:00', N'18:30:00', N'2026-12-23', 2.50, 150000.00, 4520000.00, 375000.00, 489500.00, 4255500.00, N'Đã thanh toán', N'TV-0345', N'NV02', 1, NULL, N'P05', N'KM00');
INSERT INTO [dbo].[HOADON] ([MaHoaDon], [DiemCong], [GioRa], [GioVao], [NgayLap], [SoGioLamTron], [TienCoc], [TienDichVu], [TienGioHat], [TienUuDai], [TongTien], [TrangThai], [MaKH], [MaNV], [MaPhienPhong], [MaPhieuDat], [MaPhong], [MaUuDai]) VALUES (N'HD-0020', 639, N'12:00:00', N'09:30:00', N'2026-12-23', 2.50, 0.00, 6480000.00, 625000.00, 710500.00, 6394500.00, N'Đã thanh toán', N'TV-0345', N'NV02', 4, N'DP-0001', N'VIP01', N'KM00');
GO

INSERT INTO [dbo].[KHACHHANG] ([MaKH], [DiemTichLuy], [Email], [HoTen], [SoDienThoai], [MaHang]) VALUES (N'TV-0088', 35, N'hoangnam@gmail.com', N'Lê Hoàng Nam', N'0909888777', N'THUONG');
INSERT INTO [dbo].[KHACHHANG] ([MaKH], [DiemTichLuy], [Email], [HoTen], [SoDienThoai], [MaHang]) VALUES (N'TV-0102', 92, N'phuongbinh@gmail.com', N'Nguyễn Phương Bình', N'0912345678', N'BAC');
INSERT INTO [dbo].[KHACHHANG] ([MaKH], [DiemTichLuy], [Email], [HoTen], [SoDienThoai], [MaHang]) VALUES (N'TV-0211', 210, N'minhanh@gmail.com', N'Trần Thị Minh Anh', N'0934555666', N'VANG');
INSERT INTO [dbo].[KHACHHANG] ([MaKH], [DiemTichLuy], [Email], [HoTen], [SoDienThoai], [MaHang]) VALUES (N'TV-0254', 74, N'quocbao@gmail.com', N'Phạm Quốc Bảo', N'0977444333', N'BAC');
INSERT INTO [dbo].[KHACHHANG] ([MaKH], [DiemTichLuy], [Email], [HoTen], [SoDienThoai], [MaHang]) VALUES (N'TV-0290', 28, N'ngoctram@gmail.com', N'Võ Thị Ngọc Trâm', N'0966222111', N'THUONG');
INSERT INTO [dbo].[KHACHHANG] ([MaKH], [DiemTichLuy], [Email], [HoTen], [SoDienThoai], [MaHang]) VALUES (N'TV-0312', 65, N'huuphuoc@gmail.com', N'Đặng Hữu Phước', N'0945111222', N'BAC');
INSERT INTO [dbo].[KHACHHANG] ([MaKH], [DiemTichLuy], [Email], [HoTen], [SoDienThoai], [MaHang]) VALUES (N'TV-0345', 1249, N'donggun@gmail.com', N'Mai Giang Đông Gun', N'0988123456', N'VANG');
INSERT INTO [dbo].[KHACHHANG] ([MaKH], [DiemTichLuy], [Email], [HoTen], [SoDienThoai], [MaHang]) VALUES (N'TV-0360', 150, N'thanhthao@gmail.com', N'Huỳnh Thanh Thảo', N'0981999000', N'VANG');
GO

INSERT INTO [dbo].[KHIEUNAI] ([MaKN], [DeXuatGioRa], [GioRaDuyet], [NoiDung], [PhanHoiQuanLy], [ThoiGianGui], [ThoiGianXuLy], [TrangThai], [MaNVGui], [MaPhienPhong], [MaPhong], [MaNVXuLy]) VALUES (N'KN-0001', N'22:30:00', NULL, N'Khách thắc mắc số lượng 2 phần Khô mực nướng bơ trên phiếu DV-0002.', N'Phiếu gọi online từ tài khoản khách lúc 20:00 đã xác nhận giao đủ 2 đĩa tại bàn.', N'2026-12-21 22:25:00.000000', N'2026-12-21 22:28:00.000000', N'Đã từ chối', N'NV03', NULL, N'L01', N'NV01');
INSERT INTO [dbo].[KHIEUNAI] ([MaKN], [DeXuatGioRa], [GioRaDuyet], [NoiDung], [PhanHoiQuanLy], [ThoiGianGui], [ThoiGianXuLy], [TrangThai], [MaNVGui], [MaPhienPhong], [MaPhong], [MaNVXuLy]) VALUES (N'KN-0002', N'21:30:00', N'21:30:00', N'Khách báo kết thúc hát lúc 21:30 nhưng phiếu ghi nhầm 21:50.', N'Đã đối chiếu giờ đóng phiên phòng trên hệ thống, đồng ý chốt 21:30 (2.5 giờ).', N'2026-12-22 21:20:00.000000', N'2026-12-22 21:24:00.000000', N'Đã chấp nhận', N'NV02', NULL, N'VIP01', N'NV01');
INSERT INTO [dbo].[KHIEUNAI] ([MaKN], [DeXuatGioRa], [GioRaDuyet], [NoiDung], [PhanHoiQuanLy], [ThoiGianGui], [ThoiGianXuLy], [TrangThai], [MaNVGui], [MaPhienPhong], [MaPhong], [MaNVXuLy]) VALUES (N'KN-0003', N'21:30:00', NULL, N'Khách phản ánh phiếu DV-0005 chỉ khui dùng 4 lon Bia Tiger (trả lại 2 lon nguyên chưa khui), đề nghị giảm từ 6 xuống 4 lon.', NULL, N'2026-12-23 20:05:00.000000', NULL, N'Chờ xử lý', N'NV02', 2, N'VIP02', NULL);
GO

INSERT INTO [dbo].[KHUNGGIO] ([MaKhungGio], [GioBatDau], [GioKetThuc], [HeSoNhan], [TenKhungGio]) VALUES (N'CAO_DIEM', N'17:00', N'24:00', 1.20, N'Giờ cao điểm (17:00 - 24:00)');
INSERT INTO [dbo].[KHUNGGIO] ([MaKhungGio], [GioBatDau], [GioKetThuc], [HeSoNhan], [TenKhungGio]) VALUES (N'CUOI_TUAN', N'00:00', N'24:00', 1.35, N'Cuối tuần / Ngày lễ');
INSERT INTO [dbo].[KHUNGGIO] ([MaKhungGio], [GioBatDau], [GioKetThuc], [HeSoNhan], [TenKhungGio]) VALUES (N'GIO_THUONG', N'00:00', N'17:00', 1.00, N'Giờ thường (00:00 - 17:00)');
GO

INSERT INTO [dbo].[LOAIPHONG] ([MaLoaiPhong], [GiaGioChuan], [MoTaSucChua], [TenLoaiPhong]) VALUES (N'LP_LON', 260000.00, N'15 - 25 người', N'Lớn');
INSERT INTO [dbo].[LOAIPHONG] ([MaLoaiPhong], [GiaGioChuan], [MoTaSucChua], [TenLoaiPhong]) VALUES (N'LP_NHO', 120000.00, N'4 - 6 người', N'Nhỏ');
INSERT INTO [dbo].[LOAIPHONG] ([MaLoaiPhong], [GiaGioChuan], [MoTaSucChua], [TenLoaiPhong]) VALUES (N'LP_THUONG', 150000.00, N'8 - 10 người', N'Thường');
INSERT INTO [dbo].[LOAIPHONG] ([MaLoaiPhong], [GiaGioChuan], [MoTaSucChua], [TenLoaiPhong]) VALUES (N'LP_VIP', 250000.00, N'12 - 22 người', N'VIP');
GO

INSERT INTO [dbo].[NHACUNGCAP] ([MaNCC], [DiaChi], [SoDienThoai], [TenNCC]) VALUES (N'NCC01', N'12 Nguyễn Văn Cừ, Quận 5, TP.HCM', N'02838221111', N'Công ty TNHH Đồ uống Phương Bình');
INSERT INTO [dbo].[NHACUNGCAP] ([MaNCC], [DiaChi], [SoDienThoai], [TenNCC]) VALUES (N'NCC02', N'45 Trần Phú, Quận 5, TP.HCM', N'02839003322', N'Thực phẩm Khô Sài Gòn');
INSERT INTO [dbo].[NHACUNGCAP] ([MaNCC], [DiaChi], [SoDienThoai], [TenNCC]) VALUES (N'NCC03', N'78 Đại lộ Hòa Bình, Cần Thơ', N'02923774455', N'Nông sản Trái cây Miền Tây');
INSERT INTO [dbo].[NHACUNGCAP] ([MaNCC], [DiaChi], [SoDienThoai], [TenNCC]) VALUES (N'NCC04', N'201 Lý Thường Kiệt, Quận 10, TP.HCM', N'02838226677', N'Công ty CP Nước giải khát Sài Gòn');
GO

INSERT INTO [dbo].[NHANVIEN] ([MaNV], [ChucDanh], [HoTen], [NgayVaoLam], [SoDienThoai]) VALUES (N'NV01', N'Quản lý', N'Nguyễn Xuân Huy', N'2023-01-10', N'0901111222');
INSERT INTO [dbo].[NHANVIEN] ([MaNV], [ChucDanh], [HoTen], [NgayVaoLam], [SoDienThoai]) VALUES (N'NV02', N'Nhân viên', N'Phạm Thái Tùng', N'2024-03-15', N'0902222333');
INSERT INTO [dbo].[NHANVIEN] ([MaNV], [ChucDanh], [HoTen], [NgayVaoLam], [SoDienThoai]) VALUES (N'NV03', N'Nhân viên', N'Vũ Đức Huy', N'2024-08-01', N'0903333444');
INSERT INTO [dbo].[NHANVIEN] ([MaNV], [ChucDanh], [HoTen], [NgayVaoLam], [SoDienThoai]) VALUES (N'NV04', N'Nhân viên', N'Trần Minh Khoa', N'2025-02-20', N'0904444555');
GO

SET IDENTITY_INSERT [dbo].[NHATKY] ON;
INSERT INTO [dbo].[NHATKY] ([MaNK], [ChiTiet], [DoiTuong], [HanhDong], [MaDoiTuong], [ThoiGian], [MaTaiKhoan]) VALUES (1, N'Nhân viên NV02 xác nhận phiếu đặt phòng DP-0001 của phòng VIP01 (2026-12-23 09:30 - 12:00).', N'PHIEUDATPHONG', N'XAC_NHAN_DAT_PHONG', N'DP-0001', N'2026-12-23 09:23:13.627182', N'TK02');
INSERT INTO [dbo].[NHATKY] ([MaNK], [ChiTiet], [DoiTuong], [HanhDong], [MaDoiTuong], [ThoiGian], [MaTaiKhoan]) VALUES (2, N'Chuyển trạng thái phòng VIP01: Trống -> Đang hát', N'PHONGHAT', N'CAP_NHAT_TRANG_THAI_PHONG', N'VIP01', N'2026-12-23 09:23:39.916781', N'TK02');
INSERT INTO [dbo].[NHATKY] ([MaNK], [ChiTiet], [DoiTuong], [HanhDong], [MaDoiTuong], [ThoiGian], [MaTaiKhoan]) VALUES (3, N'Đã kiểm tra chứng từ và phê duyệt nhập kho.', N'PHIEUNHAPHANG', N'PHE_DUYET_NHAP_KHO', N'NH-0015', N'2026-12-23 09:26:41.313065', N'TK01');
INSERT INTO [dbo].[NHATKY] ([MaNK], [ChiTiet], [DoiTuong], [HanhDong], [MaDoiTuong], [ThoiGian], [MaTaiKhoan]) VALUES (4, N'Tên: Đào tiên | Giá: 2000000 | Tồn: 10', N'DICHVU', N'THEM_DICH_VU', N'DV11', N'2026-12-23 09:27:36.911650', N'TK01');
INSERT INTO [dbo].[NHATKY] ([MaNK], [ChiTiet], [DoiTuong], [HanhDong], [MaDoiTuong], [ThoiGian], [MaTaiKhoan]) VALUES (5, N'Nhân viên NV02 xác nhận & giao đơn DV-0009 cho phòng P05 và trừ kho.', N'PHIEUGOIDICHVU', N'XAC_NHAN_GOI_DICH_VU', N'DV-0009', N'2026-12-23 09:28:52.439661', N'TK02');
INSERT INTO [dbo].[NHATKY] ([MaNK], [ChiTiet], [DoiTuong], [HanhDong], [MaDoiTuong], [ThoiGian], [MaTaiKhoan]) VALUES (6, N'Nhân viên NV02 xác nhận & giao đơn DV-0010 cho phòng P05 và trừ kho.', N'PHIEUGOIDICHVU', N'XAC_NHAN_GOI_DICH_VU', N'DV-0010', N'2026-12-23 09:29:25.934228', N'TK02');
INSERT INTO [dbo].[NHATKY] ([MaNK], [ChiTiet], [DoiTuong], [HanhDong], [MaDoiTuong], [ThoiGian], [MaTaiKhoan]) VALUES (19, N'Hệ thống tự động hủy phiếu gọi dịch vụ DV-0008 (trạng thái cũ: Chờ xác nhận) do phòng P05 đã thanh toán kết thúc phiên.', N'PHIEUGOIDICHVU', N'TU_DONG_HUY_GOI_DICH_VU', N'DV-0008', N'2026-12-23 09:37:42.917449', N'TK02');
INSERT INTO [dbo].[NHATKY] ([MaNK], [ChiTiet], [DoiTuong], [HanhDong], [MaDoiTuong], [ThoiGian], [MaTaiKhoan]) VALUES (20, N'Nhân viên NV02 chốt hóa đơn HD-0019 phòng P05 (Tiền mặt), tổng 4255500đ, cộng 425 điểm, chuyển phòng sang Đang dọn, tự động hủy 1 phiếu dịch vụ chưa giao.', N'HOADON', N'CHOT_THANH_TOAN', N'HD-0019', N'2026-12-23 09:37:42.925677', N'TK02');
INSERT INTO [dbo].[NHATKY] ([MaNK], [ChiTiet], [DoiTuong], [HanhDong], [MaDoiTuong], [ThoiGian], [MaTaiKhoan]) VALUES (21, N'Chuyển trạng thái phòng P05: Đang dọn -> Trống', N'PHONGHAT', N'CAP_NHAT_TRANG_THAI_PHONG', N'P05', N'2026-12-23 09:39:11.393539', N'TK02');
INSERT INTO [dbo].[NHATKY] ([MaNK], [ChiTiet], [DoiTuong], [HanhDong], [MaDoiTuong], [ThoiGian], [MaTaiKhoan]) VALUES (22, N'Nhân viên NV02 lập phiếu gọi dịch vụ trực tiếp DV-0011 cho phòng VIP01 (mã phiên VIP01-8840).', N'PHIEUGOIDICHVU', N'LAP_PHIEU_GOI_DICH_VU', N'DV-0011', N'2026-12-23 09:40:39.492123', N'TK02');
INSERT INTO [dbo].[NHATKY] ([MaNK], [ChiTiet], [DoiTuong], [HanhDong], [MaDoiTuong], [ThoiGian], [MaTaiKhoan]) VALUES (23, N'Nhân viên NV02 chốt hóa đơn HD-0020 phòng VIP01 (Tiền mặt), tổng 6394500đ, cộng 639 điểm, chuyển phòng sang Đang dọn.', N'HOADON', N'CHOT_THANH_TOAN', N'HD-0020', N'2026-12-23 09:40:59.504351', N'TK02');
INSERT INTO [dbo].[NHATKY] ([MaNK], [ChiTiet], [DoiTuong], [HanhDong], [MaDoiTuong], [ThoiGian], [MaTaiKhoan]) VALUES (24, N'Nhân viên NV02 xác nhận phiếu đặt phòng DP-0002 của phòng P01 (2026-12-24 22:00 - 23:00).', N'PHIEUDATPHONG', N'XAC_NHAN_DAT_PHONG', N'DP-0002', N'2026-12-24 21:59:41.049009', N'TK02');
INSERT INTO [dbo].[NHATKY] ([MaNK], [ChiTiet], [DoiTuong], [HanhDong], [MaDoiTuong], [ThoiGian], [MaTaiKhoan]) VALUES (25, N'Chuyển trạng thái phòng P01: Trống -> Đang hát', N'PHONGHAT', N'CAP_NHAT_TRANG_THAI_PHONG', N'P01', N'2026-12-24 22:00:07.523271', N'TK02');
SET IDENTITY_INSERT [dbo].[NHATKY] OFF;
GO

INSERT INTO [dbo].[NHOMCHUCNANG] ([MaNhomCN], [NhanVaiTro], [TenNhomCN], [ThuTu]) VALUES (1, N'Nhân viên', N'Vận hành quán', 1);
INSERT INTO [dbo].[NHOMCHUCNANG] ([MaNhomCN], [NhanVaiTro], [TenNhomCN], [ThuTu]) VALUES (2, N'Quản lý', N'Giám sát & Phê duyệt', 2);
INSERT INTO [dbo].[NHOMCHUCNANG] ([MaNhomCN], [NhanVaiTro], [TenNhomCN], [ThuTu]) VALUES (3, N'Quản lý', N'Quản trị hệ thống', 3);
GO

INSERT INTO [dbo].[NHOMDICHVU] ([MaNhomDV], [TenNhomDV], [ThuTu]) VALUES (N'DO_AN', N'Đồ ăn', 1);
INSERT INTO [dbo].[NHOMDICHVU] ([MaNhomDV], [TenNhomDV], [ThuTu]) VALUES (N'THUC_UONG', N'Thức uống', 2);
INSERT INTO [dbo].[NHOMDICHVU] ([MaNhomDV], [TenNhomDV], [ThuTu]) VALUES (N'TRAI_CAY', N'Trái cây', 3);
GO

INSERT INTO [dbo].[NHOMNGUOIDUNG] ([MaNhom], [MaVaiTro], [TenNhom]) VALUES (1, N'KHACH_HANG', N'Khách hàng');
INSERT INTO [dbo].[NHOMNGUOIDUNG] ([MaNhom], [MaVaiTro], [TenNhom]) VALUES (2, N'NHAN_VIEN', N'Nhân viên');
INSERT INTO [dbo].[NHOMNGUOIDUNG] ([MaNhom], [MaVaiTro], [TenNhom]) VALUES (3, N'QUAN_LY', N'Quản lý');
GO

INSERT INTO [dbo].[PHANQUYEN] ([MaCN], [MaNhom], [QuyenThaoTac], [QuyenXem]) VALUES (N'MH06', 2, 1, 1);
INSERT INTO [dbo].[PHANQUYEN] ([MaCN], [MaNhom], [QuyenThaoTac], [QuyenXem]) VALUES (N'MH06', 3, 0, 1);
INSERT INTO [dbo].[PHANQUYEN] ([MaCN], [MaNhom], [QuyenThaoTac], [QuyenXem]) VALUES (N'MH07', 2, 1, 1);
INSERT INTO [dbo].[PHANQUYEN] ([MaCN], [MaNhom], [QuyenThaoTac], [QuyenXem]) VALUES (N'MH08', 2, 1, 1);
INSERT INTO [dbo].[PHANQUYEN] ([MaCN], [MaNhom], [QuyenThaoTac], [QuyenXem]) VALUES (N'MH09', 2, 1, 1);
INSERT INTO [dbo].[PHANQUYEN] ([MaCN], [MaNhom], [QuyenThaoTac], [QuyenXem]) VALUES (N'MH10', 3, 1, 1);
INSERT INTO [dbo].[PHANQUYEN] ([MaCN], [MaNhom], [QuyenThaoTac], [QuyenXem]) VALUES (N'MH11', 2, 1, 1);
INSERT INTO [dbo].[PHANQUYEN] ([MaCN], [MaNhom], [QuyenThaoTac], [QuyenXem]) VALUES (N'MH12', 3, 1, 1);
INSERT INTO [dbo].[PHANQUYEN] ([MaCN], [MaNhom], [QuyenThaoTac], [QuyenXem]) VALUES (N'MH13', 3, 1, 1);
INSERT INTO [dbo].[PHANQUYEN] ([MaCN], [MaNhom], [QuyenThaoTac], [QuyenXem]) VALUES (N'MH14', 3, 1, 1);
INSERT INTO [dbo].[PHANQUYEN] ([MaCN], [MaNhom], [QuyenThaoTac], [QuyenXem]) VALUES (N'MH15', 3, 1, 1);
INSERT INTO [dbo].[PHANQUYEN] ([MaCN], [MaNhom], [QuyenThaoTac], [QuyenXem]) VALUES (N'MH16', 3, 1, 1);
GO

SET IDENTITY_INSERT [dbo].[PHIENDANGNHAP] ON;
INSERT INTO [dbo].[PHIENDANGNHAP] ([MaPhien], [HetHanLuc], [TaoLuc], [Token], [MaTaiKhoan]) VALUES (1, N'2026-12-30 08:56:04.993550', N'2026-12-23 08:56:04.993550', N'4a114a21-b61d-41f2-918e-2117861d6bac', N'TK02');
INSERT INTO [dbo].[PHIENDANGNHAP] ([MaPhien], [HetHanLuc], [TaoLuc], [Token], [MaTaiKhoan]) VALUES (2, N'2026-12-30 08:56:05.360167', N'2026-12-23 08:56:05.360167', N'0751a7ae-9739-4bbb-9a27-48c49fcd65db', N'TK05');
INSERT INTO [dbo].[PHIENDANGNHAP] ([MaPhien], [HetHanLuc], [TaoLuc], [Token], [MaTaiKhoan]) VALUES (3, N'2026-12-30 09:04:06.040836', N'2026-12-23 09:04:06.040836', N'4f05b3eb-aaf9-4f79-829b-9f7c832cb4be', N'TK05');
INSERT INTO [dbo].[PHIENDANGNHAP] ([MaPhien], [HetHanLuc], [TaoLuc], [Token], [MaTaiKhoan]) VALUES (4, N'2026-12-30 09:04:12.467594', N'2026-12-23 09:04:12.467594', N'6f6bdf54-3202-415d-a5cb-8d925a3895aa', N'TK02');
INSERT INTO [dbo].[PHIENDANGNHAP] ([MaPhien], [HetHanLuc], [TaoLuc], [Token], [MaTaiKhoan]) VALUES (5, N'2026-12-30 09:04:19.664998', N'2026-12-23 09:04:19.664998', N'2c40451e-5b49-46f7-93b0-9039f704d5f8', N'TK01');
INSERT INTO [dbo].[PHIENDANGNHAP] ([MaPhien], [HetHanLuc], [TaoLuc], [Token], [MaTaiKhoan]) VALUES (6, N'2026-12-30 09:05:35.912106', N'2026-12-23 09:05:35.912106', N'9fb198f8-79d5-4c46-92bf-fb5d6424041b', N'TK05');
INSERT INTO [dbo].[PHIENDANGNHAP] ([MaPhien], [HetHanLuc], [TaoLuc], [Token], [MaTaiKhoan]) VALUES (7, N'2026-12-30 09:05:42.323685', N'2026-12-23 09:05:42.323685', N'b001a7ed-257e-4da6-a875-20f4eeddd1d9', N'TK02');
INSERT INTO [dbo].[PHIENDANGNHAP] ([MaPhien], [HetHanLuc], [TaoLuc], [Token], [MaTaiKhoan]) VALUES (8, N'2026-12-30 09:05:49.505032', N'2026-12-23 09:05:49.505032', N'2c587058-5d96-47d0-82ab-18bcc0b41fb2', N'TK01');
INSERT INTO [dbo].[PHIENDANGNHAP] ([MaPhien], [HetHanLuc], [TaoLuc], [Token], [MaTaiKhoan]) VALUES (9, N'2026-12-30 09:06:17.378342', N'2026-12-23 09:06:17.378342', N'06f36483-73a2-401b-bf81-c5fc8c445d68', N'TK05');
INSERT INTO [dbo].[PHIENDANGNHAP] ([MaPhien], [HetHanLuc], [TaoLuc], [Token], [MaTaiKhoan]) VALUES (10, N'2026-12-30 09:06:23.787229', N'2026-12-23 09:06:23.787229', N'c457773c-00c0-4ed4-97b8-c26f18481f4d', N'TK02');
INSERT INTO [dbo].[PHIENDANGNHAP] ([MaPhien], [HetHanLuc], [TaoLuc], [Token], [MaTaiKhoan]) VALUES (11, N'2026-12-30 09:06:30.973783', N'2026-12-23 09:06:30.973783', N'ac62e43b-d2bc-4019-a10a-6a0fd7f53388', N'TK01');
INSERT INTO [dbo].[PHIENDANGNHAP] ([MaPhien], [HetHanLuc], [TaoLuc], [Token], [MaTaiKhoan]) VALUES (14, N'2026-12-30 09:23:03.606284', N'2026-12-23 09:23:03.606284', N'483a96de-8320-483a-82be-029188e35428', N'TK02');
INSERT INTO [dbo].[PHIENDANGNHAP] ([MaPhien], [HetHanLuc], [TaoLuc], [Token], [MaTaiKhoan]) VALUES (15, N'2026-12-30 09:26:08.994880', N'2026-12-23 09:26:08.994880', N'c4d15337-4776-47f0-9fb1-25d17e1ffe78', N'TK01');
INSERT INTO [dbo].[PHIENDANGNHAP] ([MaPhien], [HetHanLuc], [TaoLuc], [Token], [MaTaiKhoan]) VALUES (16, N'2026-12-30 09:28:33.101205', N'2026-12-23 09:28:33.101205', N'0a6c0951-21f9-4aae-ae60-88fad7e17c0d', N'TK02');
INSERT INTO [dbo].[PHIENDANGNHAP] ([MaPhien], [HetHanLuc], [TaoLuc], [Token], [MaTaiKhoan]) VALUES (17, N'2026-12-30 09:28:33.305326', N'2026-12-23 09:28:33.305326', N'432302a7-812c-4026-bf35-d538c6700a64', N'TK02');
INSERT INTO [dbo].[PHIENDANGNHAP] ([MaPhien], [HetHanLuc], [TaoLuc], [Token], [MaTaiKhoan]) VALUES (18, N'2026-12-30 09:28:44.055803', N'2026-12-23 09:28:44.055803', N'e52045b5-f5d9-45d2-9465-75f539607092', N'TK02');
INSERT INTO [dbo].[PHIENDANGNHAP] ([MaPhien], [HetHanLuc], [TaoLuc], [Token], [MaTaiKhoan]) VALUES (19, N'2026-12-30 09:28:45.107356', N'2026-12-23 09:28:45.107356', N'81851ce4-063b-42c9-9015-8ff34c127543', N'TK02');
INSERT INTO [dbo].[PHIENDANGNHAP] ([MaPhien], [HetHanLuc], [TaoLuc], [Token], [MaTaiKhoan]) VALUES (20, N'2026-12-30 09:29:53.888356', N'2026-12-23 09:29:53.888356', N'8736bcbc-a82c-4b88-b41f-a9886ecb18a7', N'TK02');
INSERT INTO [dbo].[PHIENDANGNHAP] ([MaPhien], [HetHanLuc], [TaoLuc], [Token], [MaTaiKhoan]) VALUES (21, N'2026-12-30 09:29:55.149341', N'2026-12-23 09:29:55.149341', N'ca06bc95-def3-4a7d-8b8f-6f383400010a', N'TK02');
INSERT INTO [dbo].[PHIENDANGNHAP] ([MaPhien], [HetHanLuc], [TaoLuc], [Token], [MaTaiKhoan]) VALUES (22, N'2026-12-30 09:30:39.903566', N'2026-12-23 09:30:39.903566', N'eaf7cb9f-0a19-4a17-9ebf-ef35d70894d8', N'TK02');
INSERT INTO [dbo].[PHIENDANGNHAP] ([MaPhien], [HetHanLuc], [TaoLuc], [Token], [MaTaiKhoan]) VALUES (23, N'2026-12-30 09:30:41.186560', N'2026-12-23 09:30:41.186560', N'111096bf-1f09-45f1-9410-686f6cb49675', N'TK02');
INSERT INTO [dbo].[PHIENDANGNHAP] ([MaPhien], [HetHanLuc], [TaoLuc], [Token], [MaTaiKhoan]) VALUES (24, N'2026-12-30 09:31:22.559099', N'2026-12-23 09:31:22.559099', N'bb12ec70-50e3-404e-ba02-e2315b46c0db', N'TK02');
INSERT INTO [dbo].[PHIENDANGNHAP] ([MaPhien], [HetHanLuc], [TaoLuc], [Token], [MaTaiKhoan]) VALUES (25, N'2026-12-30 09:31:23.804327', N'2026-12-23 09:31:23.804327', N'6c94279e-47ac-4870-b54d-09e3e374457d', N'TK02');
INSERT INTO [dbo].[PHIENDANGNHAP] ([MaPhien], [HetHanLuc], [TaoLuc], [Token], [MaTaiKhoan]) VALUES (28, N'2026-12-31 22:00:45.940264', N'2026-12-24 22:00:45.940264', N'ff657a87-359b-48c8-bbdd-fcfaca23bc28', N'TK05');
SET IDENTITY_INSERT [dbo].[PHIENDANGNHAP] OFF;
GO

SET IDENTITY_INSERT [dbo].[PHIENPHONG] ON;
INSERT INTO [dbo].[PHIENPHONG] ([MaPhienPhong], [DangMo], [GioRaDuKien], [GioVao], [HangThanhVienSnapshot], [MaPhienCode], [TenKhach], [TienCoc], [MaKH], [MaNV], [MaPhieuDat], [MaPhong], [NgayVao]) VALUES (1, 0, N'21:00:00', N'18:30:00', N'Vàng', N'P05-8421', N'Mai Giang Đông Gun', 150000.00, N'TV-0345', N'NV02', NULL, N'P05', NULL);
INSERT INTO [dbo].[PHIENPHONG] ([MaPhienPhong], [DangMo], [GioRaDuKien], [GioVao], [HangThanhVienSnapshot], [MaPhienCode], [TenKhach], [TienCoc], [MaKH], [MaNV], [MaPhieuDat], [MaPhong], [NgayVao]) VALUES (2, 1, N'21:30:00', N'19:00:00', N'Bạc', N'VIP02-3915', N'Nguyễn Phương Bình', 200000.00, N'TV-0102', N'NV02', NULL, N'VIP02', NULL);
INSERT INTO [dbo].[PHIENPHONG] ([MaPhienPhong], [DangMo], [GioRaDuKien], [GioVao], [HangThanhVienSnapshot], [MaPhienCode], [TenKhach], [TienCoc], [MaKH], [MaNV], [MaPhieuDat], [MaPhong], [NgayVao]) VALUES (3, 1, N'21:45:00', N'19:15:00', N'Thường', N'VIP03-6204', N'Lê Hoàng Nam', 200000.00, N'TV-0088', N'NV02', NULL, N'VIP03', NULL);
INSERT INTO [dbo].[PHIENPHONG] ([MaPhienPhong], [DangMo], [GioRaDuKien], [GioVao], [HangThanhVienSnapshot], [MaPhienCode], [TenKhach], [TienCoc], [MaKH], [MaNV], [MaPhieuDat], [MaPhong], [NgayVao]) VALUES (4, 0, N'12:00:00', N'09:30:00', N'Vàng', N'VIP01-8840', N'Mai Giang Đông Gun', 0.00, N'TV-0345', N'NV02', N'DP-0001', N'VIP01', NULL);
INSERT INTO [dbo].[PHIENPHONG] ([MaPhienPhong], [DangMo], [GioRaDuKien], [GioVao], [HangThanhVienSnapshot], [MaPhienCode], [TenKhach], [TienCoc], [MaKH], [MaNV], [MaPhieuDat], [MaPhong], [NgayVao]) VALUES (5, 1, N'23:00:00', N'22:00:00', N'Vàng', N'P01-1598', N'Mai Giang Đông Gun', 0.00, N'TV-0345', N'NV02', N'DP-0002', N'P01', N'2026-12-24');
SET IDENTITY_INSERT [dbo].[PHIENPHONG] OFF;
GO

INSERT INTO [dbo].[PHIEUDATPHONG] ([MaPhieuDat], [GhiChu], [GioBatDau], [GioKetThuc], [KenhDat], [NgayHat], [NgayLap], [SoNguoi], [TienCoc], [TrangThai], [XacNhanQua], [MaKH], [MaNV], [MaPhong]) VALUES (N'DP-0001', N'', N'09:30:00', N'12:00:00', N'Online', N'2026-12-23', N'2026-12-23 09:22:42.245087', 6, 0.00, N'Đã trả phòng', N'SMS', N'TV-0345', N'NV02', N'VIP01');
INSERT INTO [dbo].[PHIEUDATPHONG] ([MaPhieuDat], [GhiChu], [GioBatDau], [GioKetThuc], [KenhDat], [NgayHat], [NgayLap], [SoNguoi], [TienCoc], [TrangThai], [XacNhanQua], [MaKH], [MaNV], [MaPhong]) VALUES (N'DP-0002', N'', N'22:00:00', N'23:00:00', N'Online', N'2026-12-24', N'2026-12-24 21:59:15.970266', 6, 0.00, N'Đã nhận phòng', N'SMS', N'TV-0345', N'NV02', N'P01');
GO

INSERT INTO [dbo].[PHIEUGOIDICHVU] ([MaPhieuGoi], [GhiChu], [KenhGoi], [NguoiGhi], [ThoiGianGoi], [TrangThai], [MaKH], [MaNV], [MaPhienPhong], [MaPhong]) VALUES (N'DV-0001', NULL, N'Tại phòng', N'Phạm Thái Tùng', N'2026-12-20 18:30:00.000000', N'Đã thanh toán', N'TV-0102', N'NV02', NULL, N'P01');
INSERT INTO [dbo].[PHIEUGOIDICHVU] ([MaPhieuGoi], [GhiChu], [KenhGoi], [NguoiGhi], [ThoiGianGoi], [TrangThai], [MaKH], [MaNV], [MaPhienPhong], [MaPhong]) VALUES (N'DV-0002', NULL, N'Online', N'Huỳnh Thanh Thảo', N'2026-12-21 20:00:00.000000', N'Đã thanh toán', N'TV-0360', N'NV03', NULL, N'L01');
INSERT INTO [dbo].[PHIEUGOIDICHVU] ([MaPhieuGoi], [GhiChu], [KenhGoi], [NguoiGhi], [ThoiGianGoi], [TrangThai], [MaKH], [MaNV], [MaPhienPhong], [MaPhong]) VALUES (N'DV-0003', NULL, N'Tại phòng', N'Phạm Thái Tùng', N'2026-12-22 20:10:00.000000', N'Đã thanh toán', N'TV-0211', N'NV02', NULL, N'VIP01');
INSERT INTO [dbo].[PHIEUGOIDICHVU] ([MaPhieuGoi], [GhiChu], [KenhGoi], [NguoiGhi], [ThoiGianGoi], [TrangThai], [MaKH], [MaNV], [MaPhienPhong], [MaPhong]) VALUES (N'DV-0004', NULL, N'Online', N'Mai Giang Đông Gun', N'2026-12-23 18:45:00.000000', N'Đã thanh toán', N'TV-0345', N'NV02', 1, N'P05');
INSERT INTO [dbo].[PHIEUGOIDICHVU] ([MaPhieuGoi], [GhiChu], [KenhGoi], [NguoiGhi], [ThoiGianGoi], [TrangThai], [MaKH], [MaNV], [MaPhienPhong], [MaPhong]) VALUES (N'DV-0005', NULL, N'Tại phòng', N'Phạm Thái Tùng', N'2026-12-23 19:10:00.000000', N'Đã giao', N'TV-0102', N'NV02', 2, N'VIP02');
INSERT INTO [dbo].[PHIEUGOIDICHVU] ([MaPhieuGoi], [GhiChu], [KenhGoi], [NguoiGhi], [ThoiGianGoi], [TrangThai], [MaKH], [MaNV], [MaPhienPhong], [MaPhong]) VALUES (N'DV-0006', NULL, N'Tại phòng', N'Phạm Thái Tùng', N'2026-12-23 19:30:00.000000', N'Đã giao', N'TV-0088', N'NV02', 3, N'VIP03');
INSERT INTO [dbo].[PHIEUGOIDICHVU] ([MaPhieuGoi], [GhiChu], [KenhGoi], [NguoiGhi], [ThoiGianGoi], [TrangThai], [MaKH], [MaNV], [MaPhienPhong], [MaPhong]) VALUES (N'DV-0007', NULL, N'Online', N'Nguyễn Phương Bình', N'2026-12-23 19:20:00.000000', N'Chờ xác nhận', N'TV-0102', NULL, 2, N'VIP02');
INSERT INTO [dbo].[PHIEUGOIDICHVU] ([MaPhieuGoi], [GhiChu], [KenhGoi], [NguoiGhi], [ThoiGianGoi], [TrangThai], [MaKH], [MaNV], [MaPhienPhong], [MaPhong]) VALUES (N'DV-0008', N'Tự động hủy do phòng đã thanh toán kết thúc phiên', N'Online', N'Mai Giang Đông Gun', N'2026-12-23 19:25:00.000000', N'Đã hủy', N'TV-0345', NULL, 1, N'P05');
INSERT INTO [dbo].[PHIEUGOIDICHVU] ([MaPhieuGoi], [GhiChu], [KenhGoi], [NguoiGhi], [ThoiGianGoi], [TrangThai], [MaKH], [MaNV], [MaPhienPhong], [MaPhong]) VALUES (N'DV-0009', NULL, N'Online', N'Mai Giang Đông Gun', N'2026-12-23 09:28:02.492812', N'Đã thanh toán', N'TV-0345', N'NV02', 1, N'P05');
INSERT INTO [dbo].[PHIEUGOIDICHVU] ([MaPhieuGoi], [GhiChu], [KenhGoi], [NguoiGhi], [ThoiGianGoi], [TrangThai], [MaKH], [MaNV], [MaPhienPhong], [MaPhong]) VALUES (N'DV-0010', NULL, N'Online', N'Mai Giang Đông Gun', N'2026-12-23 09:29:21.329968', N'Đã thanh toán', N'TV-0345', N'NV02', 1, N'P05');
INSERT INTO [dbo].[PHIEUGOIDICHVU] ([MaPhieuGoi], [GhiChu], [KenhGoi], [NguoiGhi], [ThoiGianGoi], [TrangThai], [MaKH], [MaNV], [MaPhienPhong], [MaPhong]) VALUES (N'DV-0011', NULL, N'Tại phòng', N'Phạm Thái Tùng', N'2026-12-23 09:40:39.486057', N'Đã thanh toán', N'TV-0345', N'NV02', 4, N'VIP01');
GO

INSERT INTO [dbo].[PHIEUNHAPHANG] ([MaPhieuNhap], [DoiChieu], [GhiChu], [LyDoPhanHoi], [MaDonGiaoHang], [NgayLap], [NguoiGiao], [NhaCungCapTen], [ThoiGianDuyet], [TongTienNhap], [TrangThai], [MaNVLap], [MaQLDuyet]) VALUES (N'NH-0011', N'Khớp', N'Nhập kho hạt hướng dương và mực xé', N'Đã duyệt nhập đủ số lượng.', N'DG-2026-0911', N'2026-12-16 16:00:00.000000', N'Ngô Bảo Nam', N'Nhà phân phối Đồ Ăn Vặt An Phú', N'2026-12-16 16:30:00.000000', 950000.00, N'Đã nhập kho', N'NV03', N'NV01');
INSERT INTO [dbo].[PHIEUNHAPHANG] ([MaPhieuNhap], [DoiChieu], [GhiChu], [LyDoPhanHoi], [MaDonGiaoHang], [NgayLap], [NguoiGiao], [NhaCungCapTen], [ThoiGianDuyet], [TongTienNhap], [TrangThai], [MaNVLap], [MaQLDuyet]) VALUES (N'NH-0012', N'Chênh lệch', N'Đơn giá nhập tăng bất thường', N'Đơn giá vượt mức hợp đồng 15%, đề nghị NCC báo giá lại.', N'DG-2026-0912', N'2026-12-18 09:10:00.000000', N'Võ Quang Huy', N'Công ty Thực Phẩm Nhanh HCM', N'2026-12-18 09:50:00.000000', 960000.00, N'Từ chối duyệt', N'NV02', N'NV01');
INSERT INTO [dbo].[PHIEUNHAPHANG] ([MaPhieuNhap], [DoiChieu], [GhiChu], [LyDoPhanHoi], [MaDonGiaoHang], [NgayLap], [NguoiGiao], [NhaCungCapTen], [ThoiGianDuyet], [TongTienNhap], [TrangThai], [MaNVLap], [MaQLDuyet]) VALUES (N'NH-0013', N'Khớp', N'Trái cây tươi phục vụ cuối tuần', N'Hàng tươi đạt chất lượng.', N'DG-2026-0913', N'2026-12-20 14:20:00.000000', N'Phạm Thị Lan', N'Nông sản Tươi Sạch Đà Lạt', N'2026-12-20 15:00:00.000000', 1407000.00, N'Đã nhập kho', N'NV03', N'NV01');
INSERT INTO [dbo].[PHIEUNHAPHANG] ([MaPhieuNhap], [DoiChieu], [GhiChu], [LyDoPhanHoi], [MaDonGiaoHang], [NgayLap], [NguoiGiao], [NhaCungCapTen], [ThoiGianDuyet], [TongTienNhap], [TrangThai], [MaNVLap], [MaQLDuyet]) VALUES (N'NH-0014', N'Khớp', N'Nhập định kỳ đầu tuần', N'Đã đối chiếu hóa đơn đỏ.', N'DG-2026-0914', N'2026-12-22 10:00:00.000000', N'Lê Minh Tài', N'Nhà phân phối Bia Heineken VN', N'2026-12-22 10:45:00.000000', 1368000.00, N'Đã nhập kho', N'NV02', N'NV01');
INSERT INTO [dbo].[PHIEUNHAPHANG] ([MaPhieuNhap], [DoiChieu], [GhiChu], [LyDoPhanHoi], [MaDonGiaoHang], [NgayLap], [NguoiGiao], [NhaCungCapTen], [ThoiGianDuyet], [TongTienNhap], [TrangThai], [MaNVLap], [MaQLDuyet]) VALUES (N'NH-0015', N'Khớp', N'Bổ sung Bia Tiger và Khô bò sắp hết', N'Đã kiểm tra chứng từ và phê duyệt nhập kho.', N'DG-2026-0915', N'2026-12-23 15:30:00.000000', N'Trần Văn Vận', N'Tổng Kho Bia & Nước Ngọt Miền Nam', N'2026-12-23 09:26:41.299908', 1664000.00, N'Đã nhập kho', N'NV02', N'NV01');
INSERT INTO [dbo].[PHIEUNHAPHANG] ([MaPhieuNhap], [DoiChieu], [GhiChu], [LyDoPhanHoi], [MaDonGiaoHang], [NgayLap], [NguoiGiao], [NhaCungCapTen], [ThoiGianDuyet], [TongTienNhap], [TrangThai], [MaNVLap], [MaQLDuyet]) VALUES (N'NH-0016', N'Khớp', N'Bổ sung khẩn mặt hàng Coca-Cola đang hết tồn', NULL, N'DG-2026-0916', N'2026-12-23 17:15:00.000000', N'Nguyễn Văn Giao', N'Công ty TNHH Giải Khát Sài Gòn', NULL, 528000.00, N'Chờ duyệt', N'NV02', NULL);
GO

INSERT INTO [dbo].[PHONGHAT] ([MaPhong], [CapNhatLuc], [GiaTheoGio], [SucChua], [TenPhong], [TrangThai], [MaLoaiPhong]) VALUES (N'L01', N'2026-12-23 08:54:43.424956', 260000.00, 20, N'Phòng Lớn 01', N'Trống', N'LP_LON');
INSERT INTO [dbo].[PHONGHAT] ([MaPhong], [CapNhatLuc], [GiaTheoGio], [SucChua], [TenPhong], [TrangThai], [MaLoaiPhong]) VALUES (N'L02', N'2026-12-23 08:54:43.424956', 280000.00, 25, N'Phòng Lớn 02', N'Bảo trì', N'LP_LON');
INSERT INTO [dbo].[PHONGHAT] ([MaPhong], [CapNhatLuc], [GiaTheoGio], [SucChua], [TenPhong], [TrangThai], [MaLoaiPhong]) VALUES (N'P01', N'2026-12-24 22:00:07.518079', 120000.00, 6, N'Phòng 01', N'Đang hát', N'LP_NHO');
INSERT INTO [dbo].[PHONGHAT] ([MaPhong], [CapNhatLuc], [GiaTheoGio], [SucChua], [TenPhong], [TrangThai], [MaLoaiPhong]) VALUES (N'P02', N'2026-12-23 08:54:43.424956', 120000.00, 6, N'Phòng 02', N'Đang dọn', N'LP_NHO');
INSERT INTO [dbo].[PHONGHAT] ([MaPhong], [CapNhatLuc], [GiaTheoGio], [SucChua], [TenPhong], [TrangThai], [MaLoaiPhong]) VALUES (N'P03', N'2026-12-23 08:54:43.424956', 150000.00, 10, N'Phòng 03', N'Trống', N'LP_THUONG');
INSERT INTO [dbo].[PHONGHAT] ([MaPhong], [CapNhatLuc], [GiaTheoGio], [SucChua], [TenPhong], [TrangThai], [MaLoaiPhong]) VALUES (N'P04', N'2026-12-23 08:54:43.424956', 150000.00, 10, N'Phòng 04', N'Trống', N'LP_THUONG');
INSERT INTO [dbo].[PHONGHAT] ([MaPhong], [CapNhatLuc], [GiaTheoGio], [SucChua], [TenPhong], [TrangThai], [MaLoaiPhong]) VALUES (N'P05', N'2026-12-23 09:39:11.391845', 150000.00, 10, N'Phòng 05', N'Trống', N'LP_THUONG');
INSERT INTO [dbo].[PHONGHAT] ([MaPhong], [CapNhatLuc], [GiaTheoGio], [SucChua], [TenPhong], [TrangThai], [MaLoaiPhong]) VALUES (N'VIP01', N'2026-12-23 09:40:59.500711', 250000.00, 15, N'Phòng VIP 01', N'Đang dọn', N'LP_VIP');
INSERT INTO [dbo].[PHONGHAT] ([MaPhong], [CapNhatLuc], [GiaTheoGio], [SucChua], [TenPhong], [TrangThai], [MaLoaiPhong]) VALUES (N'VIP02', N'2026-12-23 08:54:43.424956', 300000.00, 20, N'Phòng VIP 02', N'Đang hát', N'LP_VIP');
INSERT INTO [dbo].[PHONGHAT] ([MaPhong], [CapNhatLuc], [GiaTheoGio], [SucChua], [TenPhong], [TrangThai], [MaLoaiPhong]) VALUES (N'VIP03', N'2026-12-23 08:54:43.424956', 320000.00, 22, N'Phòng VIP 03', N'Đang hát', N'LP_VIP');
GO

INSERT INTO [dbo].[TAIKHOAN] ([MaTaiKhoan], [MatKhauHash], [TenDangNhap], [TrangThai], [MaKH], [MaNV], [MaNhom]) VALUES (N'TK01', N'$2a$10$7uyE5qMRfRZekHYCExwEkeriXHQkCjf.0tDKbPbvuktozQWDQbH0K', N'quanly', N'Hoạt động', NULL, N'NV01', 3);
INSERT INTO [dbo].[TAIKHOAN] ([MaTaiKhoan], [MatKhauHash], [TenDangNhap], [TrangThai], [MaKH], [MaNV], [MaNhom]) VALUES (N'TK02', N'$2a$10$7uyE5qMRfRZekHYCExwEkeriXHQkCjf.0tDKbPbvuktozQWDQbH0K', N'nhanvien', N'Hoạt động', NULL, N'NV02', 2);
INSERT INTO [dbo].[TAIKHOAN] ([MaTaiKhoan], [MatKhauHash], [TenDangNhap], [TrangThai], [MaKH], [MaNV], [MaNhom]) VALUES (N'TK03', N'$2a$10$7uyE5qMRfRZekHYCExwEkeriXHQkCjf.0tDKbPbvuktozQWDQbH0K', N'nhanvien2', N'Hoạt động', NULL, N'NV03', 2);
INSERT INTO [dbo].[TAIKHOAN] ([MaTaiKhoan], [MatKhauHash], [TenDangNhap], [TrangThai], [MaKH], [MaNV], [MaNhom]) VALUES (N'TK04', N'$2a$10$7uyE5qMRfRZekHYCExwEkeriXHQkCjf.0tDKbPbvuktozQWDQbH0K', N'nhanvien3', N'Đã khóa', NULL, N'NV04', 2);
INSERT INTO [dbo].[TAIKHOAN] ([MaTaiKhoan], [MatKhauHash], [TenDangNhap], [TrangThai], [MaKH], [MaNV], [MaNhom]) VALUES (N'TK05', N'$2a$10$7uyE5qMRfRZekHYCExwEkeriXHQkCjf.0tDKbPbvuktozQWDQbH0K', N'0988123456', N'Hoạt động', N'TV-0345', NULL, 1);
INSERT INTO [dbo].[TAIKHOAN] ([MaTaiKhoan], [MatKhauHash], [TenDangNhap], [TrangThai], [MaKH], [MaNV], [MaNhom]) VALUES (N'TK06', N'$2a$10$7uyE5qMRfRZekHYCExwEkeriXHQkCjf.0tDKbPbvuktozQWDQbH0K', N'0912345678', N'Hoạt động', N'TV-0102', NULL, 1);
INSERT INTO [dbo].[TAIKHOAN] ([MaTaiKhoan], [MatKhauHash], [TenDangNhap], [TrangThai], [MaKH], [MaNV], [MaNhom]) VALUES (N'TK07', N'$2a$10$7uyE5qMRfRZekHYCExwEkeriXHQkCjf.0tDKbPbvuktozQWDQbH0K', N'0909888777', N'Hoạt động', N'TV-0088', NULL, 1);
INSERT INTO [dbo].[TAIKHOAN] ([MaTaiKhoan], [MatKhauHash], [TenDangNhap], [TrangThai], [MaKH], [MaNV], [MaNhom]) VALUES (N'TK08', N'$2a$10$7uyE5qMRfRZekHYCExwEkeriXHQkCjf.0tDKbPbvuktozQWDQbH0K', N'0934555666', N'Hoạt động', N'TV-0211', NULL, 1);
GO

INSERT INTO [dbo].[THAMSO] ([MaTS], [GhiChu], [GiaTri], [TenTS]) VALUES (N'TS01', N'Làm tròn thời lượng hát lên mốc 15 phút', 15.00, N'Phút làm tròn giờ hát');
INSERT INTO [dbo].[THAMSO] ([MaTS], [GhiChu], [GiaTri], [TenTS]) VALUES (N'TS02', N'Tự hủy phiếu đặt phòng quá hạn giữ phòng', 15.00, N'Phút giữ phòng chờ xác nhận');
INSERT INTO [dbo].[THAMSO] ([MaTS], [GhiChu], [GiaTri], [TenTS]) VALUES (N'TS03', N'Áp dụng khung 17:00 - 24:00', 1.20, N'Hệ số giờ cao điểm');
INSERT INTO [dbo].[THAMSO] ([MaTS], [GhiChu], [GiaTri], [TenTS]) VALUES (N'TS04', N'Áp dụng cuối tuần và ngày lễ', 1.35, N'Hệ số cuối tuần / ngày lễ');
INSERT INTO [dbo].[THAMSO] ([MaTS], [GhiChu], [GiaTri], [TenTS]) VALUES (N'TS05', N'Ưu đãi 5% cho hạng Bạc', 5.00, N'Phần trăm giảm hạng Bạc');
INSERT INTO [dbo].[THAMSO] ([MaTS], [GhiChu], [GiaTri], [TenTS]) VALUES (N'TS06', N'Ưu đãi 10% cho hạng Vàng', 10.00, N'Phần trăm giảm hạng Vàng');
INSERT INTO [dbo].[THAMSO] ([MaTS], [GhiChu], [GiaTri], [TenTS]) VALUES (N'TS07', N'10.000đ = 1 điểm', 10000.00, N'Số tiền (đ) cho 1 điểm tích lũy');
INSERT INTO [dbo].[THAMSO] ([MaTS], [GhiChu], [GiaTri], [TenTS]) VALUES (N'TS08', N'Từ 50 điểm nâng lên hạng Bạc', 50.00, N'Ngưỡng điểm nâng hạng Bạc');
INSERT INTO [dbo].[THAMSO] ([MaTS], [GhiChu], [GiaTri], [TenTS]) VALUES (N'TS09', N'Từ 150 điểm nâng lên hạng Vàng', 150.00, N'Ngưỡng điểm nâng hạng Vàng');
INSERT INTO [dbo].[THAMSO] ([MaTS], [GhiChu], [GiaTri], [TenTS]) VALUES (N'TS10', N'Cảnh báo khi SoLuongTon <= 5', 5.00, N'Ngưỡng cảnh báo tồn kho thấp');
GO

SET IDENTITY_INSERT [dbo].[THANHTOAN] ON;
INSERT INTO [dbo].[THANHTOAN] ([MaThanhToan], [MaGiaoDich], [PhuongThuc], [SoTien], [ThoiGianTT], [TrangThai], [MaHoaDon]) VALUES (1, N'FT2612158821', N'Chuyển khoản/QR', 605500.00, N'2026-12-22 21:30:00.000000', N'Thành công', N'HD-0018');
INSERT INTO [dbo].[THANHTOAN] ([MaThanhToan], [MaGiaoDich], [PhuongThuc], [SoTien], [ThoiGianTT], [TrangThai], [MaHoaDon]) VALUES (2, NULL, N'Tiền mặt', 341750.00, N'2026-12-22 20:00:00.000000', N'Thành công', N'HD-0017');
INSERT INTO [dbo].[THANHTOAN] ([MaThanhToan], [MaGiaoDich], [PhuongThuc], [SoTien], [ThoiGianTT], [TrangThai], [MaHoaDon]) VALUES (3, N'FT2612147102', N'Chuyển khoản/QR', 830000.00, N'2026-12-21 22:30:00.000000', N'Thành công', N'HD-0016');
INSERT INTO [dbo].[THANHTOAN] ([MaThanhToan], [MaGiaoDich], [PhuongThuc], [SoTien], [ThoiGianTT], [TrangThai], [MaHoaDon]) VALUES (4, NULL, N'Tiền mặt', 377500.00, N'2026-12-21 16:40:00.000000', N'Thành công', N'HD-0015');
INSERT INTO [dbo].[THANHTOAN] ([MaThanhToan], [MaGiaoDich], [PhuongThuc], [SoTien], [ThoiGianTT], [TrangThai], [MaHoaDon]) VALUES (5, N'FT2612138812', N'Chuyển khoản/QR', 261250.00, N'2026-12-20 19:25:00.000000', N'Thành công', N'HD-0014');
INSERT INTO [dbo].[THANHTOAN] ([MaThanhToan], [MaGiaoDich], [PhuongThuc], [SoTien], [ThoiGianTT], [TrangThai], [MaHoaDon]) VALUES (6, N'FT2612124409', N'Chuyển khoản/QR', 637000.00, N'2026-12-20 22:00:00.000000', N'Thành công', N'HD-0013');
INSERT INTO [dbo].[THANHTOAN] ([MaThanhToan], [MaGiaoDich], [PhuongThuc], [SoTien], [ThoiGianTT], [TrangThai], [MaHoaDon]) VALUES (7, NULL, N'Tiền mặt', 327750.00, N'2026-12-19 16:00:00.000000', N'Thành công', N'HD-0012');
INSERT INTO [dbo].[THANHTOAN] ([MaThanhToan], [MaGiaoDich], [PhuongThuc], [SoTien], [ThoiGianTT], [TrangThai], [MaHoaDon]) VALUES (8, NULL, N'Tiền mặt', 600000.00, N'2026-12-19 21:00:00.000000', N'Thành công', N'HD-0011');
INSERT INTO [dbo].[THANHTOAN] ([MaThanhToan], [MaGiaoDich], [PhuongThuc], [SoTien], [ThoiGianTT], [TrangThai], [MaHoaDon]) VALUES (9, NULL, N'Tiền mặt', 4255500.00, N'2026-12-23 09:37:42.911349', N'Thành công', N'HD-0019');
INSERT INTO [dbo].[THANHTOAN] ([MaThanhToan], [MaGiaoDich], [PhuongThuc], [SoTien], [ThoiGianTT], [TrangThai], [MaHoaDon]) VALUES (10, NULL, N'Tiền mặt', 6394500.00, N'2026-12-23 09:40:59.497315', N'Thành công', N'HD-0020');
SET IDENTITY_INSERT [dbo].[THANHTOAN] OFF;
GO

SET IDENTITY_INSERT [dbo].[THONGBAO] ON;
INSERT INTO [dbo].[THONGBAO] ([MaTB], [DaDoc], [LoaiSuKien], [MaThamChieu], [NoiDung], [ThoiGian], [MaTaiKhoan]) VALUES (1, 1, N'DAT_PHONG_MOI', N'DP-0001', N'Khách hàng Mai Giang Đông Gun vừa gửi yêu cầu đặt phòng DP-0001 (VIP01, 2026-12-23 09:30 - 12:00).', N'2026-12-23 09:22:42.254553', N'TK02');
INSERT INTO [dbo].[THONGBAO] ([MaTB], [DaDoc], [LoaiSuKien], [MaThamChieu], [NoiDung], [ThoiGian], [MaTaiKhoan]) VALUES (2, 1, N'DAT_PHONG_MOI', N'DP-0001', N'Khách hàng Mai Giang Đông Gun vừa gửi yêu cầu đặt phòng DP-0001 (VIP01, 2026-12-23 09:30 - 12:00).', N'2026-12-23 09:22:42.257789', N'TK03');
INSERT INTO [dbo].[THONGBAO] ([MaTB], [DaDoc], [LoaiSuKien], [MaThamChieu], [NoiDung], [ThoiGian], [MaTaiKhoan]) VALUES (3, 0, N'KQ_DAT_PHONG', N'DP-0001', N'Phiếu đặt phòng DP-0001 (phòng VIP01, 2026-12-23 09:30 - 12:00) đã được Nhân viên xác nhận.', N'2026-12-23 09:23:13.635378', N'TK05');
INSERT INTO [dbo].[THONGBAO] ([MaTB], [DaDoc], [LoaiSuKien], [MaThamChieu], [NoiDung], [ThoiGian], [MaTaiKhoan]) VALUES (4, 0, N'KQ_DAT_PHONG', N'DP-0001', N'Đã xác nhận phiếu DP-0001 của khách Mai Giang Đông Gun.', N'2026-12-23 09:23:13.639125', N'TK02');
INSERT INTO [dbo].[THONGBAO] ([MaTB], [DaDoc], [LoaiSuKien], [MaThamChieu], [NoiDung], [ThoiGian], [MaTaiKhoan]) VALUES (5, 0, N'KQ_DAT_PHONG', N'DP-0001', N'Đã xác nhận phiếu DP-0001 của khách Mai Giang Đông Gun.', N'2026-12-23 09:23:13.640223', N'TK03');
INSERT INTO [dbo].[THONGBAO] ([MaTB], [DaDoc], [LoaiSuKien], [MaThamChieu], [NoiDung], [ThoiGian], [MaTaiKhoan]) VALUES (6, 1, N'PHONG_DANG_HAT', N'VIP01-8840', N'Phòng VIP01 (Phòng VIP 01) đã bắt đầu hát. Mã phiên phòng của bạn: VIP01-8840 • Giờ vào: 09:30.', N'2026-12-23 09:23:39.913311', N'TK05');
INSERT INTO [dbo].[THONGBAO] ([MaTB], [DaDoc], [LoaiSuKien], [MaThamChieu], [NoiDung], [ThoiGian], [MaTaiKhoan]) VALUES (7, 0, N'KQ_NHAP_KHO', N'NH-0015', N'Quản lý Nguyễn Xuân Huy đã PHÊ DUYỆT phiếu nhập NH-0015 (đã cộng tồn kho).', N'2026-12-23 09:26:41.309291', N'TK02');
INSERT INTO [dbo].[THONGBAO] ([MaTB], [DaDoc], [LoaiSuKien], [MaThamChieu], [NoiDung], [ThoiGian], [MaTaiKhoan]) VALUES (8, 0, N'KQ_NHAP_KHO', N'NH-0015', N'Quản lý Nguyễn Xuân Huy đã PHÊ DUYỆT phiếu nhập NH-0015 (đã cộng tồn kho).', N'2026-12-23 09:26:41.310913', N'TK03');
INSERT INTO [dbo].[THONGBAO] ([MaTB], [DaDoc], [LoaiSuKien], [MaThamChieu], [NoiDung], [ThoiGian], [MaTaiKhoan]) VALUES (9, 1, N'GOI_MON_MOI', N'DV-0009', N'Khách hàng Mai Giang Đông Gun vừa gọi 2 món cho phòng P05 (mã phiên P05-8421) — phiếu DV-0009.', N'2026-12-23 09:28:02.501674', N'TK02');
INSERT INTO [dbo].[THONGBAO] ([MaTB], [DaDoc], [LoaiSuKien], [MaThamChieu], [NoiDung], [ThoiGian], [MaTaiKhoan]) VALUES (10, 1, N'GOI_MON_MOI', N'DV-0009', N'Khách hàng Mai Giang Đông Gun vừa gọi 2 món cho phòng P05 (mã phiên P05-8421) — phiếu DV-0009.', N'2026-12-23 09:28:02.502799', N'TK03');
INSERT INTO [dbo].[THONGBAO] ([MaTB], [DaDoc], [LoaiSuKien], [MaThamChieu], [NoiDung], [ThoiGian], [MaTaiKhoan]) VALUES (11, 0, N'KQ_GOI_DICH_VU', N'DV-0009', N'Đơn dịch vụ DV-0009 (phòng P05) đã được xác nhận và giao lên phòng.', N'2026-12-23 09:28:52.449720', N'TK05');
INSERT INTO [dbo].[THONGBAO] ([MaTB], [DaDoc], [LoaiSuKien], [MaThamChieu], [NoiDung], [ThoiGian], [MaTaiKhoan]) VALUES (12, 1, N'GOI_MON_MOI', N'DV-0010', N'Khách hàng Mai Giang Đông Gun vừa gọi 14 món cho phòng P05 (mã phiên P05-8421) — phiếu DV-0010.', N'2026-12-23 09:29:21.350271', N'TK02');
INSERT INTO [dbo].[THONGBAO] ([MaTB], [DaDoc], [LoaiSuKien], [MaThamChieu], [NoiDung], [ThoiGian], [MaTaiKhoan]) VALUES (13, 1, N'GOI_MON_MOI', N'DV-0010', N'Khách hàng Mai Giang Đông Gun vừa gọi 14 món cho phòng P05 (mã phiên P05-8421) — phiếu DV-0010.', N'2026-12-23 09:29:21.351779', N'TK03');
INSERT INTO [dbo].[THONGBAO] ([MaTB], [DaDoc], [LoaiSuKien], [MaThamChieu], [NoiDung], [ThoiGian], [MaTaiKhoan]) VALUES (14, 0, N'KQ_GOI_DICH_VU', N'DV-0010', N'Đơn dịch vụ DV-0010 (phòng P05) đã được xác nhận và giao lên phòng.', N'2026-12-23 09:29:25.940823', N'TK05');
INSERT INTO [dbo].[THONGBAO] ([MaTB], [DaDoc], [LoaiSuKien], [MaThamChieu], [NoiDung], [ThoiGian], [MaTaiKhoan]) VALUES (21, 0, N'KET_THUC_PHONG', N'HD-0019', N'Phiên phòng P05-8421 (phòng P05) đã kết thúc. Hóa đơn HD-0019 đã thanh toán, tổng 4.255.500 đ. Cảm ơn quý khách!', N'2026-12-23 09:37:42.924010', N'TK05');
INSERT INTO [dbo].[THONGBAO] ([MaTB], [DaDoc], [LoaiSuKien], [MaThamChieu], [NoiDung], [ThoiGian], [MaTaiKhoan]) VALUES (22, 0, N'KET_THUC_PHONG', N'HD-0020', N'Phiên phòng VIP01-8840 (phòng VIP01) đã kết thúc. Hóa đơn HD-0020 đã thanh toán, tổng 6.394.500 đ. Cảm ơn quý khách!', N'2026-12-23 09:40:59.502320', N'TK05');
INSERT INTO [dbo].[THONGBAO] ([MaTB], [DaDoc], [LoaiSuKien], [MaThamChieu], [NoiDung], [ThoiGian], [MaTaiKhoan]) VALUES (23, 1, N'DAT_PHONG_MOI', N'DP-0002', N'Khách hàng Mai Giang Đông Gun vừa gửi yêu cầu đặt phòng DP-0002 (P01, 2026-12-24 22:00 - 23:00).', N'2026-12-24 21:59:16.069835', N'TK02');
INSERT INTO [dbo].[THONGBAO] ([MaTB], [DaDoc], [LoaiSuKien], [MaThamChieu], [NoiDung], [ThoiGian], [MaTaiKhoan]) VALUES (24, 1, N'DAT_PHONG_MOI', N'DP-0002', N'Khách hàng Mai Giang Đông Gun vừa gửi yêu cầu đặt phòng DP-0002 (P01, 2026-12-24 22:00 - 23:00).', N'2026-12-24 21:59:16.227566', N'TK03');
INSERT INTO [dbo].[THONGBAO] ([MaTB], [DaDoc], [LoaiSuKien], [MaThamChieu], [NoiDung], [ThoiGian], [MaTaiKhoan]) VALUES (25, 0, N'KQ_DAT_PHONG', N'DP-0002', N'Phiếu đặt phòng DP-0002 (phòng P01, 2026-12-24 22:00 - 23:00) đã được Nhân viên xác nhận.', N'2026-12-24 21:59:41.078217', N'TK05');
INSERT INTO [dbo].[THONGBAO] ([MaTB], [DaDoc], [LoaiSuKien], [MaThamChieu], [NoiDung], [ThoiGian], [MaTaiKhoan]) VALUES (26, 0, N'KQ_DAT_PHONG', N'DP-0002', N'Đã xác nhận phiếu DP-0002 của khách Mai Giang Đông Gun.', N'2026-12-24 21:59:41.104026', N'TK02');
INSERT INTO [dbo].[THONGBAO] ([MaTB], [DaDoc], [LoaiSuKien], [MaThamChieu], [NoiDung], [ThoiGian], [MaTaiKhoan]) VALUES (27, 0, N'KQ_DAT_PHONG', N'DP-0002', N'Đã xác nhận phiếu DP-0002 của khách Mai Giang Đông Gun.', N'2026-12-24 21:59:41.111952', N'TK03');
INSERT INTO [dbo].[THONGBAO] ([MaTB], [DaDoc], [LoaiSuKien], [MaThamChieu], [NoiDung], [ThoiGian], [MaTaiKhoan]) VALUES (28, 0, N'PHONG_DANG_HAT', N'P01-1598', N'Phòng P01 (Phòng 01) đã bắt đầu hát. Mã phiên phòng của bạn: P01-1598 • Giờ vào: 22:00.', N'2026-12-24 22:00:07.513372', N'TK05');
SET IDENTITY_INSERT [dbo].[THONGBAO] OFF;
GO

INSERT INTO [dbo].[UUDAI] ([MaUuDai], [GiaTri], [LoaiUuDai], [NgayBatDau], [NgayKetThuc], [TenUuDai], [TrangThai]) VALUES (N'KM-GV', 10.00, N'PERCENT', N'2026-01-01', N'2027-12-31', N'Giờ vàng buổi trưa (-10%)', N'Hoạt động');
INSERT INTO [dbo].[UUDAI] ([MaUuDai], [GiaTri], [LoaiUuDai], [NgayBatDau], [NgayKetThuc], [TenUuDai], [TrangThai]) VALUES (N'KM-NHOM', 80000.00, N'AMOUNT', N'2026-01-01', N'2027-12-31', N'Nhóm đông trên 10 khách (-80.000đ)', N'Hoạt động');
INSERT INTO [dbo].[UUDAI] ([MaUuDai], [GiaTri], [LoaiUuDai], [NgayBatDau], [NgayKetThuc], [TenUuDai], [TrangThai]) VALUES (N'KM-SN', 50000.00, N'AMOUNT', N'2026-01-01', N'2027-12-31', N'Ưu đãi sinh nhật (-50.000đ)', N'Hoạt động');
INSERT INTO [dbo].[UUDAI] ([MaUuDai], [GiaTri], [LoaiUuDai], [NgayBatDau], [NgayKetThuc], [TenUuDai], [TrangThai]) VALUES (N'KM00', 0.00, N'NONE', N'2026-01-01', N'2027-12-31', N'Không áp dụng khuyến mãi', N'Hoạt động');
GO

-- =========================================================================
-- FOREIGN KEYS (for SSMS Database Diagrams & Referential Integrity)
-- =========================================================================
ALTER TABLE [dbo].[CHITIETGOIDICHVU] ADD CONSTRAINT [FKbrnrfapvrvxubkj4vj3myk24o] FOREIGN KEY ([MaDichVu]) REFERENCES [dbo].[DICHVU] ([MaDichVu]);
ALTER TABLE [dbo].[CHITIETGOIDICHVU] ADD CONSTRAINT [FKjqfl5552beg966r19us2exv2m] FOREIGN KEY ([MaPhieuGoi]) REFERENCES [dbo].[PHIEUGOIDICHVU] ([MaPhieuGoi]);
ALTER TABLE [dbo].[CHITIETHOADON] ADD CONSTRAINT [FKq4uu5pe53jltg62xmnxoae4iy] FOREIGN KEY ([MaHoaDon]) REFERENCES [dbo].[HOADON] ([MaHoaDon]);
ALTER TABLE [dbo].[CHITIETKHIEUNAI] ADD CONSTRAINT [FKexv98297kok7mhluclb6iu3vg] FOREIGN KEY ([MaDichVu]) REFERENCES [dbo].[DICHVU] ([MaDichVu]);
ALTER TABLE [dbo].[CHITIETKHIEUNAI] ADD CONSTRAINT [FKlafwugwhy8cnodn1i3pyr9jm3] FOREIGN KEY ([MaChiTietGoi]) REFERENCES [dbo].[CHITIETGOIDICHVU] ([MaChiTietGoi]);
ALTER TABLE [dbo].[CHITIETKHIEUNAI] ADD CONSTRAINT [FKpcdfesod89fgjbght07q3icn2] FOREIGN KEY ([MaKN]) REFERENCES [dbo].[KHIEUNAI] ([MaKN]);
ALTER TABLE [dbo].[CHITIETPHIEUNHAP] ADD CONSTRAINT [FKho8crssewgvu9aof98ykr92dy] FOREIGN KEY ([MaPhieuNhap]) REFERENCES [dbo].[PHIEUNHAPHANG] ([MaPhieuNhap]);
ALTER TABLE [dbo].[CHITIETPHIEUNHAP] ADD CONSTRAINT [FKn0rtc41xb0jw2qtnua76nkpex] FOREIGN KEY ([MaDichVu]) REFERENCES [dbo].[DICHVU] ([MaDichVu]);
ALTER TABLE [dbo].[CHUCNANG] ADD CONSTRAINT [FK80lup4sd8pnnb5qhcet5153bb] FOREIGN KEY ([MaNhomCN]) REFERENCES [dbo].[NHOMCHUCNANG] ([MaNhomCN]);
ALTER TABLE [dbo].[DICHVU] ADD CONSTRAINT [FK6ajkb34ct68xrgktm47634657] FOREIGN KEY ([MaNhomDV]) REFERENCES [dbo].[NHOMDICHVU] ([MaNhomDV]);
ALTER TABLE [dbo].[HOADON] ADD CONSTRAINT [FK1ymvkqdx0es213wqwhfry2jop] FOREIGN KEY ([MaKH]) REFERENCES [dbo].[KHACHHANG] ([MaKH]);
ALTER TABLE [dbo].[HOADON] ADD CONSTRAINT [FKbtd7rc5m4jqw2q6twmiaopx0l] FOREIGN KEY ([MaUuDai]) REFERENCES [dbo].[UUDAI] ([MaUuDai]);
ALTER TABLE [dbo].[HOADON] ADD CONSTRAINT [FKj4dx1rye670724825cxir7ouk] FOREIGN KEY ([MaPhienPhong]) REFERENCES [dbo].[PHIENPHONG] ([MaPhienPhong]);
ALTER TABLE [dbo].[HOADON] ADD CONSTRAINT [FKosm0e9vu2ree7wntas6o4ai9g] FOREIGN KEY ([MaPhieuDat]) REFERENCES [dbo].[PHIEUDATPHONG] ([MaPhieuDat]);
ALTER TABLE [dbo].[HOADON] ADD CONSTRAINT [FKqhyfkqp396i0yg8v350gibv7h] FOREIGN KEY ([MaNV]) REFERENCES [dbo].[NHANVIEN] ([MaNV]);
ALTER TABLE [dbo].[HOADON] ADD CONSTRAINT [FKscx5y8uda1ywaa1gjl25gdl6f] FOREIGN KEY ([MaPhong]) REFERENCES [dbo].[PHONGHAT] ([MaPhong]);
ALTER TABLE [dbo].[KHACHHANG] ADD CONSTRAINT [FK9um418k4vqjxfmp0cshncwohq] FOREIGN KEY ([MaHang]) REFERENCES [dbo].[HANGTHANHVIEN] ([MaHang]);
ALTER TABLE [dbo].[KHIEUNAI] ADD CONSTRAINT [FK3hr8ver0k998820mu2s3r7as1] FOREIGN KEY ([MaPhong]) REFERENCES [dbo].[PHONGHAT] ([MaPhong]);
ALTER TABLE [dbo].[KHIEUNAI] ADD CONSTRAINT [FKddrxvioakjldcxhawq7fpp4pi] FOREIGN KEY ([MaNVGui]) REFERENCES [dbo].[NHANVIEN] ([MaNV]);
ALTER TABLE [dbo].[KHIEUNAI] ADD CONSTRAINT [FKhn0aclk217bbk8d3i67ypmhlp] FOREIGN KEY ([MaNVXuLy]) REFERENCES [dbo].[NHANVIEN] ([MaNV]);
ALTER TABLE [dbo].[KHIEUNAI] ADD CONSTRAINT [FKmwf5d3uhjf203smjyo4nwcpqi] FOREIGN KEY ([MaPhienPhong]) REFERENCES [dbo].[PHIENPHONG] ([MaPhienPhong]);
ALTER TABLE [dbo].[NHATKY] ADD CONSTRAINT [FKos5j5222uxx4fkkx1ohat3f11] FOREIGN KEY ([MaTaiKhoan]) REFERENCES [dbo].[TAIKHOAN] ([MaTaiKhoan]);
ALTER TABLE [dbo].[PHANQUYEN] ADD CONSTRAINT [FKixbd8njvkrcujcxaw44747ohp] FOREIGN KEY ([MaCN]) REFERENCES [dbo].[CHUCNANG] ([MaCN]);
ALTER TABLE [dbo].[PHANQUYEN] ADD CONSTRAINT [FKtnj09qojd1x1dw3a8wa28u8p8] FOREIGN KEY ([MaNhom]) REFERENCES [dbo].[NHOMNGUOIDUNG] ([MaNhom]);
ALTER TABLE [dbo].[PHIENDANGNHAP] ADD CONSTRAINT [FK9v1luc6oicc9gljwcbbhfe8ql] FOREIGN KEY ([MaTaiKhoan]) REFERENCES [dbo].[TAIKHOAN] ([MaTaiKhoan]);
ALTER TABLE [dbo].[PHIENPHONG] ADD CONSTRAINT [FK99eplmxh3r2k7lpwwehdoeet2] FOREIGN KEY ([MaPhong]) REFERENCES [dbo].[PHONGHAT] ([MaPhong]);
ALTER TABLE [dbo].[PHIENPHONG] ADD CONSTRAINT [FKhggeje71cekan71vyl9w0lepd] FOREIGN KEY ([MaKH]) REFERENCES [dbo].[KHACHHANG] ([MaKH]);
ALTER TABLE [dbo].[PHIENPHONG] ADD CONSTRAINT [FKk5932of09c53ofdk5xj4ms543] FOREIGN KEY ([MaNV]) REFERENCES [dbo].[NHANVIEN] ([MaNV]);
ALTER TABLE [dbo].[PHIENPHONG] ADD CONSTRAINT [FKmd0ri1824w9ecibqblkgy5vfr] FOREIGN KEY ([MaPhieuDat]) REFERENCES [dbo].[PHIEUDATPHONG] ([MaPhieuDat]);
ALTER TABLE [dbo].[PHIEUDATPHONG] ADD CONSTRAINT [FKb6oh2ppq0k3hojddllqr29a96] FOREIGN KEY ([MaPhong]) REFERENCES [dbo].[PHONGHAT] ([MaPhong]);
ALTER TABLE [dbo].[PHIEUDATPHONG] ADD CONSTRAINT [FKddvrewgbbmsghl12f2kn73s03] FOREIGN KEY ([MaKH]) REFERENCES [dbo].[KHACHHANG] ([MaKH]);
ALTER TABLE [dbo].[PHIEUDATPHONG] ADD CONSTRAINT [FKgftego21op0o85scrv0704htq] FOREIGN KEY ([MaNV]) REFERENCES [dbo].[NHANVIEN] ([MaNV]);
ALTER TABLE [dbo].[PHIEUGOIDICHVU] ADD CONSTRAINT [FK3jygfflgh2ec1rhufgplvf8ys] FOREIGN KEY ([MaNV]) REFERENCES [dbo].[NHANVIEN] ([MaNV]);
ALTER TABLE [dbo].[PHIEUGOIDICHVU] ADD CONSTRAINT [FKgjc222bc84oroj411nwg295k5] FOREIGN KEY ([MaPhienPhong]) REFERENCES [dbo].[PHIENPHONG] ([MaPhienPhong]);
ALTER TABLE [dbo].[PHIEUGOIDICHVU] ADD CONSTRAINT [FKlo2m0djrndumknl538geurvk0] FOREIGN KEY ([MaKH]) REFERENCES [dbo].[KHACHHANG] ([MaKH]);
ALTER TABLE [dbo].[PHIEUGOIDICHVU] ADD CONSTRAINT [FKtqgitrwhptygsq0jhvj3um2nt] FOREIGN KEY ([MaPhong]) REFERENCES [dbo].[PHONGHAT] ([MaPhong]);
ALTER TABLE [dbo].[PHIEUNHAPHANG] ADD CONSTRAINT [FKakdupcmcburm63ps9q9wjtm6c] FOREIGN KEY ([MaQLDuyet]) REFERENCES [dbo].[NHANVIEN] ([MaNV]);
ALTER TABLE [dbo].[PHIEUNHAPHANG] ADD CONSTRAINT [FKmvwdrtpt35kepog4n3u9yu2ny] FOREIGN KEY ([MaNVLap]) REFERENCES [dbo].[NHANVIEN] ([MaNV]);
ALTER TABLE [dbo].[PHONGHAT] ADD CONSTRAINT [FKgbbbwdyouuwgl3kf6hya5oeo8] FOREIGN KEY ([MaLoaiPhong]) REFERENCES [dbo].[LOAIPHONG] ([MaLoaiPhong]);
ALTER TABLE [dbo].[TAIKHOAN] ADD CONSTRAINT [FKd5b8aq49aaba7yktr3k5ls9fx] FOREIGN KEY ([MaNhom]) REFERENCES [dbo].[NHOMNGUOIDUNG] ([MaNhom]);
ALTER TABLE [dbo].[TAIKHOAN] ADD CONSTRAINT [FKicmy6dg5b1pygnbn4jncm396l] FOREIGN KEY ([MaNV]) REFERENCES [dbo].[NHANVIEN] ([MaNV]);
ALTER TABLE [dbo].[TAIKHOAN] ADD CONSTRAINT [FKp1m9rbqrqohtnm6lb35t9tj5f] FOREIGN KEY ([MaKH]) REFERENCES [dbo].[KHACHHANG] ([MaKH]);
ALTER TABLE [dbo].[THANHTOAN] ADD CONSTRAINT [FK5r6fopdnqemfggcxsjaagec4o] FOREIGN KEY ([MaHoaDon]) REFERENCES [dbo].[HOADON] ([MaHoaDon]);
ALTER TABLE [dbo].[THONGBAO] ADD CONSTRAINT [FKgppn7crr570qif6t04b7eceuk] FOREIGN KEY ([MaTaiKhoan]) REFERENCES [dbo].[TAIKHOAN] ([MaTaiKhoan]);
GO
