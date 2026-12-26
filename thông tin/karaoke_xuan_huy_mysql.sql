-- MySQL dump 10.13  Distrib 8.4.13, for Linux (x86_64)
--
-- Host: localhost    Database: karaoke_xuan_huy
-- ------------------------------------------------------
-- Server version	8.4.13

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Current Database: `karaoke_xuan_huy`
--

CREATE DATABASE /*!32312 IF NOT EXISTS*/ `karaoke_xuan_huy` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;

USE `karaoke_xuan_huy`;

--
-- Table structure for table `CHITIETGOIDICHVU`
--

DROP TABLE IF EXISTS `CHITIETGOIDICHVU`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `CHITIETGOIDICHVU` (
  `MaChiTietGoi` int NOT NULL AUTO_INCREMENT,
  `DonGia` decimal(12,2) NOT NULL,
  `SoLuong` int NOT NULL,
  `ThanhTien` decimal(12,2) NOT NULL,
  `MaDichVu` varchar(10) COLLATE utf8mb4_unicode_ci NOT NULL,
  `MaPhieuGoi` varchar(10) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`MaChiTietGoi`),
  KEY `FKbrnrfapvrvxubkj4vj3myk24o` (`MaDichVu`),
  KEY `FKjqfl5552beg966r19us2exv2m` (`MaPhieuGoi`),
  CONSTRAINT `FKbrnrfapvrvxubkj4vj3myk24o` FOREIGN KEY (`MaDichVu`) REFERENCES `DICHVU` (`MaDichVu`),
  CONSTRAINT `FKjqfl5552beg966r19us2exv2m` FOREIGN KEY (`MaPhieuGoi`) REFERENCES `PHIEUGOIDICHVU` (`MaPhieuGoi`)
) ENGINE=InnoDB AUTO_INCREMENT=24 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `CHITIETGOIDICHVU`
--

LOCK TABLES `CHITIETGOIDICHVU` WRITE;
/*!40000 ALTER TABLE `CHITIETGOIDICHVU` DISABLE KEYS */;
INSERT INTO `CHITIETGOIDICHVU` VALUES (1,25000.00,4,100000.00,'DV04','DV-0008'),(2,110000.00,1,110000.00,'DV08','DV-0008'),(3,35000.00,3,105000.00,'DV05','DV-0007'),(4,45000.00,2,90000.00,'DV02','DV-0007'),(5,20000.00,8,160000.00,'DV03','DV-0006'),(6,120000.00,1,120000.00,'DV06','DV-0006'),(7,20000.00,6,120000.00,'DV03','DV-0005'),(8,120000.00,1,120000.00,'DV06','DV-0005'),(9,10000.00,2,20000.00,'DV01','DV-0004'),(10,45000.00,1,45000.00,'DV02','DV-0004'),(11,20000.00,3,60000.00,'DV03','DV-0004'),(12,25000.00,6,150000.00,'DV04','DV-0003'),(13,120000.00,1,120000.00,'DV06','DV-0003'),(14,20000.00,10,200000.00,'DV03','DV-0002'),(15,110000.00,2,220000.00,'DV08','DV-0002'),(16,10000.00,5,50000.00,'DV01','DV-0001'),(17,45000.00,1,45000.00,'DV02','DV-0001'),(18,2000000.00,2,4000000.00,'DV11','DV-0009'),(19,45000.00,1,45000.00,'DV02','DV-0010'),(20,20000.00,12,240000.00,'DV03','DV-0010'),(21,110000.00,1,110000.00,'DV08','DV-0010'),(22,2000000.00,3,6000000.00,'DV11','DV-0011'),(23,20000.00,24,480000.00,'DV03','DV-0011');
/*!40000 ALTER TABLE `CHITIETGOIDICHVU` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `CHITIETHOADON`
--

DROP TABLE IF EXISTS `CHITIETHOADON`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `CHITIETHOADON` (
  `MaChiTietHD` int NOT NULL AUTO_INCREMENT,
  `DonGia` decimal(12,2) NOT NULL,
  `LoaiChiTiet` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `NoiDung` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `SoLuong` decimal(10,2) NOT NULL,
  `ThanhTien` decimal(12,2) NOT NULL,
  `MaHoaDon` varchar(10) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`MaChiTietHD`),
  KEY `FKq4uu5pe53jltg62xmnxoae4iy` (`MaHoaDon`),
  CONSTRAINT `FKq4uu5pe53jltg62xmnxoae4iy` FOREIGN KEY (`MaHoaDon`) REFERENCES `HOADON` (`MaHoaDon`)
) ENGINE=InnoDB AUTO_INCREMENT=36 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `CHITIETHOADON`
--

LOCK TABLES `CHITIETHOADON` WRITE;
/*!40000 ALTER TABLE `CHITIETHOADON` DISABLE KEYS */;
INSERT INTO `CHITIETHOADON` VALUES (1,250000.00,'GIO_HAT','Tiền giờ hát 19:00 - 21:30 (2.5 giờ)',2.50,625000.00,'HD-0018'),(2,25000.00,'DICH_VU','Bia Heineken (lon)',6.00,150000.00,'HD-0018'),(3,120000.00,'DICH_VU','Đĩa trái cây lớn',1.00,120000.00,'HD-0018'),(4,150000.00,'GIO_HAT','Tiền giờ hát 18:00 - 20:00 (2 giờ)',2.00,300000.00,'HD-0017'),(5,20000.00,'DICH_VU','Bia Tiger (lon)',6.00,120000.00,'HD-0017'),(6,45000.00,'DICH_VU','Khoai tây chiên',1.00,45000.00,'HD-0017'),(7,260000.00,'GIO_HAT','Tiền giờ hát 19:30 - 22:30 (3 giờ)',3.00,780000.00,'HD-0016'),(8,20000.00,'DICH_VU','Bia Tiger (lon)',10.00,200000.00,'HD-0016'),(9,110000.00,'DICH_VU','Khô mực nướng bơ',2.00,220000.00,'HD-0016'),(10,150000.00,'GIO_HAT','Tiền giờ hát 15:00 - 16:40 (1.75 giờ)',1.75,262500.00,'HD-0015'),(11,35000.00,'DICH_VU','Trà đào cam sả',2.00,70000.00,'HD-0015'),(12,45000.00,'DICH_VU','Khoai tây chiên',1.00,45000.00,'HD-0015'),(13,120000.00,'GIO_HAT','Tiền giờ hát 18:00 - 19:25 (1.5 giờ)',1.50,180000.00,'HD-0014'),(14,10000.00,'DICH_VU','Nước suối (chai)',5.00,50000.00,'HD-0014'),(15,45000.00,'DICH_VU','Khoai tây chiên',1.00,45000.00,'HD-0014'),(16,300000.00,'GIO_HAT','Tiền giờ hát 20:00 - 22:00 (2 giờ)',2.00,600000.00,'HD-0013'),(17,25000.00,'DICH_VU','Bia Heineken (lon)',8.00,200000.00,'HD-0013'),(18,85000.00,'DICH_VU','Khô bò vắt chanh',1.00,85000.00,'HD-0013'),(19,45000.00,'DICH_VU','Khoai tây chiên',1.00,45000.00,'HD-0013'),(20,120000.00,'GIO_HAT','Tiền giờ hát 14:00 - 16:00 (2 giờ)',2.00,240000.00,'HD-0012'),(21,35000.00,'DICH_VU','Trà đào cam sả',3.00,105000.00,'HD-0012'),(22,250000.00,'GIO_HAT','Tiền giờ hát 19:00 - 21:00 (2 giờ)',2.00,500000.00,'HD-0011'),(23,20000.00,'DICH_VU','Bia Tiger (lon)',4.00,80000.00,'HD-0011'),(24,120000.00,'DICH_VU','Đĩa trái cây lớn',1.00,120000.00,'HD-0011'),(25,150000.00,'GIO_HAT','Tiền giờ hát 18:30 - 21:00 (2.5 giờ)',2.50,375000.00,'HD-0019'),(26,10000.00,'DICH_VU','Nước suối (chai)',2.00,20000.00,'HD-0019'),(27,45000.00,'DICH_VU','Khoai tây chiên',1.00,45000.00,'HD-0019'),(28,20000.00,'DICH_VU','Bia Tiger (lon)',3.00,60000.00,'HD-0019'),(29,2000000.00,'DICH_VU','Đào tiên',2.00,4000000.00,'HD-0019'),(30,45000.00,'DICH_VU','Khoai tây chiên',1.00,45000.00,'HD-0019'),(31,20000.00,'DICH_VU','Bia Tiger (lon)',12.00,240000.00,'HD-0019'),(32,110000.00,'DICH_VU','Khô mực nướng bơ',1.00,110000.00,'HD-0019'),(33,250000.00,'GIO_HAT','Tiền giờ hát 09:30 - 12:00 (2.5 giờ)',2.50,625000.00,'HD-0020'),(34,2000000.00,'DICH_VU','Đào tiên',3.00,6000000.00,'HD-0020'),(35,20000.00,'DICH_VU','Bia Tiger (lon)',24.00,480000.00,'HD-0020');
/*!40000 ALTER TABLE `CHITIETHOADON` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `CHITIETKHIEUNAI`
--

DROP TABLE IF EXISTS `CHITIETKHIEUNAI`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `CHITIETKHIEUNAI` (
  `MaCTKN` int NOT NULL AUTO_INCREMENT,
  `SL_Cu` int NOT NULL,
  `SL_DeXuat` int NOT NULL,
  `SL_Duyet` int DEFAULT NULL,
  `MaChiTietGoi` int DEFAULT NULL,
  `MaDichVu` varchar(10) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `MaKN` varchar(10) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`MaCTKN`),
  KEY `FKlafwugwhy8cnodn1i3pyr9jm3` (`MaChiTietGoi`),
  KEY `FKexv98297kok7mhluclb6iu3vg` (`MaDichVu`),
  KEY `FKpcdfesod89fgjbght07q3icn2` (`MaKN`),
  CONSTRAINT `FKexv98297kok7mhluclb6iu3vg` FOREIGN KEY (`MaDichVu`) REFERENCES `DICHVU` (`MaDichVu`),
  CONSTRAINT `FKlafwugwhy8cnodn1i3pyr9jm3` FOREIGN KEY (`MaChiTietGoi`) REFERENCES `CHITIETGOIDICHVU` (`MaChiTietGoi`),
  CONSTRAINT `FKpcdfesod89fgjbght07q3icn2` FOREIGN KEY (`MaKN`) REFERENCES `KHIEUNAI` (`MaKN`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `CHITIETKHIEUNAI`
--

LOCK TABLES `CHITIETKHIEUNAI` WRITE;
/*!40000 ALTER TABLE `CHITIETKHIEUNAI` DISABLE KEYS */;
INSERT INTO `CHITIETKHIEUNAI` VALUES (1,6,4,NULL,7,'DV03','KN-0003'),(2,1,1,NULL,8,'DV06','KN-0003');
/*!40000 ALTER TABLE `CHITIETKHIEUNAI` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `CHITIETPHIEUNHAP`
--

DROP TABLE IF EXISTS `CHITIETPHIEUNHAP`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `CHITIETPHIEUNHAP` (
  `MaChiTietNhap` int NOT NULL AUTO_INCREMENT,
  `ChenhLech` varchar(150) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `DonGiaNhap` decimal(12,2) NOT NULL,
  `SoLuong` int NOT NULL,
  `ThanhTien` decimal(14,2) NOT NULL,
  `MaDichVu` varchar(10) COLLATE utf8mb4_unicode_ci NOT NULL,
  `MaPhieuNhap` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`MaChiTietNhap`),
  KEY `FKn0rtc41xb0jw2qtnua76nkpex` (`MaDichVu`),
  KEY `FKho8crssewgvu9aof98ykr92dy` (`MaPhieuNhap`),
  CONSTRAINT `FKho8crssewgvu9aof98ykr92dy` FOREIGN KEY (`MaPhieuNhap`) REFERENCES `PHIEUNHAPHANG` (`MaPhieuNhap`),
  CONSTRAINT `FKn0rtc41xb0jw2qtnua76nkpex` FOREIGN KEY (`MaDichVu`) REFERENCES `DICHVU` (`MaDichVu`)
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `CHITIETPHIEUNHAP`
--

LOCK TABLES `CHITIETPHIEUNHAP` WRITE;
/*!40000 ALTER TABLE `CHITIETPHIEUNHAP` DISABLE KEYS */;
INSERT INTO `CHITIETPHIEUNHAP` VALUES (1,NULL,11000.00,48,528000.00,'DV09','NH-0016'),(2,NULL,18000.00,48,864000.00,'DV03','NH-0015'),(3,NULL,40000.00,20,800000.00,'DV07','NH-0015'),(4,NULL,21000.00,48,1008000.00,'DV04','NH-0014'),(5,NULL,6000.00,60,360000.00,'DV01','NH-0014'),(6,NULL,65000.00,15,975000.00,'DV06','NH-0013'),(7,NULL,12000.00,36,432000.00,'DV05','NH-0013'),(8,'Chênh giá +4.000đ',32000.00,30,960000.00,'DV02','NH-0012'),(9,NULL,22000.00,25,550000.00,'DV08','NH-0011'),(10,NULL,10000.00,40,400000.00,'DV10','NH-0011');
/*!40000 ALTER TABLE `CHITIETPHIEUNHAP` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `CHUCNANG`
--

DROP TABLE IF EXISTS `CHUCNANG`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `CHUCNANG` (
  `MaCN` varchar(10) COLLATE utf8mb4_unicode_ci NOT NULL,
  `BadgeKey` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `DuongDanURL` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `Icon` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `TenMenu` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `ThuTu` int NOT NULL,
  `MaNhomCN` int NOT NULL,
  PRIMARY KEY (`MaCN`),
  KEY `FK80lup4sd8pnnb5qhcet5153bb` (`MaNhomCN`),
  CONSTRAINT `FK80lup4sd8pnnb5qhcet5153bb` FOREIGN KEY (`MaNhomCN`) REFERENCES `NHOMCHUCNANG` (`MaNhomCN`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `CHUCNANG`
--

LOCK TABLES `CHUCNANG` WRITE;
/*!40000 ALTER TABLE `CHUCNANG` DISABLE KEYS */;
INSERT INTO `CHUCNANG` VALUES ('MH06',NULL,'/so-do-phong','🎤','Sơ đồ phòng',1,1),('MH07','pendingBookings','/dat-phong','📅','Đặt phòng',2,1),('MH08','pendingOrders','/goi-dich-vu','🍹','Gọi dịch vụ',3,1),('MH09',NULL,'/thanh-toan','💳','Thanh toán & Hóa đơn',4,1),('MH10','pendingComplaints','/quan-ly-khieu-nai','⚖️','Xử lý khiếu nại',1,2),('MH11',NULL,'/nhap-hang','📦','Yêu cầu nhập hàng',5,1),('MH12','pendingImports','/quan-ly-duyet-kho','📋','Duyệt phiếu nhập hàng',2,2),('MH13',NULL,'/quan-ly-phong','🚪','Quản lý phòng',1,3),('MH14',NULL,'/quan-ly-dich-vu','🍽️','Quản lý dịch vụ',2,3),('MH15',NULL,'/quan-ly-tai-khoan','👥','Quản lý tài khoản',3,3),('MH16',NULL,'/bao-cao','📊','Báo cáo thống kê',4,3);
/*!40000 ALTER TABLE `CHUCNANG` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `DICHVU`
--

DROP TABLE IF EXISTS `DICHVU`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `DICHVU` (
  `MaDichVu` varchar(10) COLLATE utf8mb4_unicode_ci NOT NULL,
  `DonGiaBan` decimal(12,2) NOT NULL,
  `SoLuongTon` int NOT NULL,
  `TenDichVu` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `TrangThai` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `MaNhomDV` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`MaDichVu`),
  UNIQUE KEY `UKnt0d4uaml1ekin4h4wb862dfu` (`TenDichVu`),
  KEY `FK6ajkb34ct68xrgktm47634657` (`MaNhomDV`),
  CONSTRAINT `FK6ajkb34ct68xrgktm47634657` FOREIGN KEY (`MaNhomDV`) REFERENCES `NHOMDICHVU` (`MaNhomDV`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `DICHVU`
--

LOCK TABLES `DICHVU` WRITE;
/*!40000 ALTER TABLE `DICHVU` DISABLE KEYS */;
INSERT INTO `DICHVU` VALUES ('DV01',10000.00,45,'Nước suối (chai)','Đang bán','THUC_UONG'),('DV02',45000.00,23,'Khoai tây chiên','Đang bán','DO_AN'),('DV03',20000.00,76,'Bia Tiger (lon)','Đang bán','THUC_UONG'),('DV04',25000.00,52,'Bia Heineken (lon)','Đang bán','THUC_UONG'),('DV05',35000.00,18,'Trà đào cam sả','Đang bán','THUC_UONG'),('DV06',120000.00,7,'Đĩa trái cây lớn','Đang bán','TRAI_CAY'),('DV07',85000.00,23,'Khô bò vắt chanh','Đang bán','DO_AN'),('DV08',110000.00,11,'Khô mực nướng bơ','Đang bán','DO_AN'),('DV09',18000.00,0,'Coca-Cola (lon)','Đang bán','THUC_UONG'),('DV10',25000.00,15,'Hạt hướng dương','Ngừng bán','DO_AN'),('DV11',2000000.00,5,'Đào tiên','Đang bán','DO_AN');
/*!40000 ALTER TABLE `DICHVU` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `HANGTHANHVIEN`
--

DROP TABLE IF EXISTS `HANGTHANHVIEN`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `HANGTHANHVIEN` (
  `MaHang` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `DiemToiThieu` int NOT NULL,
  `PhanTramGiam` int NOT NULL,
  `TenHang` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`MaHang`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `HANGTHANHVIEN`
--

LOCK TABLES `HANGTHANHVIEN` WRITE;
/*!40000 ALTER TABLE `HANGTHANHVIEN` DISABLE KEYS */;
INSERT INTO `HANGTHANHVIEN` VALUES ('BAC',50,5,'Bạc'),('THUONG',0,0,'Thường'),('VANG',150,10,'Vàng');
/*!40000 ALTER TABLE `HANGTHANHVIEN` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `HOADON`
--

DROP TABLE IF EXISTS `HOADON`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `HOADON` (
  `MaHoaDon` varchar(10) COLLATE utf8mb4_unicode_ci NOT NULL,
  `DiemCong` int NOT NULL,
  `GioRa` time NOT NULL,
  `GioVao` time NOT NULL,
  `NgayLap` date NOT NULL,
  `SoGioLamTron` decimal(6,2) NOT NULL,
  `TienCoc` decimal(12,2) NOT NULL,
  `TienDichVu` decimal(12,2) NOT NULL,
  `TienGioHat` decimal(12,2) NOT NULL,
  `TienUuDai` decimal(12,2) NOT NULL,
  `TongTien` decimal(12,2) NOT NULL,
  `TrangThai` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `MaKH` varchar(10) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `MaNV` varchar(10) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `MaPhienPhong` int DEFAULT NULL,
  `MaPhieuDat` varchar(10) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `MaPhong` varchar(10) COLLATE utf8mb4_unicode_ci NOT NULL,
  `MaUuDai` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`MaHoaDon`),
  KEY `FK1ymvkqdx0es213wqwhfry2jop` (`MaKH`),
  KEY `FKqhyfkqp396i0yg8v350gibv7h` (`MaNV`),
  KEY `FKj4dx1rye670724825cxir7ouk` (`MaPhienPhong`),
  KEY `FKosm0e9vu2ree7wntas6o4ai9g` (`MaPhieuDat`),
  KEY `FKscx5y8uda1ywaa1gjl25gdl6f` (`MaPhong`),
  KEY `FKbtd7rc5m4jqw2q6twmiaopx0l` (`MaUuDai`),
  CONSTRAINT `FK1ymvkqdx0es213wqwhfry2jop` FOREIGN KEY (`MaKH`) REFERENCES `KHACHHANG` (`MaKH`),
  CONSTRAINT `FKbtd7rc5m4jqw2q6twmiaopx0l` FOREIGN KEY (`MaUuDai`) REFERENCES `UUDAI` (`MaUuDai`),
  CONSTRAINT `FKj4dx1rye670724825cxir7ouk` FOREIGN KEY (`MaPhienPhong`) REFERENCES `PHIENPHONG` (`MaPhienPhong`),
  CONSTRAINT `FKosm0e9vu2ree7wntas6o4ai9g` FOREIGN KEY (`MaPhieuDat`) REFERENCES `PHIEUDATPHONG` (`MaPhieuDat`),
  CONSTRAINT `FKqhyfkqp396i0yg8v350gibv7h` FOREIGN KEY (`MaNV`) REFERENCES `NHANVIEN` (`MaNV`),
  CONSTRAINT `FKscx5y8uda1ywaa1gjl25gdl6f` FOREIGN KEY (`MaPhong`) REFERENCES `PHONGHAT` (`MaPhong`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `HOADON`
--

LOCK TABLES `HOADON` WRITE;
/*!40000 ALTER TABLE `HOADON` DISABLE KEYS */;
INSERT INTO `HOADON` VALUES ('HD-0011',60,'21:00:00','19:00:00','2026-12-19',2.00,100000.00,200000.00,500000.00,0.00,600000.00,'Đã thanh toán','TV-0088','NV02',NULL,NULL,'VIP01','KM00'),('HD-0012',32,'16:00:00','14:00:00','2026-12-19',2.00,0.00,105000.00,240000.00,17250.00,327750.00,'Đã thanh toán','TV-0312','NV02',NULL,NULL,'P02','KM00'),('HD-0013',63,'22:00:00','20:00:00','2026-12-20',2.00,200000.00,330000.00,600000.00,93000.00,637000.00,'Đã thanh toán','TV-0345','NV03',NULL,NULL,'VIP02','KM00'),('HD-0014',26,'19:25:00','18:00:00','2026-12-20',1.50,0.00,95000.00,180000.00,13750.00,261250.00,'Đã thanh toán','TV-0102','NV02',NULL,NULL,'P01','KM00'),('HD-0015',37,'16:40:00','15:00:00','2026-12-21',1.75,0.00,115000.00,262500.00,0.00,377500.00,'Đã thanh toán','TV-0290','NV02',NULL,NULL,'P04','KM00'),('HD-0016',83,'22:30:00','19:30:00','2026-12-21',3.00,250000.00,420000.00,780000.00,120000.00,830000.00,'Đã thanh toán','TV-0360','NV03',NULL,NULL,'L01','KM00'),('HD-0017',34,'20:00:00','18:00:00','2026-12-22',2.00,100000.00,165000.00,300000.00,23250.00,341750.00,'Đã thanh toán','TV-0254','NV03',NULL,NULL,'P03','KM00'),('HD-0018',60,'21:30:00','19:00:00','2026-12-22',2.50,200000.00,270000.00,625000.00,89500.00,605500.00,'Đã thanh toán','TV-0211','NV02',NULL,NULL,'VIP01','KM00'),('HD-0019',425,'21:00:00','18:30:00','2026-12-23',2.50,150000.00,4520000.00,375000.00,489500.00,4255500.00,'Đã thanh toán','TV-0345','NV02',1,NULL,'P05','KM00'),('HD-0020',639,'12:00:00','09:30:00','2026-12-23',2.50,0.00,6480000.00,625000.00,710500.00,6394500.00,'Đã thanh toán','TV-0345','NV02',4,'DP-0001','VIP01','KM00');
/*!40000 ALTER TABLE `HOADON` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `KHACHHANG`
--

DROP TABLE IF EXISTS `KHACHHANG`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `KHACHHANG` (
  `MaKH` varchar(10) COLLATE utf8mb4_unicode_ci NOT NULL,
  `DiemTichLuy` int NOT NULL,
  `Email` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `HoTen` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `SoDienThoai` varchar(15) COLLATE utf8mb4_unicode_ci NOT NULL,
  `MaHang` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`MaKH`),
  UNIQUE KEY `UKhcamc1m2mafkrl86g4prhr7rn` (`SoDienThoai`),
  KEY `FK9um418k4vqjxfmp0cshncwohq` (`MaHang`),
  CONSTRAINT `FK9um418k4vqjxfmp0cshncwohq` FOREIGN KEY (`MaHang`) REFERENCES `HANGTHANHVIEN` (`MaHang`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `KHACHHANG`
--

LOCK TABLES `KHACHHANG` WRITE;
/*!40000 ALTER TABLE `KHACHHANG` DISABLE KEYS */;
INSERT INTO `KHACHHANG` VALUES ('TV-0088',35,'hoangnam@gmail.com','Lê Hoàng Nam','0909888777','THUONG'),('TV-0102',92,'phuongbinh@gmail.com','Nguyễn Phương Bình','0912345678','BAC'),('TV-0211',210,'minhanh@gmail.com','Trần Thị Minh Anh','0934555666','VANG'),('TV-0254',74,'quocbao@gmail.com','Phạm Quốc Bảo','0977444333','BAC'),('TV-0290',28,'ngoctram@gmail.com','Võ Thị Ngọc Trâm','0966222111','THUONG'),('TV-0312',65,'huuphuoc@gmail.com','Đặng Hữu Phước','0945111222','BAC'),('TV-0345',1249,'donggun@gmail.com','Mai Giang Đông Gun','0988123456','VANG'),('TV-0360',150,'thanhthao@gmail.com','Huỳnh Thanh Thảo','0981999000','VANG');
/*!40000 ALTER TABLE `KHACHHANG` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `KHIEUNAI`
--

DROP TABLE IF EXISTS `KHIEUNAI`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `KHIEUNAI` (
  `MaKN` varchar(10) COLLATE utf8mb4_unicode_ci NOT NULL,
  `DeXuatGioRa` time DEFAULT NULL,
  `GioRaDuyet` time DEFAULT NULL,
  `NoiDung` varchar(500) COLLATE utf8mb4_unicode_ci NOT NULL,
  `PhanHoiQuanLy` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `ThoiGianGui` datetime(6) NOT NULL,
  `ThoiGianXuLy` datetime(6) DEFAULT NULL,
  `TrangThai` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `MaNVGui` varchar(10) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `MaPhienPhong` int DEFAULT NULL,
  `MaPhong` varchar(10) COLLATE utf8mb4_unicode_ci NOT NULL,
  `MaNVXuLy` varchar(10) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`MaKN`),
  KEY `FKddrxvioakjldcxhawq7fpp4pi` (`MaNVGui`),
  KEY `FKmwf5d3uhjf203smjyo4nwcpqi` (`MaPhienPhong`),
  KEY `FK3hr8ver0k998820mu2s3r7as1` (`MaPhong`),
  KEY `FKhn0aclk217bbk8d3i67ypmhlp` (`MaNVXuLy`),
  CONSTRAINT `FK3hr8ver0k998820mu2s3r7as1` FOREIGN KEY (`MaPhong`) REFERENCES `PHONGHAT` (`MaPhong`),
  CONSTRAINT `FKddrxvioakjldcxhawq7fpp4pi` FOREIGN KEY (`MaNVGui`) REFERENCES `NHANVIEN` (`MaNV`),
  CONSTRAINT `FKhn0aclk217bbk8d3i67ypmhlp` FOREIGN KEY (`MaNVXuLy`) REFERENCES `NHANVIEN` (`MaNV`),
  CONSTRAINT `FKmwf5d3uhjf203smjyo4nwcpqi` FOREIGN KEY (`MaPhienPhong`) REFERENCES `PHIENPHONG` (`MaPhienPhong`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `KHIEUNAI`
--

LOCK TABLES `KHIEUNAI` WRITE;
/*!40000 ALTER TABLE `KHIEUNAI` DISABLE KEYS */;
INSERT INTO `KHIEUNAI` VALUES ('KN-0001','22:30:00',NULL,'Khách thắc mắc số lượng 2 phần Khô mực nướng bơ trên phiếu DV-0002.','Phiếu gọi online từ tài khoản khách lúc 20:00 đã xác nhận giao đủ 2 đĩa tại bàn.','2026-12-21 22:25:00.000000','2026-12-21 22:28:00.000000','Đã từ chối','NV03',NULL,'L01','NV01'),('KN-0002','21:30:00','21:30:00','Khách báo kết thúc hát lúc 21:30 nhưng phiếu ghi nhầm 21:50.','Đã đối chiếu giờ đóng phiên phòng trên hệ thống, đồng ý chốt 21:30 (2.5 giờ).','2026-12-22 21:20:00.000000','2026-12-22 21:24:00.000000','Đã chấp nhận','NV02',NULL,'VIP01','NV01'),('KN-0003','21:30:00',NULL,'Khách phản ánh phiếu DV-0005 chỉ khui dùng 4 lon Bia Tiger (trả lại 2 lon nguyên chưa khui), đề nghị giảm từ 6 xuống 4 lon.',NULL,'2026-12-23 20:05:00.000000',NULL,'Chờ xử lý','NV02',2,'VIP02',NULL);
/*!40000 ALTER TABLE `KHIEUNAI` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `KHUNGGIO`
--

DROP TABLE IF EXISTS `KHUNGGIO`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `KHUNGGIO` (
  `MaKhungGio` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `GioBatDau` varchar(5) COLLATE utf8mb4_unicode_ci NOT NULL,
  `GioKetThuc` varchar(5) COLLATE utf8mb4_unicode_ci NOT NULL,
  `HeSoNhan` decimal(4,2) NOT NULL,
  `TenKhungGio` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`MaKhungGio`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `KHUNGGIO`
--

LOCK TABLES `KHUNGGIO` WRITE;
/*!40000 ALTER TABLE `KHUNGGIO` DISABLE KEYS */;
INSERT INTO `KHUNGGIO` VALUES ('CAO_DIEM','17:00','24:00',1.20,'Giờ cao điểm (17:00 - 24:00)'),('CUOI_TUAN','00:00','24:00',1.35,'Cuối tuần / Ngày lễ'),('GIO_THUONG','00:00','17:00',1.00,'Giờ thường (00:00 - 17:00)');
/*!40000 ALTER TABLE `KHUNGGIO` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `LOAIPHONG`
--

DROP TABLE IF EXISTS `LOAIPHONG`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `LOAIPHONG` (
  `MaLoaiPhong` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `GiaGioChuan` decimal(12,2) NOT NULL,
  `MoTaSucChua` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `TenLoaiPhong` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`MaLoaiPhong`),
  UNIQUE KEY `UKqkg3jxu0s73alvmfpcm6xl7of` (`TenLoaiPhong`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `LOAIPHONG`
--

LOCK TABLES `LOAIPHONG` WRITE;
/*!40000 ALTER TABLE `LOAIPHONG` DISABLE KEYS */;
INSERT INTO `LOAIPHONG` VALUES ('LP_LON',260000.00,'15 - 25 người','Lớn'),('LP_NHO',120000.00,'4 - 6 người','Nhỏ'),('LP_THUONG',150000.00,'8 - 10 người','Thường'),('LP_VIP',250000.00,'12 - 22 người','VIP');
/*!40000 ALTER TABLE `LOAIPHONG` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `NHACUNGCAP`
--

DROP TABLE IF EXISTS `NHACUNGCAP`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `NHACUNGCAP` (
  `MaNCC` varchar(10) COLLATE utf8mb4_unicode_ci NOT NULL,
  `DiaChi` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `SoDienThoai` varchar(15) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `TenNCC` varchar(150) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`MaNCC`),
  UNIQUE KEY `UK30yow10d3yd6dae4ctbhq5853` (`TenNCC`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `NHACUNGCAP`
--

LOCK TABLES `NHACUNGCAP` WRITE;
/*!40000 ALTER TABLE `NHACUNGCAP` DISABLE KEYS */;
INSERT INTO `NHACUNGCAP` VALUES ('NCC01','12 Nguyễn Văn Cừ, Quận 5, TP.HCM','02838221111','Công ty TNHH Đồ uống Phương Bình'),('NCC02','45 Trần Phú, Quận 5, TP.HCM','02839003322','Thực phẩm Khô Sài Gòn'),('NCC03','78 Đại lộ Hòa Bình, Cần Thơ','02923774455','Nông sản Trái cây Miền Tây'),('NCC04','201 Lý Thường Kiệt, Quận 10, TP.HCM','02838226677','Công ty CP Nước giải khát Sài Gòn');
/*!40000 ALTER TABLE `NHACUNGCAP` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `NHANVIEN`
--

DROP TABLE IF EXISTS `NHANVIEN`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `NHANVIEN` (
  `MaNV` varchar(10) COLLATE utf8mb4_unicode_ci NOT NULL,
  `ChucDanh` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `HoTen` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `NgayVaoLam` date DEFAULT NULL,
  `SoDienThoai` varchar(15) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`MaNV`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `NHANVIEN`
--

LOCK TABLES `NHANVIEN` WRITE;
/*!40000 ALTER TABLE `NHANVIEN` DISABLE KEYS */;
INSERT INTO `NHANVIEN` VALUES ('NV01','Quản lý','Nguyễn Xuân Huy','2023-01-10','0901111222'),('NV02','Nhân viên','Phạm Thái Tùng','2024-03-15','0902222333'),('NV03','Nhân viên','Vũ Đức Huy','2024-08-01','0903333444'),('NV04','Nhân viên','Trần Minh Khoa','2025-02-20','0904444555');
/*!40000 ALTER TABLE `NHANVIEN` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `NHATKY`
--

DROP TABLE IF EXISTS `NHATKY`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `NHATKY` (
  `MaNK` int NOT NULL AUTO_INCREMENT,
  `ChiTiet` text COLLATE utf8mb4_unicode_ci,
  `DoiTuong` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `HanhDong` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `MaDoiTuong` varchar(30) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `ThoiGian` datetime(6) NOT NULL,
  `MaTaiKhoan` varchar(10) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`MaNK`),
  KEY `FKos5j5222uxx4fkkx1ohat3f11` (`MaTaiKhoan`),
  CONSTRAINT `FKos5j5222uxx4fkkx1ohat3f11` FOREIGN KEY (`MaTaiKhoan`) REFERENCES `TAIKHOAN` (`MaTaiKhoan`)
) ENGINE=InnoDB AUTO_INCREMENT=26 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `NHATKY`
--

LOCK TABLES `NHATKY` WRITE;
/*!40000 ALTER TABLE `NHATKY` DISABLE KEYS */;
INSERT INTO `NHATKY` VALUES (1,'Nhân viên NV02 xác nhận phiếu đặt phòng DP-0001 của phòng VIP01 (2026-12-23 09:30 - 12:00).','PHIEUDATPHONG','XAC_NHAN_DAT_PHONG','DP-0001','2026-12-23 09:23:13.627182','TK02'),(2,'Chuyển trạng thái phòng VIP01: Trống -> Đang hát','PHONGHAT','CAP_NHAT_TRANG_THAI_PHONG','VIP01','2026-12-23 09:23:39.916781','TK02'),(3,'Đã kiểm tra chứng từ và phê duyệt nhập kho.','PHIEUNHAPHANG','PHE_DUYET_NHAP_KHO','NH-0015','2026-12-23 09:26:41.313065','TK01'),(4,'Tên: Đào tiên | Giá: 2000000 | Tồn: 10','DICHVU','THEM_DICH_VU','DV11','2026-12-23 09:27:36.911650','TK01'),(5,'Nhân viên NV02 xác nhận & giao đơn DV-0009 cho phòng P05 và trừ kho.','PHIEUGOIDICHVU','XAC_NHAN_GOI_DICH_VU','DV-0009','2026-12-23 09:28:52.439661','TK02'),(6,'Nhân viên NV02 xác nhận & giao đơn DV-0010 cho phòng P05 và trừ kho.','PHIEUGOIDICHVU','XAC_NHAN_GOI_DICH_VU','DV-0010','2026-12-23 09:29:25.934228','TK02'),(19,'Hệ thống tự động hủy phiếu gọi dịch vụ DV-0008 (trạng thái cũ: Chờ xác nhận) do phòng P05 đã thanh toán kết thúc phiên.','PHIEUGOIDICHVU','TU_DONG_HUY_GOI_DICH_VU','DV-0008','2026-12-23 09:37:42.917449','TK02'),(20,'Nhân viên NV02 chốt hóa đơn HD-0019 phòng P05 (Tiền mặt), tổng 4255500đ, cộng 425 điểm, chuyển phòng sang Đang dọn, tự động hủy 1 phiếu dịch vụ chưa giao.','HOADON','CHOT_THANH_TOAN','HD-0019','2026-12-23 09:37:42.925677','TK02'),(21,'Chuyển trạng thái phòng P05: Đang dọn -> Trống','PHONGHAT','CAP_NHAT_TRANG_THAI_PHONG','P05','2026-12-23 09:39:11.393539','TK02'),(22,'Nhân viên NV02 lập phiếu gọi dịch vụ trực tiếp DV-0011 cho phòng VIP01 (mã phiên VIP01-8840).','PHIEUGOIDICHVU','LAP_PHIEU_GOI_DICH_VU','DV-0011','2026-12-23 09:40:39.492123','TK02'),(23,'Nhân viên NV02 chốt hóa đơn HD-0020 phòng VIP01 (Tiền mặt), tổng 6394500đ, cộng 639 điểm, chuyển phòng sang Đang dọn.','HOADON','CHOT_THANH_TOAN','HD-0020','2026-12-23 09:40:59.504351','TK02'),(24,'Nhân viên NV02 xác nhận phiếu đặt phòng DP-0002 của phòng P01 (2026-12-24 22:00 - 23:00).','PHIEUDATPHONG','XAC_NHAN_DAT_PHONG','DP-0002','2026-12-24 21:59:41.049009','TK02'),(25,'Chuyển trạng thái phòng P01: Trống -> Đang hát','PHONGHAT','CAP_NHAT_TRANG_THAI_PHONG','P01','2026-12-24 22:00:07.523271','TK02');
/*!40000 ALTER TABLE `NHATKY` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `NHOMCHUCNANG`
--

DROP TABLE IF EXISTS `NHOMCHUCNANG`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `NHOMCHUCNANG` (
  `MaNhomCN` int NOT NULL,
  `NhanVaiTro` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `TenNhomCN` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `ThuTu` int NOT NULL,
  PRIMARY KEY (`MaNhomCN`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `NHOMCHUCNANG`
--

LOCK TABLES `NHOMCHUCNANG` WRITE;
/*!40000 ALTER TABLE `NHOMCHUCNANG` DISABLE KEYS */;
INSERT INTO `NHOMCHUCNANG` VALUES (1,'Nhân viên','Vận hành quán',1),(2,'Quản lý','Giám sát & Phê duyệt',2),(3,'Quản lý','Quản trị hệ thống',3);
/*!40000 ALTER TABLE `NHOMCHUCNANG` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `NHOMDICHVU`
--

DROP TABLE IF EXISTS `NHOMDICHVU`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `NHOMDICHVU` (
  `MaNhomDV` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `TenNhomDV` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `ThuTu` int NOT NULL,
  PRIMARY KEY (`MaNhomDV`),
  UNIQUE KEY `UKru70p2lbv49q5yo20bi6q46oh` (`TenNhomDV`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `NHOMDICHVU`
--

LOCK TABLES `NHOMDICHVU` WRITE;
/*!40000 ALTER TABLE `NHOMDICHVU` DISABLE KEYS */;
INSERT INTO `NHOMDICHVU` VALUES ('DO_AN','Đồ ăn',1),('THUC_UONG','Thức uống',2),('TRAI_CAY','Trái cây',3);
/*!40000 ALTER TABLE `NHOMDICHVU` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `NHOMNGUOIDUNG`
--

DROP TABLE IF EXISTS `NHOMNGUOIDUNG`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `NHOMNGUOIDUNG` (
  `MaNhom` int NOT NULL,
  `MaVaiTro` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `TenNhom` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`MaNhom`),
  UNIQUE KEY `UKn64bbyw40wstf3hmyk9aj90d3` (`MaVaiTro`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `NHOMNGUOIDUNG`
--

LOCK TABLES `NHOMNGUOIDUNG` WRITE;
/*!40000 ALTER TABLE `NHOMNGUOIDUNG` DISABLE KEYS */;
INSERT INTO `NHOMNGUOIDUNG` VALUES (1,'KHACH_HANG','Khách hàng'),(2,'NHAN_VIEN','Nhân viên'),(3,'QUAN_LY','Quản lý');
/*!40000 ALTER TABLE `NHOMNGUOIDUNG` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `PHANQUYEN`
--

DROP TABLE IF EXISTS `PHANQUYEN`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `PHANQUYEN` (
  `MaCN` varchar(10) COLLATE utf8mb4_unicode_ci NOT NULL,
  `MaNhom` int NOT NULL,
  `QuyenThaoTac` bit(1) NOT NULL,
  `QuyenXem` bit(1) NOT NULL,
  PRIMARY KEY (`MaCN`,`MaNhom`),
  KEY `FKtnj09qojd1x1dw3a8wa28u8p8` (`MaNhom`),
  CONSTRAINT `FKixbd8njvkrcujcxaw44747ohp` FOREIGN KEY (`MaCN`) REFERENCES `CHUCNANG` (`MaCN`),
  CONSTRAINT `FKtnj09qojd1x1dw3a8wa28u8p8` FOREIGN KEY (`MaNhom`) REFERENCES `NHOMNGUOIDUNG` (`MaNhom`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `PHANQUYEN`
--

LOCK TABLES `PHANQUYEN` WRITE;
/*!40000 ALTER TABLE `PHANQUYEN` DISABLE KEYS */;
INSERT INTO `PHANQUYEN` VALUES ('MH06',2,_binary '',_binary ''),('MH06',3,_binary '\0',_binary ''),('MH07',2,_binary '',_binary ''),('MH08',2,_binary '',_binary ''),('MH09',2,_binary '',_binary ''),('MH10',3,_binary '',_binary ''),('MH11',2,_binary '',_binary ''),('MH12',3,_binary '',_binary ''),('MH13',3,_binary '',_binary ''),('MH14',3,_binary '',_binary ''),('MH15',3,_binary '',_binary ''),('MH16',3,_binary '',_binary '');
/*!40000 ALTER TABLE `PHANQUYEN` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `PHIENDANGNHAP`
--

DROP TABLE IF EXISTS `PHIENDANGNHAP`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `PHIENDANGNHAP` (
  `MaPhien` bigint NOT NULL AUTO_INCREMENT,
  `HetHanLuc` datetime(6) NOT NULL,
  `TaoLuc` datetime(6) NOT NULL,
  `Token` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `MaTaiKhoan` varchar(10) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`MaPhien`),
  UNIQUE KEY `UKsno7udb07lhkqr45dr8v0frnx` (`Token`),
  KEY `FK9v1luc6oicc9gljwcbbhfe8ql` (`MaTaiKhoan`),
  CONSTRAINT `FK9v1luc6oicc9gljwcbbhfe8ql` FOREIGN KEY (`MaTaiKhoan`) REFERENCES `TAIKHOAN` (`MaTaiKhoan`)
) ENGINE=InnoDB AUTO_INCREMENT=29 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `PHIENDANGNHAP`
--

LOCK TABLES `PHIENDANGNHAP` WRITE;
/*!40000 ALTER TABLE `PHIENDANGNHAP` DISABLE KEYS */;
INSERT INTO `PHIENDANGNHAP` VALUES (1,'2026-12-30 08:56:04.993550','2026-12-23 08:56:04.993550','4a114a21-b61d-41f2-918e-2117861d6bac','TK02'),(2,'2026-12-30 08:56:05.360167','2026-12-23 08:56:05.360167','0751a7ae-9739-4bbb-9a27-48c49fcd65db','TK05'),(3,'2026-12-30 09:04:06.040836','2026-12-23 09:04:06.040836','4f05b3eb-aaf9-4f79-829b-9f7c832cb4be','TK05'),(4,'2026-12-30 09:04:12.467594','2026-12-23 09:04:12.467594','6f6bdf54-3202-415d-a5cb-8d925a3895aa','TK02'),(5,'2026-12-30 09:04:19.664998','2026-12-23 09:04:19.664998','2c40451e-5b49-46f7-93b0-9039f704d5f8','TK01'),(6,'2026-12-30 09:05:35.912106','2026-12-23 09:05:35.912106','9fb198f8-79d5-4c46-92bf-fb5d6424041b','TK05'),(7,'2026-12-30 09:05:42.323685','2026-12-23 09:05:42.323685','b001a7ed-257e-4da6-a875-20f4eeddd1d9','TK02'),(8,'2026-12-30 09:05:49.505032','2026-12-23 09:05:49.505032','2c587058-5d96-47d0-82ab-18bcc0b41fb2','TK01'),(9,'2026-12-30 09:06:17.378342','2026-12-23 09:06:17.378342','06f36483-73a2-401b-bf81-c5fc8c445d68','TK05'),(10,'2026-12-30 09:06:23.787229','2026-12-23 09:06:23.787229','c457773c-00c0-4ed4-97b8-c26f18481f4d','TK02'),(11,'2026-12-30 09:06:30.973783','2026-12-23 09:06:30.973783','ac62e43b-d2bc-4019-a10a-6a0fd7f53388','TK01'),(14,'2026-12-30 09:23:03.606284','2026-12-23 09:23:03.606284','483a96de-8320-483a-82be-029188e35428','TK02'),(15,'2026-12-30 09:26:08.994880','2026-12-23 09:26:08.994880','c4d15337-4776-47f0-9fb1-25d17e1ffe78','TK01'),(16,'2026-12-30 09:28:33.101205','2026-12-23 09:28:33.101205','0a6c0951-21f9-4aae-ae60-88fad7e17c0d','TK02'),(17,'2026-12-30 09:28:33.305326','2026-12-23 09:28:33.305326','432302a7-812c-4026-bf35-d538c6700a64','TK02'),(18,'2026-12-30 09:28:44.055803','2026-12-23 09:28:44.055803','e52045b5-f5d9-45d2-9465-75f539607092','TK02'),(19,'2026-12-30 09:28:45.107356','2026-12-23 09:28:45.107356','81851ce4-063b-42c9-9015-8ff34c127543','TK02'),(20,'2026-12-30 09:29:53.888356','2026-12-23 09:29:53.888356','8736bcbc-a82c-4b88-b41f-a9886ecb18a7','TK02'),(21,'2026-12-30 09:29:55.149341','2026-12-23 09:29:55.149341','ca06bc95-def3-4a7d-8b8f-6f383400010a','TK02'),(22,'2026-12-30 09:30:39.903566','2026-12-23 09:30:39.903566','eaf7cb9f-0a19-4a17-9ebf-ef35d70894d8','TK02'),(23,'2026-12-30 09:30:41.186560','2026-12-23 09:30:41.186560','111096bf-1f09-45f1-9410-686f6cb49675','TK02'),(24,'2026-12-30 09:31:22.559099','2026-12-23 09:31:22.559099','bb12ec70-50e3-404e-ba02-e2315b46c0db','TK02'),(25,'2026-12-30 09:31:23.804327','2026-12-23 09:31:23.804327','6c94279e-47ac-4870-b54d-09e3e374457d','TK02'),(28,'2026-12-31 22:00:45.940264','2026-12-24 22:00:45.940264','ff657a87-359b-48c8-bbdd-fcfaca23bc28','TK05');
/*!40000 ALTER TABLE `PHIENDANGNHAP` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `PHIENPHONG`
--

DROP TABLE IF EXISTS `PHIENPHONG`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `PHIENPHONG` (
  `MaPhienPhong` int NOT NULL AUTO_INCREMENT,
  `DangMo` bit(1) NOT NULL,
  `GioRaDuKien` time DEFAULT NULL,
  `GioVao` time NOT NULL,
  `HangThanhVienSnapshot` varchar(30) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `MaPhienCode` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `TenKhach` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `TienCoc` decimal(12,2) NOT NULL,
  `MaKH` varchar(10) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `MaNV` varchar(10) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `MaPhieuDat` varchar(10) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `MaPhong` varchar(10) COLLATE utf8mb4_unicode_ci NOT NULL,
  `NgayVao` date DEFAULT NULL,
  PRIMARY KEY (`MaPhienPhong`),
  UNIQUE KEY `UKf3omlbud89aq1bujympierxxq` (`MaPhienCode`),
  KEY `FKhggeje71cekan71vyl9w0lepd` (`MaKH`),
  KEY `FKk5932of09c53ofdk5xj4ms543` (`MaNV`),
  KEY `FKmd0ri1824w9ecibqblkgy5vfr` (`MaPhieuDat`),
  KEY `FK99eplmxh3r2k7lpwwehdoeet2` (`MaPhong`),
  CONSTRAINT `FK99eplmxh3r2k7lpwwehdoeet2` FOREIGN KEY (`MaPhong`) REFERENCES `PHONGHAT` (`MaPhong`),
  CONSTRAINT `FKhggeje71cekan71vyl9w0lepd` FOREIGN KEY (`MaKH`) REFERENCES `KHACHHANG` (`MaKH`),
  CONSTRAINT `FKk5932of09c53ofdk5xj4ms543` FOREIGN KEY (`MaNV`) REFERENCES `NHANVIEN` (`MaNV`),
  CONSTRAINT `FKmd0ri1824w9ecibqblkgy5vfr` FOREIGN KEY (`MaPhieuDat`) REFERENCES `PHIEUDATPHONG` (`MaPhieuDat`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `PHIENPHONG`
--

LOCK TABLES `PHIENPHONG` WRITE;
/*!40000 ALTER TABLE `PHIENPHONG` DISABLE KEYS */;
INSERT INTO `PHIENPHONG` VALUES (1,_binary '\0','21:00:00','18:30:00','Vàng','P05-8421','Mai Giang Đông Gun',150000.00,'TV-0345','NV02',NULL,'P05',NULL),(2,_binary '','21:30:00','19:00:00','Bạc','VIP02-3915','Nguyễn Phương Bình',200000.00,'TV-0102','NV02',NULL,'VIP02',NULL),(3,_binary '','21:45:00','19:15:00','Thường','VIP03-6204','Lê Hoàng Nam',200000.00,'TV-0088','NV02',NULL,'VIP03',NULL),(4,_binary '\0','12:00:00','09:30:00','Vàng','VIP01-8840','Mai Giang Đông Gun',0.00,'TV-0345','NV02','DP-0001','VIP01',NULL),(5,_binary '','23:00:00','22:00:00','Vàng','P01-1598','Mai Giang Đông Gun',0.00,'TV-0345','NV02','DP-0002','P01','2026-12-24');
/*!40000 ALTER TABLE `PHIENPHONG` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `PHIEUDATPHONG`
--

DROP TABLE IF EXISTS `PHIEUDATPHONG`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `PHIEUDATPHONG` (
  `MaPhieuDat` varchar(10) COLLATE utf8mb4_unicode_ci NOT NULL,
  `GhiChu` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `GioBatDau` time NOT NULL,
  `GioKetThuc` time NOT NULL,
  `KenhDat` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `NgayHat` date NOT NULL,
  `NgayLap` datetime(6) NOT NULL,
  `SoNguoi` int NOT NULL,
  `TienCoc` decimal(12,2) NOT NULL,
  `TrangThai` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `XacNhanQua` varchar(10) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `MaKH` varchar(10) COLLATE utf8mb4_unicode_ci NOT NULL,
  `MaNV` varchar(10) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `MaPhong` varchar(10) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`MaPhieuDat`),
  KEY `FKddvrewgbbmsghl12f2kn73s03` (`MaKH`),
  KEY `FKgftego21op0o85scrv0704htq` (`MaNV`),
  KEY `FKb6oh2ppq0k3hojddllqr29a96` (`MaPhong`),
  CONSTRAINT `FKb6oh2ppq0k3hojddllqr29a96` FOREIGN KEY (`MaPhong`) REFERENCES `PHONGHAT` (`MaPhong`),
  CONSTRAINT `FKddvrewgbbmsghl12f2kn73s03` FOREIGN KEY (`MaKH`) REFERENCES `KHACHHANG` (`MaKH`),
  CONSTRAINT `FKgftego21op0o85scrv0704htq` FOREIGN KEY (`MaNV`) REFERENCES `NHANVIEN` (`MaNV`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `PHIEUDATPHONG`
--

LOCK TABLES `PHIEUDATPHONG` WRITE;
/*!40000 ALTER TABLE `PHIEUDATPHONG` DISABLE KEYS */;
INSERT INTO `PHIEUDATPHONG` VALUES ('DP-0001','','09:30:00','12:00:00','Online','2026-12-23','2026-12-23 09:22:42.245087',6,0.00,'Đã trả phòng','SMS','TV-0345','NV02','VIP01'),('DP-0002','','22:00:00','23:00:00','Online','2026-12-24','2026-12-24 21:59:15.970266',6,0.00,'Đã nhận phòng','SMS','TV-0345','NV02','P01');
/*!40000 ALTER TABLE `PHIEUDATPHONG` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `PHIEUGOIDICHVU`
--

DROP TABLE IF EXISTS `PHIEUGOIDICHVU`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `PHIEUGOIDICHVU` (
  `MaPhieuGoi` varchar(10) COLLATE utf8mb4_unicode_ci NOT NULL,
  `GhiChu` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `KenhGoi` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `NguoiGhi` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `ThoiGianGoi` datetime(6) NOT NULL,
  `TrangThai` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `MaKH` varchar(10) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `MaNV` varchar(10) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `MaPhienPhong` int DEFAULT NULL,
  `MaPhong` varchar(10) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`MaPhieuGoi`),
  KEY `FKlo2m0djrndumknl538geurvk0` (`MaKH`),
  KEY `FK3jygfflgh2ec1rhufgplvf8ys` (`MaNV`),
  KEY `FKgjc222bc84oroj411nwg295k5` (`MaPhienPhong`),
  KEY `FKtqgitrwhptygsq0jhvj3um2nt` (`MaPhong`),
  CONSTRAINT `FK3jygfflgh2ec1rhufgplvf8ys` FOREIGN KEY (`MaNV`) REFERENCES `NHANVIEN` (`MaNV`),
  CONSTRAINT `FKgjc222bc84oroj411nwg295k5` FOREIGN KEY (`MaPhienPhong`) REFERENCES `PHIENPHONG` (`MaPhienPhong`),
  CONSTRAINT `FKlo2m0djrndumknl538geurvk0` FOREIGN KEY (`MaKH`) REFERENCES `KHACHHANG` (`MaKH`),
  CONSTRAINT `FKtqgitrwhptygsq0jhvj3um2nt` FOREIGN KEY (`MaPhong`) REFERENCES `PHONGHAT` (`MaPhong`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `PHIEUGOIDICHVU`
--

LOCK TABLES `PHIEUGOIDICHVU` WRITE;
/*!40000 ALTER TABLE `PHIEUGOIDICHVU` DISABLE KEYS */;
INSERT INTO `PHIEUGOIDICHVU` VALUES ('DV-0001',NULL,'Tại phòng','Phạm Thái Tùng','2026-12-20 18:30:00.000000','Đã thanh toán','TV-0102','NV02',NULL,'P01'),('DV-0002',NULL,'Online','Huỳnh Thanh Thảo','2026-12-21 20:00:00.000000','Đã thanh toán','TV-0360','NV03',NULL,'L01'),('DV-0003',NULL,'Tại phòng','Phạm Thái Tùng','2026-12-22 20:10:00.000000','Đã thanh toán','TV-0211','NV02',NULL,'VIP01'),('DV-0004',NULL,'Online','Mai Giang Đông Gun','2026-12-23 18:45:00.000000','Đã thanh toán','TV-0345','NV02',1,'P05'),('DV-0005',NULL,'Tại phòng','Phạm Thái Tùng','2026-12-23 19:10:00.000000','Đã giao','TV-0102','NV02',2,'VIP02'),('DV-0006',NULL,'Tại phòng','Phạm Thái Tùng','2026-12-23 19:30:00.000000','Đã giao','TV-0088','NV02',3,'VIP03'),('DV-0007',NULL,'Online','Nguyễn Phương Bình','2026-12-23 19:20:00.000000','Chờ xác nhận','TV-0102',NULL,2,'VIP02'),('DV-0008','Tự động hủy do phòng đã thanh toán kết thúc phiên','Online','Mai Giang Đông Gun','2026-12-23 19:25:00.000000','Đã hủy','TV-0345',NULL,1,'P05'),('DV-0009',NULL,'Online','Mai Giang Đông Gun','2026-12-23 09:28:02.492812','Đã thanh toán','TV-0345','NV02',1,'P05'),('DV-0010',NULL,'Online','Mai Giang Đông Gun','2026-12-23 09:29:21.329968','Đã thanh toán','TV-0345','NV02',1,'P05'),('DV-0011',NULL,'Tại phòng','Phạm Thái Tùng','2026-12-23 09:40:39.486057','Đã thanh toán','TV-0345','NV02',4,'VIP01');
/*!40000 ALTER TABLE `PHIEUGOIDICHVU` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `PHIEUNHAPHANG`
--

DROP TABLE IF EXISTS `PHIEUNHAPHANG`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `PHIEUNHAPHANG` (
  `MaPhieuNhap` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `DoiChieu` varchar(30) COLLATE utf8mb4_unicode_ci NOT NULL,
  `GhiChu` text COLLATE utf8mb4_unicode_ci,
  `LyDoPhanHoi` text COLLATE utf8mb4_unicode_ci,
  `MaDonGiaoHang` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `NgayLap` datetime(6) NOT NULL,
  `NguoiGiao` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `NhaCungCapTen` varchar(150) COLLATE utf8mb4_unicode_ci NOT NULL,
  `ThoiGianDuyet` datetime(6) DEFAULT NULL,
  `TongTienNhap` decimal(14,2) NOT NULL,
  `TrangThai` varchar(30) COLLATE utf8mb4_unicode_ci NOT NULL,
  `MaNVLap` varchar(10) COLLATE utf8mb4_unicode_ci NOT NULL,
  `MaQLDuyet` varchar(10) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`MaPhieuNhap`),
  KEY `FKmvwdrtpt35kepog4n3u9yu2ny` (`MaNVLap`),
  KEY `FKakdupcmcburm63ps9q9wjtm6c` (`MaQLDuyet`),
  CONSTRAINT `FKakdupcmcburm63ps9q9wjtm6c` FOREIGN KEY (`MaQLDuyet`) REFERENCES `NHANVIEN` (`MaNV`),
  CONSTRAINT `FKmvwdrtpt35kepog4n3u9yu2ny` FOREIGN KEY (`MaNVLap`) REFERENCES `NHANVIEN` (`MaNV`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `PHIEUNHAPHANG`
--

LOCK TABLES `PHIEUNHAPHANG` WRITE;
/*!40000 ALTER TABLE `PHIEUNHAPHANG` DISABLE KEYS */;
INSERT INTO `PHIEUNHAPHANG` VALUES ('NH-0011','Khớp','Nhập kho hạt hướng dương và mực xé','Đã duyệt nhập đủ số lượng.','DG-2026-0911','2026-12-16 16:00:00.000000','Ngô Bảo Nam','Nhà phân phối Đồ Ăn Vặt An Phú','2026-12-16 16:30:00.000000',950000.00,'Đã nhập kho','NV03','NV01'),('NH-0012','Chênh lệch','Đơn giá nhập tăng bất thường','Đơn giá vượt mức hợp đồng 15%, đề nghị NCC báo giá lại.','DG-2026-0912','2026-12-18 09:10:00.000000','Võ Quang Huy','Công ty Thực Phẩm Nhanh HCM','2026-12-18 09:50:00.000000',960000.00,'Từ chối duyệt','NV02','NV01'),('NH-0013','Khớp','Trái cây tươi phục vụ cuối tuần','Hàng tươi đạt chất lượng.','DG-2026-0913','2026-12-20 14:20:00.000000','Phạm Thị Lan','Nông sản Tươi Sạch Đà Lạt','2026-12-20 15:00:00.000000',1407000.00,'Đã nhập kho','NV03','NV01'),('NH-0014','Khớp','Nhập định kỳ đầu tuần','Đã đối chiếu hóa đơn đỏ.','DG-2026-0914','2026-12-22 10:00:00.000000','Lê Minh Tài','Nhà phân phối Bia Heineken VN','2026-12-22 10:45:00.000000',1368000.00,'Đã nhập kho','NV02','NV01'),('NH-0015','Khớp','Bổ sung Bia Tiger và Khô bò sắp hết','Đã kiểm tra chứng từ và phê duyệt nhập kho.','DG-2026-0915','2026-12-23 15:30:00.000000','Trần Văn Vận','Tổng Kho Bia & Nước Ngọt Miền Nam','2026-12-23 09:26:41.299908',1664000.00,'Đã nhập kho','NV02','NV01'),('NH-0016','Khớp','Bổ sung khẩn mặt hàng Coca-Cola đang hết tồn',NULL,'DG-2026-0916','2026-12-23 17:15:00.000000','Nguyễn Văn Giao','Công ty TNHH Giải Khát Sài Gòn',NULL,528000.00,'Chờ duyệt','NV02',NULL);
/*!40000 ALTER TABLE `PHIEUNHAPHANG` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `PHONGHAT`
--

DROP TABLE IF EXISTS `PHONGHAT`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `PHONGHAT` (
  `MaPhong` varchar(10) COLLATE utf8mb4_unicode_ci NOT NULL,
  `CapNhatLuc` datetime(6) DEFAULT NULL,
  `GiaTheoGio` decimal(12,2) NOT NULL,
  `SucChua` int NOT NULL,
  `TenPhong` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `TrangThai` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `MaLoaiPhong` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`MaPhong`),
  KEY `FKgbbbwdyouuwgl3kf6hya5oeo8` (`MaLoaiPhong`),
  CONSTRAINT `FKgbbbwdyouuwgl3kf6hya5oeo8` FOREIGN KEY (`MaLoaiPhong`) REFERENCES `LOAIPHONG` (`MaLoaiPhong`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `PHONGHAT`
--

LOCK TABLES `PHONGHAT` WRITE;
/*!40000 ALTER TABLE `PHONGHAT` DISABLE KEYS */;
INSERT INTO `PHONGHAT` VALUES ('L01','2026-12-23 08:54:43.424956',260000.00,20,'Phòng Lớn 01','Trống','LP_LON'),('L02','2026-12-23 08:54:43.424956',280000.00,25,'Phòng Lớn 02','Bảo trì','LP_LON'),('P01','2026-12-24 22:00:07.518079',120000.00,6,'Phòng 01','Đang hát','LP_NHO'),('P02','2026-12-23 08:54:43.424956',120000.00,6,'Phòng 02','Đang dọn','LP_NHO'),('P03','2026-12-23 08:54:43.424956',150000.00,10,'Phòng 03','Trống','LP_THUONG'),('P04','2026-12-23 08:54:43.424956',150000.00,10,'Phòng 04','Trống','LP_THUONG'),('P05','2026-12-23 09:39:11.391845',150000.00,10,'Phòng 05','Trống','LP_THUONG'),('VIP01','2026-12-23 09:40:59.500711',250000.00,15,'Phòng VIP 01','Đang dọn','LP_VIP'),('VIP02','2026-12-23 08:54:43.424956',300000.00,20,'Phòng VIP 02','Đang hát','LP_VIP'),('VIP03','2026-12-23 08:54:43.424956',320000.00,22,'Phòng VIP 03','Đang hát','LP_VIP');
/*!40000 ALTER TABLE `PHONGHAT` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `TAIKHOAN`
--

DROP TABLE IF EXISTS `TAIKHOAN`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `TAIKHOAN` (
  `MaTaiKhoan` varchar(10) COLLATE utf8mb4_unicode_ci NOT NULL,
  `MatKhauHash` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `TenDangNhap` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `TrangThai` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `MaKH` varchar(10) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `MaNV` varchar(10) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `MaNhom` int NOT NULL,
  PRIMARY KEY (`MaTaiKhoan`),
  UNIQUE KEY `UKedjxsovv3mu9jek89yr3ch269` (`TenDangNhap`),
  UNIQUE KEY `UKp0f0nk0x1opvbofxslu2radwe` (`MaKH`),
  UNIQUE KEY `UK82r4ielsp9qycjefjlw4k5tyi` (`MaNV`),
  KEY `FKd5b8aq49aaba7yktr3k5ls9fx` (`MaNhom`),
  CONSTRAINT `FKd5b8aq49aaba7yktr3k5ls9fx` FOREIGN KEY (`MaNhom`) REFERENCES `NHOMNGUOIDUNG` (`MaNhom`),
  CONSTRAINT `FKicmy6dg5b1pygnbn4jncm396l` FOREIGN KEY (`MaNV`) REFERENCES `NHANVIEN` (`MaNV`),
  CONSTRAINT `FKp1m9rbqrqohtnm6lb35t9tj5f` FOREIGN KEY (`MaKH`) REFERENCES `KHACHHANG` (`MaKH`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `TAIKHOAN`
--

LOCK TABLES `TAIKHOAN` WRITE;
/*!40000 ALTER TABLE `TAIKHOAN` DISABLE KEYS */;
INSERT INTO `TAIKHOAN` VALUES ('TK01','$2a$10$7uyE5qMRfRZekHYCExwEkeriXHQkCjf.0tDKbPbvuktozQWDQbH0K','quanly','Hoạt động',NULL,'NV01',3),('TK02','$2a$10$7uyE5qMRfRZekHYCExwEkeriXHQkCjf.0tDKbPbvuktozQWDQbH0K','nhanvien','Hoạt động',NULL,'NV02',2),('TK03','$2a$10$7uyE5qMRfRZekHYCExwEkeriXHQkCjf.0tDKbPbvuktozQWDQbH0K','nhanvien2','Hoạt động',NULL,'NV03',2),('TK04','$2a$10$7uyE5qMRfRZekHYCExwEkeriXHQkCjf.0tDKbPbvuktozQWDQbH0K','nhanvien3','Đã khóa',NULL,'NV04',2),('TK05','$2a$10$7uyE5qMRfRZekHYCExwEkeriXHQkCjf.0tDKbPbvuktozQWDQbH0K','0988123456','Hoạt động','TV-0345',NULL,1),('TK06','$2a$10$7uyE5qMRfRZekHYCExwEkeriXHQkCjf.0tDKbPbvuktozQWDQbH0K','0912345678','Hoạt động','TV-0102',NULL,1),('TK07','$2a$10$7uyE5qMRfRZekHYCExwEkeriXHQkCjf.0tDKbPbvuktozQWDQbH0K','0909888777','Hoạt động','TV-0088',NULL,1),('TK08','$2a$10$7uyE5qMRfRZekHYCExwEkeriXHQkCjf.0tDKbPbvuktozQWDQbH0K','0934555666','Hoạt động','TV-0211',NULL,1);
/*!40000 ALTER TABLE `TAIKHOAN` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `THAMSO`
--

DROP TABLE IF EXISTS `THAMSO`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `THAMSO` (
  `MaTS` varchar(10) COLLATE utf8mb4_unicode_ci NOT NULL,
  `GhiChu` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `GiaTri` decimal(18,2) NOT NULL,
  `TenTS` varchar(150) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`MaTS`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `THAMSO`
--

LOCK TABLES `THAMSO` WRITE;
/*!40000 ALTER TABLE `THAMSO` DISABLE KEYS */;
INSERT INTO `THAMSO` VALUES ('TS01','Làm tròn thời lượng hát lên mốc 15 phút',15.00,'Phút làm tròn giờ hát'),('TS02','Tự hủy phiếu đặt phòng quá hạn giữ phòng',15.00,'Phút giữ phòng chờ xác nhận'),('TS03','Áp dụng khung 17:00 - 24:00',1.20,'Hệ số giờ cao điểm'),('TS04','Áp dụng cuối tuần và ngày lễ',1.35,'Hệ số cuối tuần / ngày lễ'),('TS05','Ưu đãi 5% cho hạng Bạc',5.00,'Phần trăm giảm hạng Bạc'),('TS06','Ưu đãi 10% cho hạng Vàng',10.00,'Phần trăm giảm hạng Vàng'),('TS07','10.000đ = 1 điểm',10000.00,'Số tiền (đ) cho 1 điểm tích lũy'),('TS08','Từ 50 điểm nâng lên hạng Bạc',50.00,'Ngưỡng điểm nâng hạng Bạc'),('TS09','Từ 150 điểm nâng lên hạng Vàng',150.00,'Ngưỡng điểm nâng hạng Vàng'),('TS10','Cảnh báo khi SoLuongTon <= 5',5.00,'Ngưỡng cảnh báo tồn kho thấp');
/*!40000 ALTER TABLE `THAMSO` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `THANHTOAN`
--

DROP TABLE IF EXISTS `THANHTOAN`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `THANHTOAN` (
  `MaThanhToan` int NOT NULL AUTO_INCREMENT,
  `MaGiaoDich` varchar(60) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `PhuongThuc` varchar(30) COLLATE utf8mb4_unicode_ci NOT NULL,
  `SoTien` decimal(12,2) NOT NULL,
  `ThoiGianTT` datetime(6) NOT NULL,
  `TrangThai` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `MaHoaDon` varchar(10) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`MaThanhToan`),
  KEY `FK5r6fopdnqemfggcxsjaagec4o` (`MaHoaDon`),
  CONSTRAINT `FK5r6fopdnqemfggcxsjaagec4o` FOREIGN KEY (`MaHoaDon`) REFERENCES `HOADON` (`MaHoaDon`)
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `THANHTOAN`
--

LOCK TABLES `THANHTOAN` WRITE;
/*!40000 ALTER TABLE `THANHTOAN` DISABLE KEYS */;
INSERT INTO `THANHTOAN` VALUES (1,'FT2612158821','Chuyển khoản/QR',605500.00,'2026-12-22 21:30:00.000000','Thành công','HD-0018'),(2,NULL,'Tiền mặt',341750.00,'2026-12-22 20:00:00.000000','Thành công','HD-0017'),(3,'FT2612147102','Chuyển khoản/QR',830000.00,'2026-12-21 22:30:00.000000','Thành công','HD-0016'),(4,NULL,'Tiền mặt',377500.00,'2026-12-21 16:40:00.000000','Thành công','HD-0015'),(5,'FT2612138812','Chuyển khoản/QR',261250.00,'2026-12-20 19:25:00.000000','Thành công','HD-0014'),(6,'FT2612124409','Chuyển khoản/QR',637000.00,'2026-12-20 22:00:00.000000','Thành công','HD-0013'),(7,NULL,'Tiền mặt',327750.00,'2026-12-19 16:00:00.000000','Thành công','HD-0012'),(8,NULL,'Tiền mặt',600000.00,'2026-12-19 21:00:00.000000','Thành công','HD-0011'),(9,NULL,'Tiền mặt',4255500.00,'2026-12-23 09:37:42.911349','Thành công','HD-0019'),(10,NULL,'Tiền mặt',6394500.00,'2026-12-23 09:40:59.497315','Thành công','HD-0020');
/*!40000 ALTER TABLE `THANHTOAN` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `THONGBAO`
--

DROP TABLE IF EXISTS `THONGBAO`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `THONGBAO` (
  `MaTB` int NOT NULL AUTO_INCREMENT,
  `DaDoc` bit(1) NOT NULL,
  `LoaiSuKien` varchar(30) COLLATE utf8mb4_unicode_ci NOT NULL,
  `MaThamChieu` varchar(30) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `NoiDung` varchar(500) COLLATE utf8mb4_unicode_ci NOT NULL,
  `ThoiGian` datetime(6) NOT NULL,
  `MaTaiKhoan` varchar(10) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`MaTB`),
  KEY `FKgppn7crr570qif6t04b7eceuk` (`MaTaiKhoan`),
  CONSTRAINT `FKgppn7crr570qif6t04b7eceuk` FOREIGN KEY (`MaTaiKhoan`) REFERENCES `TAIKHOAN` (`MaTaiKhoan`)
) ENGINE=InnoDB AUTO_INCREMENT=29 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `THONGBAO`
--

LOCK TABLES `THONGBAO` WRITE;
/*!40000 ALTER TABLE `THONGBAO` DISABLE KEYS */;
INSERT INTO `THONGBAO` VALUES (1,_binary '','DAT_PHONG_MOI','DP-0001','Khách hàng Mai Giang Đông Gun vừa gửi yêu cầu đặt phòng DP-0001 (VIP01, 2026-12-23 09:30 - 12:00).','2026-12-23 09:22:42.254553','TK02'),(2,_binary '','DAT_PHONG_MOI','DP-0001','Khách hàng Mai Giang Đông Gun vừa gửi yêu cầu đặt phòng DP-0001 (VIP01, 2026-12-23 09:30 - 12:00).','2026-12-23 09:22:42.257789','TK03'),(3,_binary '\0','KQ_DAT_PHONG','DP-0001','Phiếu đặt phòng DP-0001 (phòng VIP01, 2026-12-23 09:30 - 12:00) đã được Nhân viên xác nhận.','2026-12-23 09:23:13.635378','TK05'),(4,_binary '\0','KQ_DAT_PHONG','DP-0001','Đã xác nhận phiếu DP-0001 của khách Mai Giang Đông Gun.','2026-12-23 09:23:13.639125','TK02'),(5,_binary '\0','KQ_DAT_PHONG','DP-0001','Đã xác nhận phiếu DP-0001 của khách Mai Giang Đông Gun.','2026-12-23 09:23:13.640223','TK03'),(6,_binary '','PHONG_DANG_HAT','VIP01-8840','Phòng VIP01 (Phòng VIP 01) đã bắt đầu hát. Mã phiên phòng của bạn: VIP01-8840 • Giờ vào: 09:30.','2026-12-23 09:23:39.913311','TK05'),(7,_binary '\0','KQ_NHAP_KHO','NH-0015','Quản lý Nguyễn Xuân Huy đã PHÊ DUYỆT phiếu nhập NH-0015 (đã cộng tồn kho).','2026-12-23 09:26:41.309291','TK02'),(8,_binary '\0','KQ_NHAP_KHO','NH-0015','Quản lý Nguyễn Xuân Huy đã PHÊ DUYỆT phiếu nhập NH-0015 (đã cộng tồn kho).','2026-12-23 09:26:41.310913','TK03'),(9,_binary '','GOI_MON_MOI','DV-0009','Khách hàng Mai Giang Đông Gun vừa gọi 2 món cho phòng P05 (mã phiên P05-8421) — phiếu DV-0009.','2026-12-23 09:28:02.501674','TK02'),(10,_binary '','GOI_MON_MOI','DV-0009','Khách hàng Mai Giang Đông Gun vừa gọi 2 món cho phòng P05 (mã phiên P05-8421) — phiếu DV-0009.','2026-12-23 09:28:02.502799','TK03'),(11,_binary '\0','KQ_GOI_DICH_VU','DV-0009','Đơn dịch vụ DV-0009 (phòng P05) đã được xác nhận và giao lên phòng.','2026-12-23 09:28:52.449720','TK05'),(12,_binary '','GOI_MON_MOI','DV-0010','Khách hàng Mai Giang Đông Gun vừa gọi 14 món cho phòng P05 (mã phiên P05-8421) — phiếu DV-0010.','2026-12-23 09:29:21.350271','TK02'),(13,_binary '','GOI_MON_MOI','DV-0010','Khách hàng Mai Giang Đông Gun vừa gọi 14 món cho phòng P05 (mã phiên P05-8421) — phiếu DV-0010.','2026-12-23 09:29:21.351779','TK03'),(14,_binary '\0','KQ_GOI_DICH_VU','DV-0010','Đơn dịch vụ DV-0010 (phòng P05) đã được xác nhận và giao lên phòng.','2026-12-23 09:29:25.940823','TK05'),(21,_binary '\0','KET_THUC_PHONG','HD-0019','Phiên phòng P05-8421 (phòng P05) đã kết thúc. Hóa đơn HD-0019 đã thanh toán, tổng 4.255.500 đ. Cảm ơn quý khách!','2026-12-23 09:37:42.924010','TK05'),(22,_binary '\0','KET_THUC_PHONG','HD-0020','Phiên phòng VIP01-8840 (phòng VIP01) đã kết thúc. Hóa đơn HD-0020 đã thanh toán, tổng 6.394.500 đ. Cảm ơn quý khách!','2026-12-23 09:40:59.502320','TK05'),(23,_binary '','DAT_PHONG_MOI','DP-0002','Khách hàng Mai Giang Đông Gun vừa gửi yêu cầu đặt phòng DP-0002 (P01, 2026-12-24 22:00 - 23:00).','2026-12-24 21:59:16.069835','TK02'),(24,_binary '','DAT_PHONG_MOI','DP-0002','Khách hàng Mai Giang Đông Gun vừa gửi yêu cầu đặt phòng DP-0002 (P01, 2026-12-24 22:00 - 23:00).','2026-12-24 21:59:16.227566','TK03'),(25,_binary '\0','KQ_DAT_PHONG','DP-0002','Phiếu đặt phòng DP-0002 (phòng P01, 2026-12-24 22:00 - 23:00) đã được Nhân viên xác nhận.','2026-12-24 21:59:41.078217','TK05'),(26,_binary '\0','KQ_DAT_PHONG','DP-0002','Đã xác nhận phiếu DP-0002 của khách Mai Giang Đông Gun.','2026-12-24 21:59:41.104026','TK02'),(27,_binary '\0','KQ_DAT_PHONG','DP-0002','Đã xác nhận phiếu DP-0002 của khách Mai Giang Đông Gun.','2026-12-24 21:59:41.111952','TK03'),(28,_binary '\0','PHONG_DANG_HAT','P01-1598','Phòng P01 (Phòng 01) đã bắt đầu hát. Mã phiên phòng của bạn: P01-1598 • Giờ vào: 22:00.','2026-12-24 22:00:07.513372','TK05');
/*!40000 ALTER TABLE `THONGBAO` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `UUDAI`
--

DROP TABLE IF EXISTS `UUDAI`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `UUDAI` (
  `MaUuDai` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `GiaTri` decimal(12,2) NOT NULL,
  `LoaiUuDai` varchar(10) COLLATE utf8mb4_unicode_ci NOT NULL,
  `NgayBatDau` date NOT NULL,
  `NgayKetThuc` date NOT NULL,
  `TenUuDai` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `TrangThai` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`MaUuDai`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `UUDAI`
--

LOCK TABLES `UUDAI` WRITE;
/*!40000 ALTER TABLE `UUDAI` DISABLE KEYS */;
INSERT INTO `UUDAI` VALUES ('KM-GV',10.00,'PERCENT','2026-01-01','2027-12-31','Giờ vàng buổi trưa (-10%)','Hoạt động'),('KM-NHOM',80000.00,'AMOUNT','2026-01-01','2027-12-31','Nhóm đông trên 10 khách (-80.000đ)','Hoạt động'),('KM-SN',50000.00,'AMOUNT','2026-01-01','2027-12-31','Ưu đãi sinh nhật (-50.000đ)','Hoạt động'),('KM00',0.00,'NONE','2026-01-01','2027-12-31','Không áp dụng khuyến mãi','Hoạt động');
/*!40000 ALTER TABLE `UUDAI` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping routines for database 'karaoke_xuan_huy'
--
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-24 22:10:42
