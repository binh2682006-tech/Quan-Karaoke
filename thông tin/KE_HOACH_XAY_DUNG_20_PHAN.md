# KẾ HOẠCH XÂY DỰNG DỰ ÁN (20 PHẦN) — HỆ THỐNG QUẢN LÝ & ĐẶT PHÒNG QUÁN KARAOKE XUÂN HUY

> **Nguồn đặc tả:** [Bao_cao_hoan_chinh_Karaoke_Xuan_Huy bản sao.docx](<./Bao_cao_hoan_chinh_Karaoke_Xuan_Huy%20bản%20sao.docx>) & Bộ giao diện chuẩn 16 màn hình [web-karaoke-xuan-huy](./web-karaoke-xuan-huy/index.html)
> **Nhóm thực hiện:** ANH10
> **Phạm vi:** Đầy đủ 30 bảng CSDL, 16 màn hình (`MH01`–`MH16`), 10 tham số cấu hình động (`TS01`–`TS10`), 22 ràng buộc toàn vẹn (`RB01`–`RB22`), phân tách chặt 3 vai trò (`Khách hàng`, `Nhân viên`, `Quản lý`) trên 2 cổng giao diện tông màu **Cinema Navy**.

---

## Kiến trúc & Quy ước kỹ thuật đã chốt

| Thành phần                           | Công nghệ / Quy ước                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                                       |
| :------------------------------------- | :------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| **Backend**                      | Spring Boot 4.2.0 (Java 21, Maven), Spring Web MVC, Spring Data JPA, Spring Validation, `spring-security-crypto` (BCrypt), Spring Scheduling (`@Scheduled`), Lombok. Package gốc: `com.anh10.karaoke`.                                                                                                                                                                                                                                                                                                                                                                                                 |
| **Database**                     | MySQL 8.4 LTS + phpMyAdmin trên Docker (`karaoke_xuan_huy`, `utf8mb4_unicode_ci`, `+07:00`). Giữ nguyên tên bảng/cột viết hoa bằng `PhysicalNamingStrategyStandardImpl`.                                                                                                                                                                                                                                                                                                                                                                                                                      |
| **Frontend**                     | React 19 + Vite 8 (JavaScript `.jsx`) + **Tailwind CSS v4** (bảng màu Cinema Navy `#070B14` / `#0E1628` / `#15213A` / `#2563EB`) + **Lucide Icons** (`lucide-react`) + `react-router-dom` + `axios`.                                                                                                                                                                                                                                                                                                                                                                            |
| **Xác thực & Phân quyền**    | Token phiên lưu trong bảng `PHIENDANGNHAP` + Custom Auth Filter (`OncePerRequestFilter`) + RBAC động 6 bảng (`NHOMNGUOIDUNG`, `TAIKHOAN`, `PHIENDANGNHAP`, `NHOMCHUCNANG`, `CHUCNANG`, `PHANQUYEN`).                                                                                                                                                                                                                                                                                                                                                                                    |
| **Ranh giới 3 Vai trò**        | **Khách hàng:** Tra cứu, đặt phòng trực tuyến, gọi món tại phòng đang hát (khóa qua Chủ phòng / Mã phiên `P05-8421`). **Nhân viên:** Vận hành sơ đồ phòng, đặt phòng 3 Tab, gọi món & tồn kho, thu tiền/lập hóa đơn & gửi yêu cầu khiếu nại, lập phiếu yêu cầu nhập kho (`Chờ duyệt`). **Quản lý:** Giám sát sơ đồ phòng (chỉ xem), thẩm định khiếu nại (không lập hóa đơn), phê duyệt phiếu nhập kho (không lập phiếu), quản trị danh mục Phòng/Dịch vụ/Tài khoản/Tham số & Báo cáo thống kê. |
| **Cập nhật trực tiếp**       | **HTTP Polling** (4 giây) đồng bộ badge đơn đặt phòng chờ xác nhận, đơn gọi món tại phòng, phiếu khiếu nại chờ Quản lý xử lý (mở khóa thu tiền tức thì khi duyệt xong) và phiếu yêu cầu nhập kho chờ duyệt.                                                                                                                                                                                                                                                                                                                                                      |
| **Tự động hóa & Xuất tệp** | **Scheduler (`@Scheduled`):** Tự động hủy phiếu đặt phòng quá hạn giữ phòng `TS02` (15 phút) và tự động nâng hạng thành viên (`Bạc`/`Vàng`) theo điểm tích lũy. **Xuất tệp:** Xuất PDF Hóa đơn thanh toán (OpenPDF) và xuất Báo cáo thống kê ra Excel (`.xlsx` — Apache POI), PDF (`.pdf`) & CSV (`.csv`).                                                                                                                                                                                                                                 |
| **Kiểm thử & Demo**            | Mỗi phần gồm: JUnit 5 + MockMvc (Backend) + kịch bản test API (`curl`/Postman) + kịch bản chạy Demo trực quan trên trình duyệt.                                                                                                                                                                                                                                                                                                                                                                                                                                                                 |

### Ánh xạ 16 Màn hình (`MH01`–`MH16`) từ Bộ Giao diện HTML Chuẩn

|  Mã MH  | Tệp HTML đối chiếu     | Cổng / Vai trò được phép                     | Tên màn hình & Nghiệp vụ cốt lõi                                                                                                                |
| :------: | :------------------------- | :------------------------------------------------- | :----------------------------------------------------------------------------------------------------------------------------------------------------- |
| `MH01` | `index.html`             | Cổng Khách (Công khai)                          | Trang chủ & Tra cứu (3 Tab: Lưới 10 phòng xem chi tiết • Bảng giá khung giờ • Thực đơn dịch vụ)                                        |
| `MH02` | `dang-nhap.html`         | Cổng Chung (3 Tab)                                | Đăng nhập Khách hàng (SĐT) • Đăng ký Thành viên mới • Đăng nhập Cổng Nội bộ                                                        |
| `MH03` | `khach-dat-phong.html`   | `KHACH_HANG`                                     | Tìm phòng trống theo khung giờ/sức chứa & Gửi yêu cầu Đặt phòng trực tuyến (`Chờ xác nhận`)                                         |
| `MH04` | `khach-goi-dich-vu.html` | `KHACH_HANG`                                     | Gọi dịch vụ tại phòng đang hát (Cổng khóa xác thực Chủ phòng hoặc nhập Mã phiên phòng `P05-8421`)                                  |
| `MH05` | `khach-lich-su.html`     | `KHACH_HANG`                                     | Phiếu của tôi (Hạng & Điểm tích lũy, Banner Mã phiên phòng đang hát, Lịch sử đặt phòng & gọi món)                                  |
| `MH06` | `so-do-phong.html`       | `NHAN_VIEN` (Thao tác) / `QUAN_LY` (Chỉ xem) | Sơ đồ lưới 10 phòng hát — Nhân viên nhận phòng/đổi trạng thái; Quản lý giám sát thời gian thực (Chỉ xem)                        |
| `MH07` | `dat-phong.html`         | Chỉ `NHAN_VIEN`                                 | Quản lý Đặt phòng 3 Tab: (1) Lập phiếu & Lưới màu 10 phòng • (2) Duyệt phiếu chờ • (3) Lịch theo Ngày & Giờ (mặc định `Today`) |
| `MH08` | `goi-dich-vu.html`       | Chỉ `NHAN_VIEN`                                 | Duyệt đơn dịch vụ từ phòng đang hát, Kiểm tra cảnh báo tồn kho & Ghi phiếu gọi món trực tiếp                                         |
| `MH09` | `thanh-toan.html`        | Chỉ `NHAN_VIEN`                                 | Tính tiền giờ hát (làm tròn 15p), Gửi yêu cầu khiếu nại lên Quản lý (khóa tạm thu tiền), Thu tiền mặt/VietQR & In hóa đơn        |
| `MH10` | `quan-ly-khieu-nai.html` | Chỉ `QUAN_LY`                                   | Thẩm định & Xử lý khiếu nại hóa đơn (Chấp nhận điều chỉnh SL món/giờ ra & hoàn tồn kho, hoặc Từ chối — không lập hóa đơn)  |
| `MH11` | `nhap-hang.html`         | Chỉ `NHAN_VIEN`                                 | Kiểm nhận hàng giao từ NCC & Lập phiếu yêu cầu nhập kho (`Chờ duyệt` — chưa cộng tồn kho)                                             |
| `MH12` | `quan-ly-duyet-kho.html` | Chỉ `QUAN_LY`                                   | Thẩm định & Phê duyệt phiếu yêu cầu nhập hàng (Phê duyệt cộng tồn kho ngay, hoặc Từ chối kèm lý do — không lập phiếu)           |
| `MH13` | `quan-ly-phong.html`     | Chỉ `QUAN_LY`                                   | Quản lý danh mục Phòng hát (Thêm mới, chỉnh sửa loại phòng, sức chứa, giá giờ, trạng thái bảo trì)                                  |
| `MH14` | `quan-ly-dich-vu.html`   | Chỉ `QUAN_LY`                                   | Quản lý danh mục Dịch vụ & Mặt hàng (Thêm mới, sửa đơn giá bán, mở bán / ngừng bán)                                                  |
| `MH15` | `quan-ly-tai-khoan.html` | Chỉ `QUAN_LY`                                   | Quản lý Tài khoản hệ thống (Tạo TK Nhân viên/Quản lý, khóa phiên tức thì, cấp lại mật khẩu, Nhật ký & Tham số `THAMSO`)        |
| `MH16` | `bao-cao.html`           | Chỉ `QUAN_LY`                                   | Báo cáo thống kê (Doanh thu & Số giờ hát • Dịch vụ bán ra • Biến động tồn kho) & Xuất Excel / PDF / CSV                               |

### Lệnh chạy nhanh dùng chung

- **Bật Database:** `docker compose up -d` (MySQL 8.4 tại cổng `3306`, phpMyAdmin tại `http://localhost:8081`).
- **Chạy Backend:** `cd backend` → `.\mvnw.cmd spring-boot:run` (hoặc chạy `KaraokeApplication.java` tại `http://localhost:8080`).
- **Chạy Frontend:** `cd frontend` → `npm.cmd run dev` (mở tại `http://localhost:5173`).

---

## Bảng theo dõi tiến độ tổng thể (20 Phần)

- [X] **Phần 1:** Nền tảng CSDL Danh mục, Tham số động (`THAMSO` `TS01`–`TS10`) & Data Seeding chuẩn 10 Phòng / 10 Dịch vụ
- [X] **Phần 2:** Xác thực phiên (`PHIENDANGNHAP`), `AuthFilter`, BCrypt & Chuẩn hóa JSON lỗi toàn cục
- [X] **Phần 3:** Đăng ký Khách hàng theo SĐT, Hồ sơ Thành viên & Màn hình Đăng nhập 3 Tab (`MH02`)
- [X] **Phần 4:** Phân quyền động RBAC 6 bảng tách bạch 3 Vai trò & Khung giao diện Cinema Navy 2 Cổng
- [X] **Phần 5:** Hệ thống Thông báo thời gian thực (`THONGBAO` Polling 4s) & Nhật ký kiểm toán (`NHATKY`)
- [X] **Phần 6:** Cổng Khách hàng Công khai — Tra cứu Lưới 10 Phòng, Bảng giá Khung giờ & Thực đơn (`MH01`)
- [X] **Phần 7:** Thuật toán Kiểm tra Phòng trống chống trùng lịch & Khách Đặt phòng Trực tuyến (`MH03`)
- [X] **Phần 8:** Sơ đồ Lưới Phòng hát — Nhân viên Nhận phòng sinh Mã phiên (`P05-8421`) & Quản lý Giám sát Chỉ xem (`MH06`)
- [X] **Phần 9:** Quản lý Đặt phòng Nhân viên (Phần A) — Lập phiếu trực tiếp trên Lưới Trạng thái Phòng theo Màu (`MH07` - Tab 1)
- [X] **Phần 10:** Quản lý Đặt phòng Nhân viên (Phần B) — Duyệt Phiếu Online, Lịch Đặt theo Ngày/Giờ mặc định `Today` & Scheduler Giữ phòng (`MH07` - Tab 2 & 3)
- [X] **Phần 11:** Cổng Khóa Mã Phiên Phòng (`PHIENPHONG`) & Khách Gọi Dịch vụ Trực tiếp tại Phòng đang hát (`MH04`)
- [X] **Phần 12:** Trang Phiếu của tôi — Theo dõi Mã phiên phòng, Hạng/Điểm Thành viên & Hủy phiếu Chờ xác nhận (`MH05`)
- [X] **Phần 13:** Nhân viên Duyệt Đơn món tại Phòng, Kiểm tra Cảnh báo Tồn kho (`TS10`) & Ghi Phiếu Trực tiếp (`MH08`)
- [X] **Phần 14:** Động cơ Tính tiền Giờ hát (Làm tròn `TS01`=15p, Khung giờ, Ưu đãi Hạng & Khuyến mãi, Trừ Cọc) & Xem trước Hóa đơn (`MH09` - Tính tiền)
- [X] **Phần 15:** Luồng Phối hợp Khiếu nại 2 Bước — Nhân viên Gửi Yêu cầu (Khóa tạm Thu tiền) & Quản lý Thẩm định Điều chỉnh / Hoàn kho (`MH09` & `MH10`)
- [X] **Phần 16:** Thu tiền Mặt / VietQR, Xuất Hóa đơn PDF, Tự động Tích điểm Nâng hạng & Giải phóng Phòng về Trống (`MH09` - Chốt HĐ)
- [X] **Phần 17:** Luồng Phối hợp Kho 2 Bước — Nhân viên Kiểm hàng Lập Phiếu Yêu cầu (`Chờ duyệt`) & Quản lý Phê duyệt Cộng Tồn kho (`MH11` & `MH12`)
- [X] **Phần 18:** Quản trị Danh mục Phòng hát & Danh mục Thực đơn Dịch vụ cho Quản lý (`MH13` & `MH14`)
- [X] **Phần 19:** Quản trị Tài khoản Nhân sự, Khóa phiên Tức thì, Tra cứu Nhật ký & Cấu hình Tham số động `TS01`–`TS10` (`MH15`)
- [X] **Phần 20:** Báo cáo Thống kê Doanh thu / Dịch vụ / Tồn kho, Xuất Excel (`.xlsx`) / PDF (`.pdf`) / CSV & Kiểm thử Hồi quy End-to-End (`MH16`)

---

## PHẦN 1: Nền tảng CSDL Danh mục, Tham số động (`THAMSO` `TS01`–`TS10`) & Data Seeding chuẩn

- **Tên chức năng:** Khởi tạo Docker MySQL 8.4, 8 bảng danh mục & thực thể gốc (`LOAIPHONG`, `KHUNGGIO`, `PHONGHAT`, `NHOMDICHVU`, `DICHVU`, `HANGTHANHVIEN`, `UUDAI`, `NHACUNGCAP`), bảng tham số động `THAMSO` (`TS01`–`TS10`) và bộ nạp dữ liệu mẫu tự động (`DataSeeder`).
- **Bảng CSDL liên quan:** `LOAIPHONG`, `KHUNGGIO`, `PHONGHAT`, `NHOMDICHVU`, `DICHVU`, `HANGTHANHVIEN`, `UUDAI`, `NHACUNGCAP`, `THAMSO`, `NHOMNGUOIDUNG`.

### Mô tả chức năng & Workflow chi tiết

Phần này xây dựng toàn bộ tầng dữ liệu nền (master data & dynamic configuration) khớp 100% với dữ liệu mẫu của 16 trang HTML mà không hardcode các quy tắc tính tiền trong mã nguồn:

- **Danh mục phòng & khung giờ:** Bảng `LOAIPHONG` định nghĩa 4 loại phòng (`Nhỏ`, `Thường`, `Lớn`, `VIP` kèm sức chứa chuẩn & giá gốc); bảng `KHUNGGIO` định nghĩa 3 hệ số tính tiền giờ hát (`GIO_THUONG` hệ số `1.00`, `CAO_DIEM` 17h–24h hệ số `1.20`, `CUOI_TUAN` hệ số `1.35`); bảng `PHONGHAT` lưu 10 phòng chuẩn (`P01`–`P05`, `L01`–`L02`, `VIP01`–`VIP03`).
- **Danh mục dịch vụ, nhà cung cấp & ưu đãi:** Bảng `NHOMDICHVU` (`Đồ ăn`, `Thức uống`, `Trái cây`), bảng `DICHVU` lưu 10 mặt hàng (`DV01` Nước suối đến `DV10` Hạt hướng dương, gồm cả mặt hàng sắp hết `DV07` tồn `3` và hết hàng `DV09` tồn `0`), bảng `NHACUNGCAP` và bảng `UUDAI` (`KM00`, `KM-SN` `-50.000đ`, `KM-GV` `-10%`, `KM-NHOM` `-80.000đ`).
- **Hạng thành viên & 10 Tham số động (`THAMSO`):** Lưu `HANGTHANHVIEN` (`THUONG` 0%, `BAC` 5% từ 50 điểm, `VANG` 10% từ 150 điểm) và 10 tham số `TS01`–`TS10` (`TS01=15` phút làm tròn giờ hát, `TS02=15` phút giữ phòng, `TS03=1.20`, `TS04=1.35`, `TS05=5`, `TS06=10`, `TS07=10000` đ/điểm, `TS08=50`, `TS09=150`, `TS10=5` ngưỡng cảnh báo tồn kho thấp).

**Workflow khởi động & phục vụ dữ liệu danh mục:**

1. Bật `docker compose up -d` → khởi chạy container MySQL 8.4 (`karaoke_xuan_huy`) và phpMyAdmin (`8081`).
2. Spring Boot khởi động → Hibernate tạo schema với tên bảng/cột viết hoa nguyên bản qua `PhysicalNamingStrategyStandardImpl`.
3. `DataSeeder` (`CommandLineRunner`) chạy tuần tự theo thứ tự khóa ngoại: `NHOMNGUOIDUNG` → `HANGTHANHVIEN` → `LOAIPHONG` → `KHUNGGIO` → `PHONGHAT` (10 phòng) → `NHOMDICHVU` → `DICHVU` (10 mặt hàng) → `NHACUNGCAP` → `UUDAI` → `THAMSO` (`TS01`–`TS10`), kiểm tra `existsById` trước khi chèn để đảm bảo **idempotent**.
4. Các màn hình tra cứu hoặc bộ lọc gọi `GET /api/danh-muc/{loai}` để lấy dữ liệu danh mục công khai không cần đăng nhập.

### Danh sách file thay đổi / tạo mới

| Loại     | Đường dẫn file                                                             | Mô tả chi tiết chức năng từng file                                                                                                                                                                                                                                                       |
| :-------- | :----------------------------------------------------------------------------- | :--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Tạo mới | `docker-compose.yml`                                                         | Khai báo container `mysql:8.4` (database `karaoke_xuan_huy`, charset `utf8mb4`, múi giờ `+07:00`, volume bền vững) và `phpmyadmin` tại cổng `8081`.                                                                                                                        |
| Tạo mới | `backend/src/main/resources/application.properties`                          | Cấu hình kết nối JDBC MySQL, `PhysicalNamingStrategyStandardImpl`, `ddl-auto=update`, pool HikariCP và Jackson timezone `Asia/Ho_Chi_Minh`.                                                                                                                                         |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/entity/LoaiPhong.java`              | Entity ánh xạ bảng `LOAIPHONG` gồm `maLoaiPhong` (`PK`, `VARCHAR(20)`), `tenLoaiPhong` (`Nhỏ`, `Thường`, `Lớn`, `VIP`), `moTaSucChua`, `giaGioChuan` (`BigDecimal > 0`).                                                                                       |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/entity/KhungGio.java`               | Entity ánh xạ bảng `KHUNGGIO` gồm `maKhungGio` (`PK`), `tenKhungGio`, `gioBatDau`, `gioKetThuc`, `heSoNhan` (`DECIMAL(4,2)`: `1.00`, `1.20`, `1.35`) phục vụ bảng giá `MH01` và tính hóa đơn `MH09`.                                                    |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/entity/PhongHat.java`               | Entity ánh xạ bảng `PHONGHAT` gồm `maPhong` (`PK`: `P01`..`VIP03`), `tenPhong`, FK `loaiPhong` (`MaLoaiPhong`), `sucChua` (`> 0`, RB03), `giaTheoGio` (`> 0`, RB04), `trangThai` (`Trống`, `Đang hát`, `Đang dọn`, `Bảo trì`) và `capNhatLuc`. |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/entity/NhomDichVu.java`             | Entity ánh xạ bảng `NHOMDICHVU` gồm `maNhomDV` (`PK`), `tenNhomDV` (`UNIQUE`: `Đồ ăn`, `Thức uống`, `Trái cây`) và `thuTu`.                                                                                                                                      |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/entity/DichVu.java`                 | Entity ánh xạ bảng `DICHVU` gồm `maDichVu` (`PK`: `DV01`..`DV10`), `tenDichVu` (`UNIQUE`), FK `nhomDichVu` (`MaNhomDV`), `donGiaBan` (`> 0`, RB08), `soLuongTon` (`>= 0`, RB09) và `trangThai` (`Đang bán`, `Ngừng bán`).                             |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/entity/HangThanhVien.java`          | Entity ánh xạ bảng `HANGTHANHVIEN` gồm `maHang` (`PK`: `THUONG`, `BAC`, `VANG`), `tenHang`, `phanTramGiam` (`0`, `5`, `10`) và `diemToiThieu` (`0`, `50`, `150`).                                                                                           |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/entity/UuDai.java`                  | Entity ánh xạ bảng `UUDAI` gồm `maUuDai` (`PK`), `tenUuDai`, `loaiUuDai` (`NONE`, `PERCENT`, `AMOUNT`), `giaTri`, `ngayBatDau`, `ngayKetThuc` (`ngayKetThuc >= ngayBatDau`, RB15) và `trangThai`.                                                               |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/entity/NhaCungCap.java`             | Entity ánh xạ bảng `NHACUNGCAP` gồm `maNCC` (`PK`), `tenNCC` (`UNIQUE`), `soDienThoai`, `diaChi` phục vụ lập và duyệt phiếu nhập hàng (`MH11`, `MH12`).                                                                                                          |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/entity/ThamSo.java`                 | Entity ánh xạ bảng `THAMSO` gồm `maTS` (`PK`, `TS01`–`TS10`), `tenTS`, `giaTri` (`DECIMAL(18,2)` dùng `BigDecimal`) và `ghiChu`.                                                                                                                                    |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/repository/MasterRepositories.java` | Bộ interface JPA Repository riêng cho từng bảng danh mục (`LoaiPhongRepository`, `KhungGioRepository`, `PhongHatRepository`, `NhomDichVuRepository`, `DichVuRepository`, `HangThanhVienRepository`, `UuDaiRepository`, `NhaCungCapRepository`, `ThamSoRepository`).     |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/service/ThamSoService.java`         | Service trung tâm đọc `getDecimal(maTS)`, `getInt(maTS)`, `getAll()` và cập nhật tham số động; giúp mọi module tính giờ, tích điểm, cảnh báo kho đọc trực tiếp từ CSDL.                                                                                           |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/controller/DanhMucController.java`  | REST Controller mở các endpoint `GET /api/danh-muc/*` (`/loai-phong`, `/khung-gio`, `/nhom-dich-vu`, `/hang-thanh-vien`, `/uu-dai`, `/nha-cung-cap`) phục vụ dropdown và tra cứu công khai.                                                                               |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/config/DataSeeder.java`             | `CommandLineRunner` tự động nạp idempotent 4 loại phòng, 3 khung giờ, 10 phòng hát, 3 nhóm dịch vụ, 10 mặt hàng, 4 nhà cung cấp, 4 chương trình khuyến mãi, 3 hạng thành viên và 10 tham số `TS01`–`TS10`.                                                    |
| Tạo mới | `backend/src/test/java/com/anh10/karaoke/DataSeederTest.java`                | Integration Test (`@SpringBootTest`) xác minh sau khi boot có đúng 10 `PHONGHAT`, 10 `DICHVU`, 10 `THAMSO` (`TS01 == 15`, `TS10 == 5`), chạy lại `DataSeeder` lần 2 không phát sinh bản ghi trùng.                                                                    |

### Kiểm thử & Chạy Demo

- **JUnit 5 + MockMvc:** Chạy `DataSeederTest` xác nhận seed lặp lại an toàn, `GET /api/danh-muc/loai-phong` trả HTTP `200` gồm đủ 4 loại phòng.
- **Test API:** Gọi `GET http://localhost:8080/api/danh-muc/khung-gio` và `GET http://localhost:8080/api/danh-muc/uu-dai`.
- **Chạy Demo:** Mở phpMyAdmin (`http://localhost:8081`) → kiểm tra các bảng danh mục và 10 dòng `THAMSO` hiển thị chuẩn tiếng Việt `utf8mb4`.

---

## PHẦN 2: Xác thực phiên (`PHIENDANGNHAP`), `AuthFilter`, BCrypt & Chuẩn hóa JSON lỗi toàn cục

- **Tên chức năng:** Xây dựng tầng tài khoản (`NHOMNGUOIDUNG`, `TAIKHOAN`, `NHANVIEN`, `KHACHHANG`), quản lý token phiên đăng nhập trong bảng `PHIENDANGNHAP`, bộ lọc `AuthFilter` bảo vệ API, ẩn `matKhauHash` và chuẩn hóa cấu trúc lỗi JSON toàn hệ thống.
- **Bảng CSDL / Ràng buộc:** `NHOMNGUOIDUNG`, `TAIKHOAN`, `NHANVIEN`, `KHACHHANG`, `PHIENDANGNHAP` (RB01: `TenDangNhap` duy nhất; RB02: mỗi nhân viên 1 tài khoản; RB19: mỗi khách hàng tối đa 1 tài khoản).

### Mô tả chức năng & Workflow chi tiết

Phần này thiết lập cơ chế xác thực có trạng thái (stateful session token) để có thể thu hồi phiên tức thì khi Quản lý khóa tài khoản ở `MH15`:

- **Liên kết Tài khoản ↔ Nhân sự / Khách hàng:** Bảng `TAIKHOAN` liên kết với `NHOMNGUOIDUNG` (`KHACH_HANG`, `NHAN_VIEN`, `QUAN_LY`), có FK `MaNV` (`UNIQUE`, nullable) trỏ tới `NHANVIEN` và FK `MaKH` (`UNIQUE`, nullable) trỏ tới `KHACHHANG`. Mật khẩu lưu bằng chuỗi băm `BCryptPasswordEncoder`.
- **Phiên đăng nhập (`PHIENDANGNHAP`):** Khi đăng nhập thành công (và `TrangThai == 'Hoạt động'`), hệ thống sinh UUID token lưu vào `PHIENDANGNHAP` kèm `HetHanLuc = NOW() + 7 ngày`, trả về `AuthResponse` sạch (không bao giờ trả `matKhauHash`).
- **Bộ lọc `AuthFilter` & `GlobalExceptionHandler`:** Chặn mọi request ngoài danh sách công khai (`/api/auth/login`, `/api/auth/register`, `/api/public/**`, `/api/danh-muc/**`); trả `401` nếu thiếu/hết hạn token hoặc tài khoản vừa bị khóa; gom mọi lỗi validation `@Valid` và lỗi ràng buộc nghiệp vụ về `ApiErrorResponse`.

**Workflow đăng nhập → gọi API bảo vệ → đăng xuất:**

1. **Login (`POST /api/auth/login`):** Client gửi `{username, password, portal}` (`portal = CUSTOMER` cho tab Khách hàng hoặc `INTERNAL` cho tab Nội bộ) → `AuthService` tìm `TAIKHOAN`, kiểm tra đúng cổng (không cho tài khoản Khách đăng nhập vào tab Nội bộ và ngược lại), kiểm tra `TrangThai == 'Hoạt động'`, đối chiếu BCrypt → lưu `PHIENDANGNHAP` → trả `AuthResponse`.
2. **Xác thực request (`AuthFilter`):** Mọi API nội bộ gửi `Authorization: Bearer <token>` → `AuthFilter` tra bảng `PHIENDANGNHAP`, xác nhận `HetHanLuc > NOW()` và `taiKhoan.trangThai == 'Hoạt động'` → gắn `currentUser` vào `HttpServletRequest` để Controller/Service kiểm tra quyền.
3. **Logout (`POST /api/auth/logout`):** Xóa token khỏi `PHIENDANGNHAP` → gọi lại `/api/auth/me` lập tức nhận `401 Unauthorized`.

### Danh sách file thay đổi / tạo mới

| Loại     | Đường dẫn file                                                                  | Mô tả chi tiết chức năng từng file                                                                                                                                                                                                                                                                      |
| :-------- | :---------------------------------------------------------------------------------- | :------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/entity/NhomNguoiDung.java`               | Entity ánh xạ bảng `NHOMNGUOIDUNG` gồm `maNhom` (`PK`: `1..3`), `maVaiTro` (`KHACH_HANG`, `NHAN_VIEN`, `QUAN_LY`) và `tenNhom`.                                                                                                                                                        |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/entity/NhanVien.java`                    | Entity ánh xạ bảng `NHANVIEN` gồm `maNV` (`PK`: `NV01`..`NV04`), `hoTen`, `soDienThoai`, `chucDanh` (`Quản lý`, `Nhân viên`) và `ngayVaoLam`.                                                                                                                                  |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/entity/KhachHang.java`                   | Entity ánh xạ bảng `KHACHHANG` gồm `maKH` (`PK`: `TV-0345`..), `hoTen`, `soDienThoai` (`UNIQUE`), `email`, FK `hangThanhVien` (`MaHang`) và `diemTichLuy` (`>= 0`).                                                                                                              |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/entity/TaiKhoan.java`                    | Entity ánh xạ bảng `TAIKHOAN` gồm `maTaiKhoan` (`PK`), `tenDangNhap` (`UNIQUE`, RB01), `matKhauHash`, `trangThai` (`Hoạt động`, `Đã khóa`), FK `nhomNguoiDung`, FK `@OneToOne` `nhanVien` (`UNIQUE`, RB02) và FK `@OneToOne` `khachHang` (`UNIQUE`, RB19).         |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/entity/PhienDangNhap.java`               | Entity ánh xạ bảng `PHIENDANGNHAP` gồm `maPhien` (`PK`, `IDENTITY`), FK `taiKhoan` (`MaTaiKhoan`), `token` (`UNIQUE`, `NOT NULL`), `taoLuc` và `hetHanLuc`.                                                                                                                        |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/repository/TaiKhoanRepository.java`      | Interface JPA định nghĩa `findByTenDangNhap(String)`, `existsByTenDangNhap(String)`, `existsByNhanVien_MaNV(String)` và `existsByKhachHang_MaKH(String)`.                                                                                                                                         |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/repository/PhienDangNhapRepository.java` | Interface JPA định nghĩa `findByToken(String)`, `deleteByToken(String)` và `deleteByTaiKhoan_MaTaiKhoan(String)` để thu hồi toàn bộ phiên khi khóa tài khoản.                                                                                                                              |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/dto/LoginRequest.java`                   | DTO nhận yêu cầu đăng nhập gồm `username` (`@NotBlank`), `password` (`@NotBlank`) và `portal` (`CUSTOMER` hoặc `INTERNAL`).                                                                                                                                                            |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/dto/AuthResponse.java`                   | DTO phản hồi an toàn chứa `token`, `maTaiKhoan`, `maNV`, `maKH`, `hoTen`, `username`, `role` (`KHACH_HANG`/`NHAN_VIEN`/`QUAN_LY`), `hangThanhVien`, `diemTichLuy` và `defaultHome`.                                                                                            |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/dto/ApiErrorResponse.java`               | DTO chuẩn hóa mọi phản hồi lỗi HTTP gồm `status`, `message`, `errors` (`Map<String, String>`) và `timestamp`.                                                                                                                                                                               |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/exception/GlobalExceptionHandler.java`   | `@RestControllerAdvice` bắt lỗi `@Valid` (`400`), lỗi phân quyền (`403`), không tìm thấy dữ liệu (`404`) và vi phạm ràng buộc toàn vẹn (`400`) trả về `ApiErrorResponse` tiếng Việt rõ ràng.                                                                              |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/config/AuthFilter.java`                  | `OncePerRequestFilter` kiểm tra Bearer Token trong `PHIENDANGNHAP`, chặn ngay tài khoản `Đã khóa` hoặc token hết hạn bằng HTTP `401`, gắn `currentUser` vào request attribute.                                                                                                         |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/config/CorsConfig.java`                  | Mở CORS cho Frontend Vite (`http://localhost:5173`) với đầy đủ headers `Authorization`, `Content-Type` và các method REST.                                                                                                                                                                      |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/service/AuthService.java`                | Xử lý `dangNhap`, `dangXuat`, `layThongTinPhienHienTai`, kiểm tra khớp cổng đăng nhập (`CUSTOMER` vs `INTERNAL`) và trạng thái khóa tài khoản.                                                                                                                                        |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/controller/AuthController.java`          | REST Controller mở `POST /api/auth/login`, `POST /api/auth/logout` và `GET /api/auth/me`.                                                                                                                                                                                                             |
| Sửa      | `backend/src/main/java/com/anh10/karaoke/config/DataSeeder.java`                  | Seed đủ 8 tài khoản mẫu giống `store.js`: `quanly` (`NV01` Nguyễn Xuân Huy), `nhanvien` (`NV02` Phạm Thái Tùng), `nhanvien2` (`NV03` Vũ Đức Huy), `nhanvien3` (`NV04` Đã khóa) và 4 khách hàng thành viên (`0988123456` Hạng Vàng, `0912345678` Hạng Bạc...). |
| Tạo mới | `backend/src/test/java/com/anh10/karaoke/AuthFlowTest.java`                       | Test `MockMvc`: đăng nhập đúng trả token & ẩn `matKhauHash`; tài khoản `nhanvien3` (`Đã khóa`) đăng nhập bị chặn `403`; dùng SĐT khách đăng nhập vào cổng `INTERNAL` bị từ chối `400`; logout xong gọi `/me` trả `401`.                                       |

### Kiểm thử & Chạy Demo

- **JUnit 5 + MockMvc:** Chạy `AuthFlowTest` kiểm tra đủ 4 kịch bản bảo mật phiên.
- **Test API:** `POST /api/auth/login` với `quanly / 123456` → nhận `token` → gọi `GET /api/auth/me` → gọi `POST /api/auth/logout`.
- **Chạy Demo:** Kiểm tra bảng `PHIENDANGNHAP` trên phpMyAdmin ghi nhận phiên mới khi đăng nhập và xóa ngay khi đăng xuất.

---

## PHẦN 3: Đăng ký Khách hàng theo SĐT, Liên kết Hồ sơ Thành viên & Màn hình Đăng nhập 3 Tab (`MH02`)

- **Tên chức năng:** Luồng đăng ký tài khoản khách hàng bằng số điện thoại (tự động liên kết hồ sơ thành viên cũ nếu khách từng đặt tại quầy hoặc tạo mới hồ sơ `TV-xxxx` hạng `Thường`) và giao diện `MH02` 3 Tab chuẩn Cinema Navy (`Khách hàng` • `Đăng ký mới` • `Nội bộ`).
- **Bảng CSDL / Màn hình:** `KHACHHANG`, `TAIKHOAN`, `PHIENDANGNHAP` — `MH02` (`dang-nhap.html`).

### Mô tả chức năng & Workflow chi tiết

Phần này bám sát hoàn toàn hành vi của trang `dang-nhap.html` (`MH02`):

- **Đăng ký thông minh bằng Số điện thoại:** Khách nhập SĐT (10 chữ số), Họ tên, Email (tùy chọn) và Mật khẩu ($\ge 6$ ký tự):
  - Nếu SĐT đã có tài khoản trong `TAIKHOAN` → báo lỗi yêu cầu chuyển sang tab Đăng nhập.
  - Nếu SĐT từng được Nhân viên lưu trong `KHACHHANG` khi đặt phòng tại quầy (nhưng chưa có `TAIKHOAN`) → tự động liên kết tài khoản mới vào đúng mã `MaKH` đó để giữ nguyên hạng và điểm tích lũy cũ!
  - Nếu là khách hoàn toàn mới → tự sinh mã `TV-xxxx`, khởi tạo hạng `THUONG` (`0` điểm), tạo `TAIKHOAN` và tự động tạo phiên đăng nhập trả về `AuthResponse` ngay trong 1 bước.
- **Giao diện `MH02` 3 Tab (`LoginPage.jsx`):** Tái hiện bố cục 2 cột Cinema Navy của `dang-nhap.html`, hỗ trợ query `?tab=staff` (mở thẳng tab Nội bộ) và `?next=...` (đăng nhập xong quay lại đúng trang khách đang định mở, ví dụ Đặt phòng hoặc Gọi dịch vụ), kèm cụm nút chọn nhanh tài khoản demo để thuyết trình mượt mà.

**Workflow Đăng ký & Điều hướng thông minh (`MH02`):**

1. Khách chưa đăng nhập bấm vào *Đặt phòng* hoặc *Gọi dịch vụ* → chuyển tới `/dang-nhap?next=/khach-dat-phong`.
2. Khách chọn Tab **Đăng ký mới**, điền SĐT, Họ tên, Email, Mật khẩu → bấm **Tạo tài khoản & Đăng nhập** → gọi `POST /api/auth/register`.
3. `AuthService.dangKyKhachHang` chạy trong `@Transactional`: validate SĐT chuẩn 10 số & chưa có `TAIKHOAN` → tìm hoặc tạo `KHACHHANG` → tạo `TAIKHOAN` (`role = KHACH_HANG`) → tạo `PHIENDANGNHAP` → trả `AuthResponse`.
4. Frontend lưu token vào `localStorage` và tự chuyển thẳng khách về URL `next` (`/khach-dat-phong`).
5. Với nhân sự quán, mở `/dang-nhap?tab=staff` → đăng nhập `nhanvien` tự chuyển về `/so-do-phong` (`MH06`), đăng nhập `quanly` tự chuyển về `/quan-ly-khieu-nai` (`MH10`).

### Danh sách file thay đổi / tạo mới

| Loại     | Đường dẫn file                                                              | Mô tả chi tiết chức năng từng file                                                                                                                                                                                                                                               |
| :-------- | :------------------------------------------------------------------------------ | :------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/repository/KhachHangRepository.java` | Interface JPA định nghĩa `findBySoDienThoai(String)`, `existsBySoDienThoai(String)` và hàm sinh mã tuần tự `TV-xxxx`.                                                                                                                                                    |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/dto/CustomerRegisterRequest.java`    | DTO đăng ký khách hàng gồm `soDienThoai` (`@Pattern("^0[0-9]{9}$")`), `hoTen` (`@NotBlank`), `email` (`@Email` tùy chọn) và `matKhau` (`@Size(min = 6)`).                                                                                                     |
| Sửa      | `backend/src/main/java/com/anh10/karaoke/service/AuthService.java`            | Bổ sung `dangKyKhachHang(req)` (`@Transactional`): chặn trùng `tenDangNhap` (SĐT), tự động liên kết `KhachHang` sẵn có theo SĐT hoặc tạo mới `TV-xxxx` hạng `THUONG`, tạo `TaiKhoan` và sinh phiên `PhienDangNhap` ngay.                            |
| Sửa      | `backend/src/main/java/com/anh10/karaoke/controller/AuthController.java`      | Mở thêm endpoint công khai `POST /api/auth/register` trả về `AuthResponse`.                                                                                                                                                                                                   |
| Tạo mới | `frontend/src/api/axiosClient.js`                                             | Cấu hình `axios` (`baseURL: 'http://localhost:8080/api'`), tự gắn `Authorization: Bearer <token>` và tự động điều hướng về `/dang-nhap` khi nhận HTTP `401`.                                                                                                   |
| Tạo mới | `frontend/src/api/authApi.js`                                                 | Module gom các hàm `login`, `registerCustomer`, `logout`, `getMe`.                                                                                                                                                                                                           |
| Tạo mới | `frontend/src/pages/auth/LoginPage.jsx`                                       | Màn hình `MH02` chuẩn giao diện `dang-nhap.html`: Hero giới thiệu bên trái + Khung 3 Tab bên phải (`Khách hàng`, `Đăng ký mới`, `Nội bộ`), đọc `?tab=staff` & `?next=...`, kèm nút điền nhanh tài khoản demo Vàng/Bạc/Nhân viên/Quản lý. |
| Tạo mới | `backend/src/test/java/com/anh10/karaoke/CustomerRegisterTest.java`           | Test `MockMvc`: đăng ký SĐT mới sinh `TV-xxxx` + trả token `200`; đăng ký trùng SĐT `0988123456` bị chặn `400`; khách vãng lai đã có hồ sơ `KHACHHANG` đăng ký SĐT được kế thừa nguyên điểm tích lũy cũ.                                |

### Kiểm thử & Chạy Demo

- **JUnit 5 + MockMvc:** Chạy `CustomerRegisterTest` kiểm tra cả 3 nhánh đăng ký SĐT.
- **Chạy Demo:** Mở `http://localhost:5173/dang-nhap` → chuyển qua lại 3 Tab → đăng ký khách hàng mới `0905111222` → tự động đăng nhập và thấy badge `Hạng Thường` trên thanh điều hướng.

---

## PHẦN 4: Phân quyền động RBAC 6 bảng tách bạch 3 Vai trò & Khung giao diện Cinema Navy 2 Cổng

- **Tên chức năng:** Hoàn thiện mô hình phân quyền RBAC 6 bảng, tách tuyệt đối quyền **Nhân viên vận hành** và **Quản lý giám sát – phê duyệt**, dựng 2 bộ khung Layout (`CustomerLayout` Top Navbar & `InternalLayout` Sidebar Dashboard kèm hộp `⇄ Chuyển vai trò` nhanh).
- **Bảng CSDL / Màn hình:** `NHOMNGUOIDUNG`, `NHOMCHUCNANG`, `CHUCNANG`, `PHANQUYEN` — Khung điều hướng toàn hệ thống (`auth.js` & `style.css`).

### Mô tả chức năng & Workflow chi tiết

Phần này hiện thực hóa chính xác ma trận phân quyền đã chốt trên `auth.js`:

- **Tách bạch hoàn toàn Nhân viên & Quản lý ngay từ CSDL `PHANQUYEN`:**
  - Nhóm `NHAN_VIEN` chỉ được cấp quyền nhóm **Vận hành quán**: `MH06` Sơ đồ phòng (đầy đủ thao tác), `MH07` Đặt phòng, `MH08` Gọi dịch vụ, `MH09` Thanh toán & Hóa đơn, `MH11` Yêu cầu nhập hàng.
  - Nhóm `QUAN_LY` **không được cấp quyền** vào `MH07`, `MH08`, `MH09`, `MH11`; thay vào đó chỉ nhận 2 nhóm menu:
    1. **Giám sát & Phê duyệt:** `MH06` Sơ đồ phòng (chỉ quyền `Xem = true`, `Sua = false` → chế độ Giám sát chỉ xem), `MH10` Xử lý khiếu nại, `MH12` Duyệt phiếu nhập hàng.
    2. **Quản trị hệ thống:** `MH13` Quản lý phòng, `MH14` Quản lý dịch vụ, `MH15` Quản lý tài khoản, `MH16` Báo cáo thống kê.
- **Chặn quyền kép (Frontend + Backend):** Nếu `QUAN_LY` gõ trực tiếp URL `/dat-phong` hoặc gọi `POST /api/hoa-don`, cả `RoleGuard` trên React (hiển thị thẻ `🔒 Chức năng không thuộc phạm vi vai trò Quản lý`) lẫn `@RequireRole` Interceptor dưới Spring Boot (`403 Forbidden`) đều chặn ngay.

**Workflow nạp Menu động & Kiểm soát truy cập 2 Cổng:**

1. Khi user đăng nhập hoặc F5 trang, `AuthContext` gọi `GET /api/auth/me` và `GET /api/menu/me`.
2. Nếu là trang Cổng Khách (`MH01`, `MH03`–`MH05`), `CustomerLayout` render thanh **Top Navbar** màu xanh đen (`Tra cứu & Bảng giá`, `Đặt phòng`, `Gọi dịch vụ`, `Phiếu của tôi`), bên phải hiển thị badge `👤 Họ tên • Hạng Vàng` (nếu là Khách) hoặc nút `Vào trang Nhân viên / Quản lý` (nếu đang đăng nhập tài khoản nội bộ).
3. Nếu là trang Cổng Nội bộ (`MH06`–`MH16`), `InternalLayout` render **Sidebar 276px** bên trái theo đúng các nhóm chức năng từ `/api/menu/me`, kèm **Topbar** tiêu đề trang và hộp chọn nhanh `⇄ Chuyển vai trò` (cho phép chuyển nhanh giữa Khách hàng / Nhân viên / Quản lý khi chạy Demo).

### Danh sách file thay đổi / tạo mới

| Loại     | Đường dẫn file                                                              | Mô tả chi tiết chức năng từng file                                                                                                                                                                                                                      |
| :-------- | :------------------------------------------------------------------------------ | :------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/entity/NhomChucNang.java`            | Entity ánh xạ bảng `NHOMCHUCNANG` gồm `maNhomCN` (`PK`), `tenNhomCN` (`Vận hành quán`, `Giám sát & Phê duyệt`, `Quản trị hệ thống`), `nhanVaiTro` (`Nhân viên`, `Quản lý`) và `thuTu`.                              |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/entity/ChucNang.java`                | Entity ánh xạ bảng `CHUCNANG` gồm `maCN` (`PK`: `MH06`..`MH16`), FK `nhomChucNang`, `tenMenu`, `duongDanUrl`, `icon`, `badgeKey` (`pendingBookings`, `pendingOrders`, `pendingComplaints`, `pendingImports`) và `thuTu`.   |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/entity/PhanQuyenId.java`             | `@Embeddable` khóa chính phức hợp `(maNhom, maCN)` cho bảng `PHANQUYEN`.                                                                                                                                                                           |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/entity/PhanQuyen.java`               | Entity ánh xạ bảng `PHANQUYEN` liên kết `NhomNguoiDung` và `ChucNang`, lưu cờ `quyenXem`, `quyenThaoTac` (ví dụ `QUAN_LY` ở `MH06` có `quyenXem = true`, `quyenThaoTac = false`).                                               |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/repository/PhanQuyenRepository.java` | Truy vấn danh sách quyền theo `maNhom` có `quyenXem = true` sắp xếp theo `nhomChucNang.thuTu` và `chucNang.thuTu`.                                                                                                                             |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/security/RequireRoles.java`          | Custom Annotation `@RequireRoles({"NHAN_VIEN"})` gắn lên các Controller method để HandlerInterceptor kiểm tra vai trò chặt chẽ ở tầng Backend.                                                                                                   |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/security/RbacInterceptor.java`       | `HandlerInterceptor` đọc `@RequireRoles` trên endpoint đang gọi, đối chiếu với `currentUser.role`; trả JSON `403 Forbidden` nếu Quản lý gọi API bán hàng của Nhân viên hoặc ngược lại.                                         |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/controller/MenuController.java`      | Mở `GET /api/menu/me` trả cây menu Sidebar động + cờ `readOnly` trên từng màn hình + bộ đếm badge thời gian thực cho user nội bộ.                                                                                                        |
| Sửa      | `backend/src/main/java/com/anh10/karaoke/config/DataSeeder.java`              | Seed 3 `NHOMCHUCNANG`, 11 `CHUCNANG` nội bộ (`MH06`–`MH16`) và ma trận `PHANQUYEN` tách biệt hoàn toàn `NHAN_VIEN` và `QUAN_LY`.                                                                                                      |
| Sửa      | `frontend/src/index.css`                                                      | Khai báo hệ biến màu & component classes **Cinema Navy Dark Theme** (`--bg-canvas: #070B14`, `--bg-surface: #0E1628`, `--primary: #2563EB`, `.room-tile`, `.page-tabs`, `.badge-*`) đồng bộ 100% với `css/style.css`.             |
| Tạo mới | `frontend/src/context/AuthContext.jsx`                                        | Quản lý phiên đăng nhập, danh sách `navGroups` Sidebar, số đếm `badges` và hàm `switchDemoRole(role)` phục vụ hộp chuyển nhanh vai trò trên Topbar.                                                                                   |
| Tạo mới | `frontend/src/components/layout/CustomerLayout.jsx`                           | Khung Top Navbar cho Cổng Khách hàng (`MH01`, `MH03`, `MH04`, `MH05`), hiển thị thẻ yêu cầu đăng nhập khách hàng khi trang có `requireCustomer = true`.                                                                               |
| Tạo mới | `frontend/src/components/layout/InternalLayout.jsx`                           | Khung Sidebar + Topbar cho Cổng Nội bộ (`MH06`–`MH16`), tự động hiển thị badge số đơn chờ trên từng mục menu và thẻ chặn truy cập `🔒` nếu sai vai trò.                                                                           |
| Tạo mới | `backend/src/test/java/com/anh10/karaoke/RbacPermissionTest.java`             | Test `MockMvc`: token `QUAN_LY` gọi `GET /api/menu/me` không chứa `dat-phong`, `goi-dich-vu`, `thanh-toan`, `nhap-hang`; ở `so-do-phong` nhận `quyenThaoTac = false`; token `NHAN_VIEN` gọi API của `QUAN_LY` bị chặn `403`. |

### Kiểm thử & Chạy Demo

- **JUnit 5 + MockMvc:** Chạy `RbacPermissionTest` xác minh phân tách tuyệt đối quyền Nhân viên và Quản lý.
- **Chạy Demo:** Đăng nhập `nhanvien` → thấy 5 menu *Vận hành quán*; dùng hộp `⇄ Chuyển vai trò` trên góc phải chuyển sang `Quản lý` → Sidebar lập tức đổi sang *Giám sát & Phê duyệt* + *Quản trị hệ thống*, gõ thử `/dat-phong` thấy màn hình chặn quyền rõ ràng.

---

## PHẦN 5: Hệ thống Thông báo thời gian thực (`THONGBAO` Polling 4s) & Nhật ký kiểm toán (`NHATKY`)

- **Tên chức năng:** Dịch vụ gửi thông báo theo sự kiện (`THONGBAO`), đồng bộ số đếm badge trên Sidebar + chuông thông báo bằng HTTP Polling 4 giây, và dịch vụ ghi nhật ký kiểm toán (`NHATKY`) cho mọi thao tác xét duyệt/quản trị.
- **Bảng CSDL liên quan:** `THONGBAO`, `NHATKY`.

### Mô tả chức năng & Workflow chi tiết

Trong hệ thống Karaoke Xuân Huy có **4 luồng phối hợp liên vai trò** cần phản hồi gần thời gian thực mà không cần F5 trang:

1. Khách gửi phiếu đặt phòng (`MH03`) → badge `Đặt phòng` bên Nhân viên tăng ngay.
2. Khách tại phòng gửi đơn gọi món (`MH04`) → badge `Gọi dịch vụ` bên Nhân viên tăng ngay.
3. Nhân viên gửi phiếu khiếu nại hóa đơn (`MH09`) → badge `Xử lý khiếu nại` bên Quản lý tăng ngay; khi Quản lý bấm Duyệt/Từ chối (`MH10`) → màn hình `MH09` của Nhân viên tự động nhận kết quả và mở khóa nút thu tiền.
4. Nhân viên gửi phiếu yêu cầu nhập hàng (`MH11`) → badge `Duyệt phiếu nhập hàng` bên Quản lý tăng ngay; khi Quản lý duyệt (`MH12`) → tồn kho cập nhật và thông báo trả về Nhân viên.

**Workflow Polling đồng bộ Badge & Ghi Nhật ký kiểm toán:**

1. Khi bất kỳ sự kiện nào trong 4 luồng trên xảy ra, Service nghiệp vụ gọi `thongBaoService.guiChoVaiTro(vaiTro, loaiSuKien, noiDung, maThamChieu)` hoặc `guiChoTaiKhoan(maTK, ...)`.
2. Trên `InternalLayout` và `CustomerLayout`, hook `useRealtimeBadges` chạy `setInterval` mỗi **4 giây** gọi `GET /api/thong-bao/dong-bo` — API gọn nhẹ trả về `{ unreadCount, badges: { pendingBookings, pendingOrders, pendingComplaints, pendingImports }, lastEventTimestamp }`.
3. Khi `lastEventTimestamp` thay đổi, trang đang mở tự động làm mới dữ liệu bảng mà không làm mất dữ liệu form đang nhập; chuông thông báo trên Topbar hiện danh sách thông báo mới nhất.
4. Mọi quyết định phê duyệt/quản trị (duyệt khiếu nại, duyệt kho, khóa tài khoản, sửa giá phòng/dịch vụ, đổi `THAMSO`) đều gọi `nhatKyService.ghi(...)` lưu vào bảng `NHATKY`.

### Danh sách file thay đổi / tạo mới

| Loại     | Đường dẫn file                                                             | Mô tả chi tiết chức năng từng file                                                                                                                                                                                                                                                                       |
| :-------- | :----------------------------------------------------------------------------- | :------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/entity/ThongBao.java`               | Entity ánh xạ bảng `THONGBAO` gồm `maTB` (`PK`, `IDENTITY`), FK `taiKhoanNhan` (`MaTaiKhoan`), `loaiSuKien` (`DAT_PHONG_MOI`, `GOI_MON_MOI`, `KHIEU_NAI_MOI`, `KQ_KHIEU_NAI`, `YC_NHAP_KHO`, `KQ_NHAP_KHO`), `noiDung`, `maThamChieu`, `daDoc` (`BIT`) và `thoiGian`. |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/entity/NhatKy.java`                 | Entity ánh xạ bảng `NHATKY` gồm `maNK` (`PK`, `IDENTITY`), FK `taiKhoan` (`MaTaiKhoan`), `hanhDong`, `doiTuong`, `maDoiTuong`, `chiTiet` (`TEXT`) và `thoiGian`.                                                                                                                  |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/repository/ThongBaoRepository.java` | Truy vấn 25 thông báo mới nhất của user, đếm số thông báo chưa đọc và đánh dấu đã đọc hàng loạt.                                                                                                                                                                                       |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/repository/NhatKyRepository.java`   | Truy vấn lịch sử kiểm toán lọc theo tài khoản thực hiện, loại hành động và khoảng thời gian.                                                                                                                                                                                                  |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/service/ThongBaoService.java`       | Cung cấp `guiChoTaiKhoan(...)`, `guiChoVaiTro(maVaiTro, ...)` (gửi tới các tài khoản đang hoạt động thuộc vai trò đó) và `layGoiDongBo(currentUser)` tổng hợp nhanh 4 bộ đếm badge.                                                                                                  |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/service/NhatKyService.java`         | Service ghi vết kiểm toán dùng chung `ghi(nguoiThucHien, hanhDong, doiTuong, maDoiTuong, chiTiet)` cho toàn bộ thao tác của Quản lý và Nhân viên.                                                                                                                                               |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/controller/ThongBaoController.java` | Mở `GET /api/thong-bao/dong-bo`, `GET /api/thong-bao`, `PATCH /api/thong-bao/{id}/read` và `PATCH /api/thong-bao/read-all`.                                                                                                                                                                          |
| Tạo mới | `frontend/src/hooks/useRealtimeSync.js`                                      | Custom React Hook chạy HTTP Polling 4 giây tới `/api/thong-bao/dong-bo`, cập nhật `badges` trên Sidebar và phát sự kiện refresh cho màn hình đang mở khi có thay đổi mới.                                                                                                                |
| Tạo mới | `frontend/src/components/common/NotificationBell.jsx`                        | Chuông thông báo trên Header/Topbar hiển thị số chưa đọc và dropdown lịch sử sự kiện kèm điều hướng nhanh tới màn hình xử lý tương ứng.                                                                                                                                            |
| Tạo mới | `backend/src/test/java/com/anh10/karaoke/ThongBaoNhatKyTest.java`            | Test `MockMvc`: gửi thông báo theo vai trò `QUAN_LY` chỉ tài khoản Quản lý nhận được; `GET /api/thong-bao/dong-bo` trả đúng 4 chỉ số badge; `NhatKyService` lưu chuẩn dấu vết kiểm toán.                                                                                       |

### Kiểm thử & Chạy Demo

- **JUnit 5 + MockMvc:** Chạy `ThongBaoNhatKyTest`.
- **Chạy Demo:** Mở 2 cửa sổ trình duyệt song song (Nhân viên & Quản lý) → tạo 1 thông báo thử nghiệm → sau tối đa 4 giây chuông và số đếm Sidebar tự động nhảy số không cần F5.

---

## PHẦN 6: Cổng Khách hàng Công khai — Tra cứu Lưới 10 Phòng, Bảng giá Khung giờ & Thực đơn (`MH01`)

- **Tên chức năng:** Trang chủ tra cứu công khai `MH01` dành cho mọi khách truy cập (không bắt buộc đăng nhập) gồm Banner thống kê phòng trống trực tiếp, ô tìm kiếm từ khóa tức thời và 3 Tab: **Danh sách 10 phòng dạng lưới ô chọn xem chi tiết**, **Bảng giá theo khung giờ** và **Thực đơn dịch vụ**.
- **Bảng CSDL / Màn hình:** `PHONGHAT`, `LOAIPHONG`, `KHUNGGIO`, `DICHVU`, `NHOMDICHVU` — `MH01` (`index.html`).

### Mô tả chức năng & Workflow chi tiết

Phần này tái hiện trọn vẹn giao diện và trải nghiệm của `index.html` (`MH01`):

- **KPI trực tiếp trên Hero Banner:** Đếm trực tiếp từ CSDL số phòng đang `Trống / Tổng số phòng` và số phòng `Đang hát` cùng tổng số món `Đang bán`.
- **Tab 1 — Danh sách phòng dạng lưới ô (`room-tile-grid`):** Hiển thị 10 phòng với chấm màu trạng thái (`Trống` xanh lá, `Đang hát` xanh dương, `Đang dọn` vàng, `Bảo trì` xám), loại phòng, sức chứa và giá theo giờ (`150k/h`). Khách bấm chọn bất kỳ ô phòng nào → cột chi tiết bên phải hiển thị đầy đủ thông số, chính sách làm tròn 15 phút và nút **`📅 Đặt phòng loại ...`** dẫn thẳng sang `MH03?type=...` (nếu phòng đang `Bảo trì` thì khóa nút).
- **Tab 2 — Bảng giá khung giờ:** Tự động nhân `LOAIPHONG.GiaGioChuan` với 3 hệ số trong `KHUNGGIO` (`TS03=1.20`, `TS04=1.35`) để hiển thị bảng giá Giờ thường, Giờ cao điểm (17h–24h) và Cuối tuần/Ngày lễ.
- **Tab 3 — Thực đơn dịch vụ:** Hiển thị các mặt hàng `Đang bán` kèm nhóm món, đơn giá và tình trạng tồn kho (`Sẵn sàng` hoặc `Tạm hết`), lọc chung với ô từ khóa tìm kiếm (nhánh ngoại lệ: nếu không khớp từ khóa nào thì hiện cảnh báo vàng hướng dẫn thử từ khóa khác).

**Workflow Khách tra cứu thông tin (`MH01`):**

1. Khách mở `http://localhost:5173/` → Frontend gọi `GET /api/public/tra-cuu` nạp đồng thời danh sách phòng, bảng giá khung giờ và thực đơn đang bán.
2. Khách gõ từ khóa vào ô tìm kiếm (ví dụ `"VIP"` hoặc `"Trà đào"`) → bộ lọc phản hồi tức thì trên Tab đang mở; nếu rỗng thì hiển thị thông báo không tìm thấy kết quả đúng đặc tả UC `Tra cứu thông tin`.
3. Khách click vào ô `VIP01` trên lưới → xem chi tiết sức chứa 15 người, giá `250.000 đ/giờ` → bấm **Đặt phòng loại VIP** → chuyển sang `/khach-dat-phong?type=VIP`.

### Danh sách file thay đổi / tạo mới

| Loại     | Đường dẫn file                                                                 | Mô tả chi tiết chức năng từng file                                                                                                                                                                                                                                                    |
| :-------- | :--------------------------------------------------------------------------------- | :------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/dto/PublicCatalogResponse.java`         | DTO tổng hợp dữ liệu công khai cho trang chủ `MH01` gồm `thongKeNhanh` (`soPhongTrong`, `soPhongDangHat`, `tongSoPhong`, `soMonDangBan`), `danhSachPhong`, `bangGiaKhungGio` và `thucDonDichVu` (chỉ lộ trạng thái còn/tạm hết cho khách, ẩn giá vốn). |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/service/TraCuuService.java`             | Service tổng hợp dữ liệu tra cứu từ `PHONGHAT`, `LOAIPHONG`, `KHUNGGIO` (nhân hệ số động) và `DICHVU` (`trangThai == 'Đang bán'`), hỗ trợ lọc theo từ khóa và nhóm trên API.                                                                                |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/controller/PublicTraCuuController.java` | REST Controller công khai (`GET /api/public/tra-cuu` và `GET /api/public/phong/{maPhong}`) không yêu cầu token đăng nhập.                                                                                                                                                       |
| Tạo mới | `frontend/src/api/publicApi.js`                                                  | Module gọi API `/public/tra-cuu` cho trang chủ Cổng Khách hàng.                                                                                                                                                                                                                      |
| Tạo mới | `frontend/src/pages/customer/HomeLookupPage.jsx`                                 | Màn hình `MH01` chuẩn `index.html`: Hero Banner Cinema Navy + Khung tìm kiếm từ khóa + 3 Tab (`Danh sách phòng` dạng lưới ô chọn xem chi tiết bên phải, `Bảng giá khung giờ`, `Thực đơn dịch vụ`).                                                       |
| Tạo mới | `backend/src/test/java/com/anh10/karaoke/PublicTraCuuTest.java`                  | Test `MockMvc`: gọi `GET /api/public/tra-cuu` không cần token trả `200` với đủ 10 phòng, 4 dòng bảng giá khung giờ và chỉ trả dịch vụ `Đang bán` (ẩn `DV10` đang `Ngừng bán`).                                                                           |

### Kiểm thử & Chạy Demo

- **JUnit 5 + MockMvc:** Chạy `PublicTraCuuTest` xác nhận dịch vụ `Ngừng bán` không xuất hiện trên thực đơn khách hàng.
- **Chạy Demo:** Mở trang chủ không cần đăng nhập → bấm chọn từng ô phòng trên lưới thấy bảng chi tiết bên phải đổi theo → chuyển sang Tab Bảng giá & Thực đơn → gõ tìm kiếm `"Heineken"` và thử gõ `"xyz"` để kiểm tra thông báo không có kết quả.

---

## PHẦN 7: Thuật toán Kiểm tra Phòng trống chống trùng lịch & Khách Đặt phòng Trực tuyến (`MH03`)

- **Tên chức năng:** Xây dựng dịch vụ dùng chung `KiemTraPhongTrong` (thỏa mãn ràng buộc sức chứa `RB05`, khung giờ `RB06` và chống trùng khoảng thời gian đặt phòng `RB07`) và màn hình Khách hàng đặt phòng trực tuyến `MH03` (mặc định kênh `Online`, không hỏi lại online/offline).
- **Bảng CSDL / Màn hình:** `PHIEUDATPHONG`, `PHONGHAT`, `KHACHHANG` — `MH03` (`khach-dat-phong.html`; RB05, RB06, RB07, RB12, RB18).

### Mô tả chức năng & Workflow chi tiết

Phần này xây dựng lõi kiểm tra lịch phòng dùng chung cho cả Khách hàng (`MH03`) và Nhân viên (`MH07`):

- **Công thức chống trùng khung giờ (`RB07`):** Một phòng `p` được coi là khả dụng trong ngày `D` với khung giờ `[TGB, TGK)` khi và chỉ khi:
  1. `p.TrangThai != 'Bảo trì'` và `p.SucChua >= SoNguoi` (`RB05`), `TGK > TGB` (`RB06`).
  2. Không tồn tại bất kỳ phiếu đặt nào `dp` của phòng `p` trong ngày `D` có `dp.TrangThai NOT IN ('Đã hủy', 'Đã trả phòng')` mà vi phạm điều kiện tách rời: $\neg(\text{TGK} \le \text{dp.TGB} \lor \text{dp.TGK} \le \text{TGB})$.
  3. Nếu `D == Hôm nay` và phòng đang có phiên hát trực tiếp (`PHIENPHONG` đang mở), khung giờ chọn cũng không được cắt vào khoảng `[GioVao, GioRaDuKien)` của phiên đang hát.
- **Trải nghiệm đặt phòng trực tuyến (`MH03`):** Khách đã đăng nhập chọn Loại phòng, Số người, Ngày hát, Giờ nhận – Giờ kết thúc → bấm **Tìm phòng trống** → hiển thị **lưới các ô phòng trống** để khách click chọn phòng yêu thích, xem ngay ước tính số giờ (làm tròn 15 phút) & tiền giờ dự kiến, chọn kênh nhận xác nhận (`SMS`/`Email`), ghi chú yêu cầu thêm (VD: *trang trí sinh nhật, thêm micro*) và gửi yêu cầu. Hệ thống tự động gán `KenhDat = 'Online'`, `TrangThai = 'Chờ xác nhận'`, `MaKH = currentUser.maKH` (`RB18`) mà không hỏi lại khách đặt online hay offline.

**Workflow Khách đặt phòng trực tuyến (`MH03`):**

1. Khách vào `/khach-dat-phong` (nếu chưa đăng nhập, `CustomerLayout` hiện khung nhắc đăng nhập kèm `?next=/khach-dat-phong`).
2. Khách chọn tiêu chí và bấm **Tìm phòng trống** → gọi `GET /api/dat-phong/kiem-tra-trong?loaiPhong=&soNguoi=&ngayHat=&gioBatDau=&gioKetThuc=`.
3. Nếu không còn phòng phù hợp, hiển thị cảnh báo hết phòng gợi ý đổi khung giờ hoặc loại phòng; nếu có, hiển thị lưới ô phòng trống để khách click chọn.
4. Khách bấm **Gửi yêu cầu đặt phòng** → gọi `POST /api/khach/dat-phong` → `DatPhongService` khóa kiểm tra lại `RB07` trong `@Transactional` (chống 2 người bấm đặt cùng 1 phòng tại cùng 1 giây), lưu `PHIEUDATPHONG` (`DP-xxxx`, `KenhDat = 'Online'`, `TrangThai = 'Chờ xác nhận'`) và phát `THONGBAO` sang vai trò `NHAN_VIEN`.

### Danh sách file thay đổi / tạo mới

| Loại     | Đường dẫn file                                                                  | Mô tả chi tiết chức năng từng file                                                                                                                                                                                                                                                                                                                                                                                                                                                                          |
| :-------- | :---------------------------------------------------------------------------------- | :---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/entity/PhieuDatPhong.java`               | Entity ánh xạ bảng `PHIEUDATPHONG` gồm `maPhieuDat` (`PK`: `DP-0001`..), `ngayLap`, `kenhDat` (`Online`, `Tại quầy`), `trangThai` (`Chờ xác nhận`, `Đã xác nhận`, `Đã nhận phòng`, `Đã hủy`), `ngayHat`, `gioBatDau`, `gioKetThuc`, `soNguoi`, `tienCoc` (`>= 0`, RB12), `xacNhanQua` (`SMS`/`Email`), `ghiChu`, FK `phongHat` (`MaPhong`), FK `khachHang` (`MaKH`), FK `nhanVienXacNhan` (`MaNV`, nullable khi chờ duyệt, RB21). |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/repository/PhieuDatPhongRepository.java` | Interface JPA chứa câu query kiểm tra xung đột khung giờ trong ngày (`!(gioKT <= b.gioBatDau OR b.gioKetThuc <= gioBD)`), truy vấn phiếu theo `maKH`, theo `ngayHat` sắp tăng dần `gioBatDau` và đếm phiếu `Chờ xác nhận`.                                                                                                                                                                                                                                                           |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/dto/CustomerBookingRequest.java`         | DTO khách gửi phiếu đặt gồm `maPhong` (`@NotBlank`), `soNguoi` (`@Positive`), `ngayHat` (`@NotNull`), `gioBatDau` (`@NotNull`), `gioKetThuc` (`@NotNull`), `xacNhanQua` và `ghiChu`.                                                                                                                                                                                                                                                                                               |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/service/PhongTrongService.java`          | Service lõi thực thi UC `KiemTraPhongTrong`: đánh giá trạng thái từng phòng trong 10 phòng đối với một khung giờ bất kỳ (trả về cả danh sách phòng trống lẫn lý do bận/thiếu sức chứa/bảo trì cho lưới màu của Nhân viên ở Phần 9).                                                                                                                                                                                                                                      |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/service/KhachDatPhongService.java`       | Service chạy `@Transactional` kiểm tra đầy đủ RB05, RB06, RB07, RB18; sinh mã `DP-xxxx` mặc định `KenhDat = 'Online'`, `TrangThai = 'Chờ xác nhận'` và gửi `THONGBAO` tới `NHAN_VIEN`.                                                                                                                                                                                                                                                                                                |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/controller/KhachDatPhongController.java` | REST Controller mở `GET /api/dat-phong/kiem-tra-trong` và `@RequireRoles({"KHACH_HANG"}) POST /api/khach/dat-phong`.                                                                                                                                                                                                                                                                                                                                                                                        |
| Tạo mới | `frontend/src/api/datPhongApi.js`                                                 | Module gọi API kiểm tra phòng trống và gửi yêu cầu đặt phòng trực tuyến của khách hàng.                                                                                                                                                                                                                                                                                                                                                                                                           |
| Tạo mới | `frontend/src/pages/customer/CustomerBookingPage.jsx`                             | Màn hình `MH03` chuẩn `khach-dat-phong.html`: form tìm kiếm 3 cột + lưới ô chọn phòng trống kèm khung tóm tắt tự tính thời lượng làm tròn 15 phút & tiền giờ dự kiến.                                                                                                                                                                                                                                                                                                              |
| Tạo mới | `backend/src/test/java/com/anh10/karaoke/KhachDatPhongTest.java`                  | Test `MockMvc`: `gioKetThuc <= gioBatDau` bị chặn `400` (RB06); `soNguoi = 12` đặt phòng Nhỏ sức chứa `6` bị chặn `400` (RB05); đặt trùng khung giờ `19:30-22:00` của phòng đã giữ bị chặn `400` (RB07); đặt hợp lệ tạo phiếu `Online / Chờ xác nhận` thành công.                                                                                                                                                                                               |

### Kiểm thử & Chạy Demo

- **JUnit 5 + MockMvc:** Chạy `KhachDatPhongTest` kiểm chứng toàn bộ ràng buộc RB05, RB06, RB07, RB18.
- **Chạy Demo:** Đăng nhập khách hàng `0988123456` → vào `MH03` chọn phòng `VIP`, 10 người, `19:30 → 22:00` → bấm chọn ô phòng trống → gửi yêu cầu → thấy thông báo tạo phiếu `Chờ xác nhận` và bên cửa sổ Nhân viên nhảy badge đỏ ở mục Đặt phòng.

---

## PHẦN 8: Sơ đồ Lưới Phòng hát — Nhân viên Nhận phòng sinh Mã phiên (`P05-8421`) & Quản lý Giám sát Chỉ xem (`MH06`)

- **Tên chức năng:** Theo dõi trực quan 10 phòng hát dạng lưới ô (`room-tile-grid`), máy trạng thái chuyển đổi hợp lệ giữa 4 trạng thái (`Trống`, `Đang hát`, `Đang dọn`, `Bảo trì`), tự động khởi tạo phiên phòng `PHIENPHONG` kèm mã phiên bảo mật (`P05-8421`) khi nhận khách, và tách riêng **Chế độ Giám sát Chỉ xem** khi đăng nhập bằng tài khoản Quản lý (`MH06`).
- **Bảng CSDL / Màn hình:** `PHONGHAT`, `PHIENPHONG`, `PHIEUDATPHONG` — `MH06` (`so-do-phong.html`).

### Mô tả chức năng & Workflow chi tiết

Phần này chuẩn hóa trái tim vận hành trực tiếp của quán trên `so-do-phong.html` (`MH06`):

- **Bảng `PHIENPHONG` & Mã phiên phòng (`sessionCode`):** Khi một phòng chuyển sang `Đang hát`, hệ thống tạo 1 bản ghi `PHIENPHONG` (`DangMo = true`) gắn với `MaPhong`, `MaPhieuDat` (nếu nhận khách từ lịch đặt trước `Đã xác nhận`, tự chuyển phiếu đó sang `Đã nhận phòng`) hoặc khách vãng lai, lưu `GioVao`, `GioRaDuKien`, `TienCoc` và sinh **Mã phiên phòng ngẫu nhiên 4 số** dạng `<MAPHONG>-<4_SO>` (ví dụ `P05-8421`, `VIP02-3915`). Mã này chính là chìa khóa để khách đi cùng trong phòng nhập gọi món ở `MH04` (Phần 11).
- **Máy trạng thái phòng nghiêm ngặt (UC `CapNhatTinhTrangPhong`):**
  1. **Chặn đóng phòng khi chưa thanh toán:** Nếu phòng đang `Đang hát`, Nhân viên cố chuyển trực tiếp về `Trống` / `Đang dọn` / `Bảo trì` sẽ bị từ chối `400` kèm hướng dẫn phải hoàn tất thanh toán ở `MH09` trước.
  2. **Chặn nhận khách vào phòng `Bảo trì`:** Phòng đang `Bảo trì` phải được nghiệm thu chuyển về `Trống` trước mới được mở phiên `Đang hát`.
- **Phân tách vai trò trên cùng `MH06`:**
  - Nếu là `NHAN_VIEN`: Hiển thị đầy đủ nút `Cập nhật trạng thái`, nút chuyển nhanh `🍹 Gọi dịch vụ` và `💳 Thanh toán` cho phòng đang hát.
  - Nếu là `QUAN_LY`: Chỉ có quyền `Xem` — xem được KPI 4 trạng thái, lọc phòng, bấm vào từng ô xem chi tiết phiên hát/món đã giao/lịch đặt sắp tới, nhưng **ẩn toàn bộ nút thao tác** và ở tầng API mọi lệnh `PATCH /api/so-do-phong/...` từ `QUAN_LY` đều bị chặn `403`.

**Workflow Xem sơ đồ phòng & Nhận khách mở phiên (`MH06`):**

1. Nhân viên hoặc Quản lý mở `/so-do-phong` → gọi `GET /api/so-do-phong` lấy 4 chỉ số KPI, trạng thái 10 phòng và thông tin chi tiết (`PHIENPHONG` đang mở, tổng tiền dịch vụ đã giao, số đơn chờ duyệt, các lịch đặt sắp tới).
2. Nhân viên bấm chọn phòng `P03` (`Trống`) → bấm **Cập nhật trạng thái** → chọn trạng thái mới `Đang hát` → chọn từ danh sách phiếu đặt `Đã xác nhận` của phòng `P03` (tự điền tên khách, giờ vào, tiền cọc) hoặc nhập tên khách vãng lai → gọi `PATCH /api/so-do-phong/{maPhong}/trang-thai`.
3. `SoDoPhongService` kiểm tra máy trạng thái hợp lệ, tạo `PHIENPHONG` kèm `sessionCode` duy nhất (`P03-xxxx`), đổi `PHONGHAT.TrangThai = 'Đang hát'`, cập nhật `PHIEUDATPHONG.TrangThai = 'Đã nhận phòng'` (nếu có) và ghi nhật ký.

### Danh sách file thay đổi / tạo mới

| Loại     | Đường dẫn file                                                               | Mô tả chi tiết chức năng từng file                                                                                                                                                                                                                                                                                                                                                                                              |
| :-------- | :------------------------------------------------------------------------------- | :------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/entity/PhienPhong.java`               | Entity ánh xạ bảng `PHIENPHONG` gồm `maPhienPhong` (`PK`, `IDENTITY`), FK `phongHat` (`MaPhong`), FK `phieuDatPhong` (`MaPhieuDat`, nullable cho khách vãng lai), FK `khachHang` (`MaKH`, nullable), `tenKhach`, `hangThanhVienSnapshot`, `maPhienCode` (`UNIQUE` khi đang mở, VD `P05-8421`), `gioVao`, `gioRaDuKien`, `tienCoc`, `dangMo` (`BIT`) và FK `nhanVienMo` (`MaNV`). |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/repository/PhienPhongRepository.java` | Interface JPA định nghĩa `findByPhongHat_MaPhongAndDangMoTrue(String)`, `findByMaPhienCodeIgnoreCaseAndDangMoTrue(String)` và `findByKhachHang_MaKHAndDangMoTrue(String)`.                                                                                                                                                                                                                                                  |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/dto/UpdateRoomStatusRequest.java`     | DTO cập nhật trạng thái phòng gồm `trangThaiMoi` (`@NotBlank`), `maPhieuDat` (tùy chọn), `tenKhach` và `gioVao` (bắt buộc khi chuyển sang `Đang hát`).                                                                                                                                                                                                                                                      |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/service/SoDoPhongService.java`        | Service tổng hợp dữ liệu lưới 10 phòng + chi tiết phiên hát; thực thi máy trạng thái phòng (chặn chuyển phòng `Đang hát` khi chưa thanh toán, chặn `Bảo trì -> Đang hát`), sinh `maPhienCode` `<MAPHONG>-<4_SO>` và mở `PHIENPHONG`.                                                                                                                                                           |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/controller/SoDoPhongController.java`  | Mở `@RequireRoles({"NHAN_VIEN", "QUAN_LY"}) GET /api/so-do-phong` (cả 2 vai trò được xem) và `@RequireRoles({"NHAN_VIEN"}) PATCH /api/so-do-phong/{maPhong}/trang-thai` (chỉ Nhân viên được thao tác).                                                                                                                                                                                                              |
| Sửa      | `backend/src/main/java/com/anh10/karaoke/config/DataSeeder.java`               | Seed sẵn 3 phiên đang hát cho `P05` (`P05-8421`), `VIP02` (`VIP02-3915`) và `VIP03` (`VIP03-6204`) khớp dữ liệu demo.                                                                                                                                                                                                                                                                                             |
| Tạo mới | `frontend/src/api/soDoPhongApi.js`                                             | Module gọi API lấy sơ đồ lưới phòng và cập nhật trạng thái / nhận phòng.                                                                                                                                                                                                                                                                                                                                               |
| Tạo mới | `frontend/src/pages/internal/RoomMapPage.jsx`                                  | Màn hình `MH06` chuẩn `so-do-phong.html`: 4 thẻ KPI trạng thái + Bộ lọc Loại/Trạng thái + Lưới 10 ô phòng + Panel chi tiết bên phải; tự động ẩn cụm nút thao tác và hiện hộp `👁️ Chế độ Giám sát (Chỉ xem)` khi `user.role === 'QUAN_LY'`.                                                                                                                                                |
| Tạo mới | `backend/src/test/java/com/anh10/karaoke/SoDoPhongTest.java`                   | Test `MockMvc`: chuyển `P05` đang `Đang hát` sang `Trống` bị chặn `400`; chuyển `L02` đang `Bảo trì` thẳng sang `Đang hát` bị chặn `400`; nhận khách vào `P03` sinh đúng `PHIENPHONG` có mã `P03-xxxx`; token `QUAN_LY` gọi `GET` được `200` nhưng gọi `PATCH` bị chặn `403`.                                                                                        |

### Kiểm thử & Chạy Demo

- **JUnit 5 + MockMvc:** Chạy `SoDoPhongTest` kiểm chứng máy trạng thái phòng và quyền Chỉ xem của Quản lý.
- **Chạy Demo:** Đăng nhập `nhanvien` → nhận phòng `P03` từ phiếu đặt `DP-0006` → thấy phòng đổi màu xanh dương `Đang hát` và sinh mã phiên mới; chuyển sang vai trò `Quản lý` → thấy cùng sơ đồ nhưng chỉ ở chế độ Giám sát chỉ xem.

---

## PHẦN 9: Quản lý Đặt phòng Nhân viên (Phần A) — Lập phiếu trực tiếp trên Lưới Trạng thái Phòng theo Màu (`MH07` - Tab 1)

- **Tên chức năng:** Tab 1 của màn hình `MH07` (`📝 Lập phiếu & Lưới trạng thái phòng`) dành riêng cho **Nhân viên**: hiển thị song song **Lưới 10 phòng tô màu theo trạng thái khả dụng của khung giờ đang chọn** và **Form lập phiếu đặt phòng tại quầy/điện thoại** (tự tra cứu hạng thành viên theo SĐT, bấm chọn ô phòng màu xanh trực tiếp trên lưới để xác nhận ngay).
- **Bảng CSDL / Màn hình:** `PHIEUDATPHONG`, `PHONGHAT`, `PHIENPHONG`, `KHACHHANG` — `MH07` Tab 1 (`dat-phong.html`; chỉ `NHAN_VIEN`, chặn `QUAN_LY`).

### Mô tả chức năng & Workflow chi tiết

Phần này giải quyết triệt để bài toán trực quan hóa cho Nhân viên khi tư vấn đặt phòng qua điện thoại hoặc tại quầy trên `dat-phong.html`:

- **Lưới 10 phòng theo màu thời gian thực (`booking-room-grid`):** Khi Nhân viên thay đổi bất kỳ tiêu chí nào trên form (`Ngày hát`, `Giờ bắt đầu → Giờ kết thúc`, `Loại phòng`, `Số người`), hệ thống lập tức đánh giá cả 10 phòng và hiển thị 4 nhóm màu ngữ nghĩa:
  - 🟢 **Màu xanh lá (`tile-avail` — Khả dụng):** Phòng trống trong khung giờ đó và đủ sức chứa → Nhân viên **click trực tiếp vào ô phòng** để chọn (`selected`), hệ thống tự động điền đúng phòng và loại phòng vào form bên phải!
  - 🔵 **Màu xanh dương (`tile-singing` — Đang có khách hát):** Hiển thị rõ tên khách và khoảng giờ đang hát nếu trùng với khung giờ chọn trong ngày hôm nay.
  - 🟡 **Màu vàng cam (`tile-conflict` — Trùng lịch đặt):** Hiển thị rõ trùng với mã phiếu nào và khung giờ nào (VD: `Đã đặt 18:00-20:00 • DP-0005`).
  - ⚪ **Màu xám/đỏ mờ (`tile-maint` — Bảo trì / Thiếu sức chứa):** Ghi rõ `Đang bảo trì` hoặc `Thiếu chỗ (Tối đa 6)`.
- **Tự động nhận diện Khách thành viên qua SĐT:** Khi Nhân viên gõ SĐT đủ 10 số, form tự gọi `GET /api/nhan-vien/khach-hang/tra-cuu?sdt=...`: nếu là thành viên cũ thì tự điền Họ tên và hiện thẻ `⭐ Khách thành viên TV-0345 • Hạng Vàng (Giảm 10%, 185 điểm)`.

**Workflow Nhân viên chọn phòng trên lưới màu & Lập phiếu (`MH07` Tab 1):**

1. Nhân viên mở `MH07` (Tab 1 mở mặc định với `Ngày hát = Hôm nay`, `19:30 → 22:00`, `6 khách`) → gọi `GET /api/nhan-vien/dat-phong/luoi-trang-thai?ngayHat=&gioBatDau=&gioKetThuc=&soNguoi=&loaiPhong=`.
2. Nhân viên nhìn lưới 10 phòng bên trái thấy ngay những phòng nào xanh lá khả dụng, phòng nào vàng đã có khách đặt → click chọn trực tiếp một ô phòng xanh lá (nếu click nhầm ô phòng đang bận/bảo trì, hệ thống hiện cảnh báo nêu rõ lý do không thể chọn).
3. Nhân viên nhập SĐT & Họ tên khách, nhập `Tiền đặt cọc (>= 0)`, chọn gửi xác nhận qua `SMS`/`Email` → bấm **`✅ Lập phiếu & Xác nhận ngay`** → gọi `POST /api/nhan-vien/dat-phong`.
4. `NhanVienDatPhongService` (`@Transactional`) kiểm tra lại RB05–RB07, lưu `PHIEUDATPHONG` (`KenhDat = 'Tại quầy'`, `TrangThai = 'Đã xác nhận'`, `MaNV = currentUser.maNV` thỏa RB21) → lưới màu bên trái lập tức chuyển ô phòng vừa đặt sang màu vàng `Đã đặt`!

### Danh sách file thay đổi / tạo mới

| Loại     | Đường dẫn file                                                                     | Mô tả chi tiết chức năng từng file                                                                                                                                                                                                                                                     |
| :-------- | :------------------------------------------------------------------------------------- | :------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/dto/RoomSlotStatusDto.java`                 | DTO mô tả trạng thái màu của từng phòng trên lưới đặt phòng gồm `maPhong`, `tenPhong`, `loaiPhong`, `sucChua`, `giaTheoGio`, `khaDung` (boolean), `maMau` (`AVAIL`, `SINGING`, `CONFLICT`, `MAINT`), `nhanTrangThai` và `lyDoChiTiet`.             |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/dto/StaffBookingCreateRequest.java`         | DTO Nhân viên lập phiếu đặt phòng gồm `maPhong` (`@NotBlank`), `ngayHat`, `gioBatDau`, `gioKetThuc`, `soNguoi` (`@Positive`), `soDienThoai` (`@NotBlank`), `hoTenKhach` (`@NotBlank`), `tienCoc` (`@PositiveOrZero`, RB12), `xacNhanQua` và `ghiChu`. |
| Sửa      | `backend/src/main/java/com/anh10/karaoke/service/PhongTrongService.java`             | Bổ sung `danhGiaLuoi10Phong(ngayHat, gioBD, gioKT, soNguoi, loaiFilter)` trả về danh sách đủ 10 `RoomSlotStatusDto` để tô màu lưới phòng theo thời gian thực.                                                                                                             |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/service/NhanVienDatPhongService.java`       | Service dành riêng cho Nhân viên: tra cứu nhanh khách thành viên theo SĐT; lập phiếu đặt phòng trực tiếp ở trạng thái `Đã xác nhận` gắn `MaNV` người lập (RB21) và ghi `NHATKY`.                                                                           |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/controller/NhanVienDatPhongController.java` | REST Controller gắn `@RequireRoles({"NHAN_VIEN"})` (chặn `QUAN_LY` `403`), mở `GET /api/nhan-vien/dat-phong/luoi-trang-thai`, `GET /api/nhan-vien/khach-hang/tra-cuu` và `POST /api/nhan-vien/dat-phong`.                                                                    |
| Tạo mới | `frontend/src/components/booking/InteractiveRoomSlotGrid.jsx`                        | Component lưới 10 ô phòng tô màu ngữ nghĩa (`tile-avail`, `tile-singing`, `tile-conflict`, `tile-maint`), thanh chú giải 4 màu và xử lý click chọn phòng đồng bộ 2 chiều với form lập phiếu.                                                                  |
| Tạo mới | `frontend/src/pages/internal/StaffBookingPage.jsx`                                   | Màn hình `MH07` với thanh 3 Tab `.page-tabs`; hiện thực Tab 1 (`📝 Lập phiếu & Lưới trạng thái phòng`) gồm lưới màu bên trái và biểu mẫu lập phiếu bên phải.                                                                                                  |
| Tạo mới | `backend/src/test/java/com/anh10/karaoke/StaffBookingGridTest.java`                  | Test `MockMvc`: API `luoi-trang-thai` trả đúng 10 phòng với `L02` mang mã `MAINT`, phòng trùng giờ mang mã `CONFLICT`; Nhân viên lập phiếu với `tienCoc < 0` bị chặn `400` (RB12); Quản lý gọi API đặt phòng bị chặn `403`.                         |

### Kiểm thử & Chạy Demo

- **JUnit 5 + MockMvc:** Chạy `StaffBookingGridTest` xác minh lưới 10 phòng trả đúng trạng thái màu và chặn Quản lý `403`.
- **Chạy Demo:** Đăng nhập `nhanvien` → mở `MH07` Tab 1 → đổi số người từ `6` lên `15` thấy các phòng Nhỏ/Thường chuyển sang cảnh báo `Thiếu chỗ` ngay → bấm vào ô `L01` màu xanh → nhập SĐT `0988123456` tự hiện Hạng Vàng → bấm **Lập phiếu & Xác nhận ngay** thấy ô `L01` đổi sang màu vàng `Đã đặt`.

---

## PHẦN 10: Quản lý Đặt phòng Nhân viên (Phần B) — Duyệt Phiếu Online, Lịch Đặt theo Ngày/Giờ mặc định `Today` & Scheduler Giữ phòng (`MH07` - Tab 2 & 3)

- **Tên chức năng:** Hoàn thiện Tab 2 (`⏳ Yêu cầu chờ xác nhận`) và Tab 3 (`📅 Tất cả phiếu đặt theo Ngày & Giờ` — mặc định lọc ngày hôm nay `Today`, sắp xếp tăng dần theo khung giờ) trên màn hình `MH07`, kết hợp `BookingHoldExpiryScheduler` tự động giải phóng phòng khi khách trễ quá `TS02` (15 phút).
- **Bảng CSDL / Màn hình:** `PHIEUDATPHONG`, `THONGBAO`, `NHATKY`, `THAMSO` — `MH07` Tab 2 & Tab 3 (`dat-phong.html`).

### Mô tả chức năng & Workflow chi tiết

Phần này khép kín toàn bộ quy trình điều phối lịch đặt phòng của Nhân viên:

- **Tab 2 — Duyệt yêu cầu đặt phòng trực tuyến (`Chờ xác nhận`):** Hiển thị danh sách phiếu khách gửi từ Cổng Khách hàng kèm cột **Kiểm tra tình trạng phòng tự động** (`✓ Phòng VIP01 trống ca này` hoặc cảnh báo `Trùng phiếu ...`). Khi Nhân viên bấm **Xác nhận**, hệ thống kiểm tra lần cuối không trùng lịch (`RB07`), gán `MaNV` (`RB21`), đổi sang `Đã xác nhận` và gửi thông báo cho Khách; khi bấm **Hủy**, giải phóng ngay khung giờ phòng và báo cho Khách.
- **Tab 3 — Lịch tất cả phiếu đặt theo Ngày & Khung giờ (Mặc định `Today`):**
  - Khi mở trang, bộ lọc ngày mặc định là **Hôm nay (`LocalDate.now()`)**, kèm 3 nút chọn nhanh: **`Hôm nay`**, **`Ngày mai`**, **`Tất cả`**, kết hợp lọc theo **Loại phòng** và **Trạng thái phiếu**.
  - Kết quả luôn sắp xếp theo **`NgayHat` tăng dần → `GioBatDau` tăng dần** (`08:00 → 23:00`), đưa cột **`⏰ Khung giờ (18:00 – 20:00)`** lên đầu tiên để Nhân viên theo dõi timeline đón khách trong ngày trực quan nhất.
- **Tự động giải phóng phiếu trễ hạn giữ phòng (`BookingHoldExpiryScheduler`):** Chạy mỗi 1 phút, quét các phiếu `Đã xác nhận` trong ngày hôm nay đã quá `GioBatDau + TS02 phút` (15 phút) mà vẫn chưa chuyển sang `Đã nhận phòng` → tự động chuyển sang `Đã hủy` (ghi chú *"Hệ thống tự động hủy do quá thời gian giữ phòng 15 phút"*), ghi `NHATKY` và gửi `THONGBAO` để giải phóng phòng cho khách khác.

**Workflow Duyệt phiếu, Tra lịch `Today` & Tự động giải phóng phòng:**

1. Nhân viên chuyển sang **Tab 2 (`⏳ Yêu cầu chờ xác nhận`)** → xem phiếu `DP-0010` của khách online → bấm **✓ Xác nhận** → gọi `PATCH /api/nhan-vien/dat-phong/{maPhieu}/xac-nhan` → số badge chờ trên Tab 2 và trên Sidebar giảm ngay đi 1.
2. Nhân viên chuyển sang **Tab 3 (`📅 Tất cả phiếu đặt theo Ngày & Giờ`)** → bảng tự động nạp danh sách các ca đặt của ngày **Hôm nay** theo thứ tự giờ từ chiều đến tối (`15:00` → `18:00` → `18:30` → `19:00` → `19:30` → `20:00`); bấm thử nút `Ngày mai` hoặc `Tất cả` để lọc linh hoạt.
3. Ở nền Backend, `BookingHoldExpiryScheduler` tự động thu hồi các phiếu quá giờ giữ phòng `TS02`, đảm bảo không bị "treo phòng ảo".

### Danh sách file thay đổi / tạo mới

| Loại     | Đường dẫn file                                                                     | Mô tả chi tiết chức năng từng file                                                                                                                                                                                                                                                                                                              |
| :-------- | :------------------------------------------------------------------------------------- | :---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Sửa      | `backend/src/main/java/com/anh10/karaoke/service/NhanVienDatPhongService.java`       | Bổ sung `layDanhSachChoXacNhan()` (kèm cờ kiểm tra xung đột ca trực tiếp), `xacNhanPhieuOnline(maPhieu, nv)` (kiểm tra RB07, gán `maNV` theo RB21, gửi `THONGBAO` cho khách), `huyPhieuDat(maPhieu, nv, lyDo)` và `traCuuLichDatTheoNgayGio(ngayHat, loaiPhong, trangThai)` sắp xếp chuẩn `ngayHat ASC, gioBatDau ASC`. |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/scheduler/BookingHoldExpiryScheduler.java`  | Component `@Scheduled(fixedRate = 60000)` đọc tham số `TS02` (15 phút) từ `ThamSoService`, tự động hủy các phiếu `Đã xác nhận` đã quá `gioBatDau + TS02` chưa nhận phòng, ghi `NHATKY` và thông báo cho khách + nhân viên.                                                                                     |
| Sửa      | `backend/src/main/java/com/anh10/karaoke/KaraokeApplication.java`                    | Bật `@EnableScheduling` để kích hoạt các tiến trình tự động nền của hệ thống.                                                                                                                                                                                                                                                        |
| Sửa      | `backend/src/main/java/com/anh10/karaoke/controller/NhanVienDatPhongController.java` | Bổ sung `GET /api/nhan-vien/dat-phong/cho-xac-nhan`, `GET /api/nhan-vien/dat-phong/lich-dat`, `PATCH /api/nhan-vien/dat-phong/{maPhieu}/xac-nhan` và `PATCH /api/nhan-vien/dat-phong/{maPhieu}/huy`.                                                                                                                                        |
| Sửa      | `frontend/src/pages/internal/StaffBookingPage.jsx`                                   | Hoàn thiện Tab 2 (bảng duyệt yêu cầu online kèm badge kiểm tra phòng trống ca đó) và Tab 3 (bộ lọc ngày mặc định `Today` + nút nhanh `Hôm nay` / `Ngày mai` / `Tất cả` + bảng timeline sắp theo khung giờ).                                                                                                        |
| Tạo mới | `backend/src/test/java/com/anh10/karaoke/BookingApprovalAndScheduleTest.java`        | Test `MockMvc`: duyệt phiếu online gán đúng `maNV` (RB21); truy vấn lịch mặc định `Today` trả các phiếu sắp tăng dần theo `gioBatDau`; test `BookingHoldExpiryScheduler` tự hủy phiếu trễ quá 15 phút.                                                                                                                |

### Kiểm thử & Chạy Demo

- **JUnit 5 + MockMvc:** Chạy `BookingApprovalAndScheduleTest` kiểm tra thứ tự sắp xếp giờ và Scheduler giải phóng phòng.
- **Chạy Demo:** Trên `MH07`, bấm qua Tab 2 duyệt phiếu `DP-0010` → bấm qua Tab 3 thấy phiếu `DP-0010` nằm đúng vị trí `19:30 – 22:00` trong lịch **Hôm nay** → bấm nút `Ngày mai` và `Tất cả` để kiểm tra bộ lọc ngày.

---

## PHẦN 11: Cổng Khóa Mã Phiên Phòng (`PHIENPHONG`) & Khách Gọi Dịch vụ Trực tiếp tại Phòng đang hát (`MH04`)

- **Tên chức năng:** Cơ chế bảo mật chống gọi nhầm/phá rối hóa đơn phòng khác (`RB20`): chỉ cho phép khách gọi dịch vụ trên web khi tài khoản là **Chủ phòng đang hát** hoặc nhập đúng **Mã phiên phòng đang mở (`P05-8421`)**; kiểm tra tồn kho trước khi gửi yêu cầu phục vụ (`MH04`).
- **Bảng CSDL / Màn hình:** `PHIENPHONG`, `PHIEUGOIDICHVU`, `CHITIETGOIDICHVU`, `DICHVU` — `MH04` (`khach-goi-dich-vu.html`; RB10, RB11, RB20).

### Mô tả chức năng & Workflow chi tiết

Phần này hiện thực hóa chính xác cơ chế khóa phiên phòng thông minh trên `khach-goi-dich-vu.html` (`MH04`):

- **3 tầng kiểm tra quyền gọi món tại phòng (`resolveAuthorizedRoom`):**
  1. *Tầng 1 (Chủ phòng đang hát):* Nếu `currentUser.maKH` trùng với `PHIENPHONG.MaKH` của một (hoặc nhiều) phòng đang `Đang hát` (`DangMo = true`) → mở khóa ngay không cần nhập mã; nếu khách thuê nhiều phòng cùng lúc thì chỉ hiển thị dropdown gồm đúng các phòng của chính khách đó.
  2. *Tầng 2 (Bạn đi cùng nhập Mã phiên phòng):* Nếu tài khoản khách không đứng tên phòng nào đang hát → hiển thị màn hình cổng khóa **`🔒 Xác thực phòng đang hát để gọi dịch vụ`**, yêu cầu nhập **Mã phiên phòng** (VD: `P05-8421` in trên bàn hoặc xem từ máy chủ phòng). Khi nhập đúng mã của một phiên `DangMo = true`, hệ thống cấp quyền gọi món gắn chặt với đúng phòng đó (và tự thu hồi ngay khi phòng đó thanh toán xong!).
  3. *Tầng 3 (Chưa có phòng hát):* Chặn hoàn toàn việc xem giỏ gọi món hoặc chọn phòng bất kỳ trên web; gợi ý nút `📅 Đặt phòng ngay`.
- **Kiểm tra tồn kho tức thời (`KiemTraTonKho` — RB10, RB11):** Chỉ hiển thị món `Đang bán`; kiểm tra `0 < SoLuong <= SoLuongTon`; tự động lưu phiếu ở `KenhGoi = 'Online'`, `TrangThai = 'Chờ xác nhận'` (chưa trừ kho cho tới khi Nhân viên xác nhận giao ở Phần 13 để tránh kẹt tồn kho ảo nếu khách đặt nhầm).

**Workflow Khách xác thực phiên phòng & Gọi món (`MH04`):**

1. Khách đã đăng nhập mở `/khach-goi-dich-vu` → Frontend gọi `GET /api/khach/goi-dich-vu/phien-hien-tai?maPhienCode=...`.
2. Nếu khách là Mai Giang Đông Gun (`0988123456`, chủ phòng `P05` đang hát), API trả thẳng thông tin phòng `P05` kèm badge `Chủ phòng đang hát` và `Mã phiên: P05-8421`. Nếu là bạn đi cùng, khách nhập `P05-8421` → gọi `POST /api/khach/goi-dich-vu/tham-gia-phien` → mở khóa vào đúng phòng `P05`.
3. Khách lọc nhóm món (`Đồ ăn` / `Thức uống` / `Trái cây`), chọn món và chỉnh số lượng trong giỏ → bấm **`🍹 Gửi yêu cầu phục vụ`** → gọi `POST /api/khach/goi-dich-vu`.
4. `KhachGoiDichVuService` xác thực lại phiên phòng vẫn còn đang mở (`RB20`), đối chiếu `SoLuong <= SoLuongTon` (`RB11`), tạo `PHIEUGOIDICHVU` (`DV-xxxx`, `KenhGoi = 'Online'`, `TrangThai = 'Chờ xác nhận'`) + `CHITIETGOIDICHVU` và phát `THONGBAO` sang `NHAN_VIEN`.

### Danh sách file thay đổi / tạo mới

| Loại     | Đường dẫn file                                                                   | Mô tả chi tiết chức năng từng file                                                                                                                                                                                                                                                                                                                                                                               |
| :-------- | :----------------------------------------------------------------------------------- | :--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/entity/PhieuGoiDichVu.java`               | Entity ánh xạ bảng `PHIEUGOIDICHVU` gồm `maPhieuGoi` (`PK`: `DV-0001`..), `kenhGoi` (`Online`, `Tại phòng`), `thoiGianGoi`, `trangThai` (`Chờ xác nhận`, `Đã giao`, `Đã thanh toán`, `Đã hủy`), `nguoiGhi`, `ghiChu`, FK `phongHat` (`MaPhong`), FK `phienPhong` (`MaPhienPhong`), FK `khachHang` (`MaKH`) và FK `nhanVienXacNhan` (`MaNV`, nullable). |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/entity/ChiTietGoiDichVu.java`             | Entity ánh xạ bảng `CHITIETGOIDICHVU` gồm `maChiTietGoi` (`PK`, `IDENTITY`), FK `phieuGoiDichVu`, FK `dichVu`, `soLuong` (`> 0`, RB10), `donGia` và `thanhTien`.                                                                                                                                                                                                                              |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/repository/PhieuGoiDichVuRepository.java` | Truy vấn các phiếu dịch vụ theo `maPhong`, theo `maPhienPhong`, theo `maKH` và danh sách đơn `Chờ xác nhận` sắp theo `thoiGianGoi DESC`.                                                                                                                                                                                                                                                        |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/dto/CustomerServiceOrderRequest.java`     | DTO gửi đơn gọi món từ khách gồm `maPhong` (`@NotBlank`), `maPhienCode` (bắt buộc nếu không phải chủ phòng) và danh sách `items` (`maDichVu`, `soLuong > 0`).                                                                                                                                                                                                                             |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/service/TonKhoValidatorService.java`      | Service dùng chung thực thi UC `KiemTraTonKho`: kiểm tra mặt hàng đang mở bán và `soLuong <= soLuongTon` (RB11), trả danh sách lỗi chi tiết từng món thiếu tồn.                                                                                                                                                                                                                                   |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/service/KhachGoiDichVuService.java`       | Xác thực quyền gọi món theo Chủ phòng hoặc `maPhienCode` hợp lệ đang `Đang hát` (RB20), gọi `TonKhoValidatorService`, tạo `PHIEUGOIDICHVU` (`Online`, `Chờ xác nhận`) và gửi `THONGBAO` tới `NHAN_VIEN`.                                                                                                                                                                          |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/controller/KhachGoiDichVuController.java` | Gắn `@RequireRoles({"KHACH_HANG"})`, mở `GET /api/khach/goi-dich-vu/phien-hien-tai`, `POST /api/khach/goi-dich-vu/tham-gia-phien` và `POST /api/khach/goi-dich-vu`.                                                                                                                                                                                                                                         |
| Tạo mới | `frontend/src/pages/customer/CustomerOrderPage.jsx`                                | Màn hình `MH04` chuẩn `khach-goi-dich-vu.html`: Thẻ cổng khóa `🔒 Nhập mã phiên phòng` khi chưa có phòng đang hát + Không gian chọn món & giỏ hàng gắn chặt phòng đã xác thực (hỗ trợ nút `Đổi mã phiên phòng` cho khách đi cùng).                                                                                                                                       |
| Tạo mới | `backend/src/test/java/com/anh10/karaoke/CustomerSessionOrderTest.java`            | Test `MockMvc`: khách không có phòng đang hát gọi món không có mã phiên bị chặn `403` (RB20); nhập sai mã phiên hoặc mã của phòng đã thanh toán bị chặn `400`; nhập đúng `P05-8421` nhưng gọi quá số lượng tồn bị chặn `400` (RB11); gọi hợp lệ sinh đơn `Chờ xác nhận`.                                                                                     |

### Kiểm thử & Chạy Demo

- **JUnit 5 + MockMvc:** Chạy `CustomerSessionOrderTest` kiểm tra trọn vẹn cổng khóa phiên phòng RB20 và kiểm tồn RB11.
- **Chạy Demo:** (1) Đăng nhập khách `0934555666` (chưa có phòng đang hát) mở `MH04` → thấy bị khóa yêu cầu nhập Mã phiên → nhập `P05-8421` → vào được phòng `P05`, gọi 2 Nước suối + 1 Khoai tây chiên thành công; (2) Đăng nhập chủ phòng `0988123456` mở `MH04` → vào thẳng phòng `P05` không cần nhập mã.

---

## PHẦN 12: Trang Phiếu của tôi — Theo dõi Mã phiên phòng, Hạng/Điểm Thành viên & Hủy phiếu Chờ xác nhận (`MH05`)

- **Tên chức năng:** Trang cá nhân của Khách hàng `MH05` hiển thị 3 thẻ KPI thành viên (Hạng thành viên kèm % ưu đãi, Điểm tích lũy hiện có, Tổng số phiếu đặt), Banner nổi bật hiển thị **Mã phiên phòng đang hát** để chia sẻ cho bạn đi cùng, bảng lịch sử đặt phòng (cho phép tự hủy khi còn `Chờ xác nhận`) và bảng theo dõi trạng thái các đơn dịch vụ đã gọi.
- **Bảng CSDL / Màn hình:** `KHACHHANG`, `HANGTHANHVIEN`, `PHIENPHONG`, `PHIEUDATPHONG`, `PHIEUGOIDICHVU` — `MH05` (`khach-lich-su.html`).

### Mô tả chức năng & Workflow chi tiết

Phần này hoàn thiện vòng khép kín trải nghiệm tự phục vụ trên Cổng Khách hàng (`khach-lich-su.html`):

- **Chia sẻ Mã phiên phòng minh bạch:** Nếu tài khoản khách đang đứng tên phòng `Đang hát`, đầu trang hiển thị Banner nổi bật `🎤 Phòng của bạn đang hát: P05 — Phòng 05 • Mã phiên phòng cho bạn đi cùng gọi món: P05-8421` kèm nút mở nhanh sang `MH04`.
- **Quy tắc khách tự hủy yêu cầu đặt phòng:** Khách hàng chỉ được bấm **Hủy yêu cầu** đối với phiếu của chính mình (`b.MaKH == currentUser.maKH`) và khi trạng thái còn đang `Chờ xác nhận` (khi Nhân viên đã xác nhận giữ phòng hoặc đã nhận phòng thì ẩn nút tự hủy để khách liên hệ quầy).

**Workflow Khách xem lịch sử & Hủy phiếu chờ duyệt (`MH05`):**

1. Khách vào `/khach-lich-su` → gọi `GET /api/khach/ho-so-giao-dich` nhận đồng thời thông tin hạng/điểm mới nhất, danh sách phiên phòng đang mở của khách, danh sách `PHIEUDATPHONG` và danh sách `PHIEUGOIDICHVU` (kèm trạng thái Polling 4 giây khi Nhân viên vừa duyệt phòng hoặc vừa giao món lên phòng!).
2. Khách bấm **Hủy yêu cầu** trên một phiếu đang `Chờ xác nhận` → gọi `PATCH /api/khach/dat-phong/{maPhieu}/huy` → đổi trạng thái sang `Đã hủy` và cập nhật lại số đếm bên Nhân viên.

### Danh sách file thay đổi / tạo mới

| Loại     | Đường dẫn file                                                                  | Mô tả chi tiết chức năng từng file                                                                                                                                                                                                  |
| :-------- | :---------------------------------------------------------------------------------- | :---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/dto/CustomerDashboardResponse.java`      | DTO tổng hợp cho `MH05` gồm thông tin thành viên (`maKH`, `tenHang`, `phanTramUuDai`, `diemTichLuy`), `phienDangHatList` (kèm `maPhienCode`), `lichSuDatPhong` và `lichSuGoiDichVu`.                            |
| Sửa      | `backend/src/main/java/com/anh10/karaoke/service/KhachDatPhongService.java`       | Bổ sung `layHoSoGiaoDichKhach(maKH)` và `khachTuHuyPhieuCho(maPhieu, maKH)` (kiểm tra chính chủ và chỉ cho hủy khi `trangThai == 'Chờ xác nhận'`).                                                                       |
| Sửa      | `backend/src/main/java/com/anh10/karaoke/controller/KhachDatPhongController.java` | Bổ sung `@RequireRoles({"KHACH_HANG"}) GET /api/khach/ho-so-giao-dich` và `PATCH /api/khach/dat-phong/{maPhieu}/huy`.                                                                                                               |
| Tạo mới | `frontend/src/pages/customer/CustomerHistoryPage.jsx`                             | Màn hình `MH05` chuẩn `khach-lich-su.html`: 3 thẻ KPI Hạng/Điểm/Số phiếu + Banner hiển thị `Mã phiên phòng` đang hát + Bảng lịch sử đặt phòng (nút Hủy yêu cầu) + Bảng đơn dịch vụ đã gọi.        |
| Tạo mới | `backend/src/test/java/com/anh10/karaoke/CustomerHistoryTest.java`                | Test `MockMvc`: khách xem đúng dữ liệu của mình (không lẫn phiếu khách khác); hủy phiếu `Chờ xác nhận` thành công; cố hủy phiếu `Đã nhận phòng` hoặc phiếu của khách khác bị chặn `400`/`403`. |

### Kiểm thử & Chạy Demo

- **JUnit 5 + MockMvc:** Chạy `CustomerHistoryTest`.
- **Chạy Demo:** Đăng nhập khách `0988123456` → vào `MH05` thấy Hạng Vàng (ưu đãi 10%), 185 điểm, Banner hiện rõ mã phiên `P05-8421`, trạng thái các đơn món vừa gọi chuyển từ `Chờ xác nhận` sang `Đã giao lên phòng` ngay khi Nhân viên duyệt ở Phần 13.

---

## PHẦN 13: Nhân viên Duyệt Đơn món tại Phòng, Kiểm tra Cảnh báo Tồn kho (`TS10`) & Ghi Phiếu Trực tiếp (`MH08`)

- **Tên chức năng:** Màn hình vận hành dịch vụ `MH08` dành riêng cho **Nhân viên** (chặn Quản lý): duyệt hoặc từ chối các đơn món khách gọi từ phòng đang hát, hiển thị thực đơn kèm badge cảnh báo tồn kho theo ngưỡng động `TS10` (`Hết hàng (0)`, `Sắp hết (≤ 5)`), kiểm tra tồn kho và ghi phiếu gọi dịch vụ trực tiếp trừ kho tức thời (`MH08`).
- **Bảng CSDL / Màn hình:** `PHIEUGOIDICHVU`, `CHITIETGOIDICHVU`, `DICHVU`, `PHIENPHONG` — `MH08` (`goi-dich-vu.html`; chỉ `NHAN_VIEN`, RB09, RB10, RB11).

### Mô tả chức năng & Workflow chi tiết

Phần này đảm bảo tồn kho dịch vụ luôn chính xác tuyệt đối đến từng lon nước, đĩa trái cây trên `goi-dich-vu.html`:

- **Khóa trừ kho an toàn (`PESSIMISTIC_WRITE`):**
  - Khi Nhân viên bấm **`✓ Xác nhận & Giao`** trên một đơn khách gọi online (`Chờ xác nhận`), Backend khóa các dòng `DICHVU` liên quan, kiểm tra lại toàn bộ các món trong đơn đều thỏa `SoLuong <= SoLuongTon` (`RB11`). Nếu mặt hàng vừa hết do phòng khác gọi trước đó 1 giây, hệ thống báo đỏ chi tiết tên món thiếu (`cần X, còn Y`) để Nhân viên báo khách đổi món hoặc từ chối đơn. Nếu đủ tồn, hệ thống **trừ ngay `DICHVU.SoLuongTon`**, gán `MaNV = currentUser.maNV` và chuyển đơn sang `Đã giao` (tự động tính vào hóa đơn tạm tính của phòng!).
- **Ghi phiếu trực tiếp tại quầy/bộ đàm:** Nhân viên chọn một phòng đang `Đang hát`, thêm các món từ bảng Thực đơn bên trái vào giỏ bên phải, có thể bấm **`🔍 Kiểm tra tồn kho`** (tô đỏ dòng vượt tồn `row-error`) trước khi bấm **`✅ Xác nhận giao & Cộng hóa đơn`** (tạo thẳng đơn ở trạng thái `Đã giao` và trừ tồn kho ngay).

**Workflow Nhân viên duyệt đơn & ghi phiếu dịch vụ (`MH08`):**

1. Nhân viên mở `/goi-dich-vu` (hoặc chuyển tới từ nút `🍹 Gọi dịch vụ` trên Sơ đồ phòng `?room=P05`) → gọi `GET /api/nhan-vien/goi-dich-vu/tong-quan` nhận danh sách đơn `Chờ xác nhận`, thực đơn kèm tồn kho thực tế (đối chiếu ngưỡng `TS10 = 5`), danh sách phòng `Đang hát` và lịch sử phiếu gọi món.
2. Nhân viên bấm **`✓ Xác nhận & Giao`** trên đơn `DV-0008` của phòng `P05` → `PATCH /api/nhan-vien/goi-dich-vu/{maPhieu}/xac-nhan` → trừ kho `DV04` (-4), `DV08` (-1), gửi `THONGBAO` về cho khách phòng `P05`.
3. Khi khách gọi trực tiếp qua nhân viên phục vụ, Nhân viên chọn phòng, thêm món vào giỏ, bấm **`✅ Xác nhận giao & Cộng hóa đơn`** → `POST /api/nhan-vien/goi-dich-vu` → trừ tồn kho và cập nhật bảng lịch sử ngay lập tức.

### Danh sách file thay đổi / tạo mới

| Loại     | Đường dẫn file                                                                   | Mô tả chi tiết chức năng từng file                                                                                                                                                                                                                                                                                        |
| :-------- | :----------------------------------------------------------------------------------- | :------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/dto/StaffServiceOrderRequest.java`        | DTO Nhân viên lập phiếu gọi món trực tiếp cho phòng đang hát gồm `maPhong` (`@NotBlank`) và danh sách `items` (`maDichVu`, `soLuong > 0`).                                                                                                                                                              |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/service/NhanVienDichVuService.java`       | Service chạy `@Transactional` dùng khóa bi quan khi trừ tồn kho: `xacNhanDonOnline(maPhieu, nv)` kiểm tra RB11, trừ `soLuongTon`, chuyển `Đã giao`; `tuChoiDonOnline(maPhieu, nv)`; `lapPhieuTrucTiep(req, nv)` kiểm tra phòng phải đang `Đang hát`, kiểm tồn, trừ kho và lưu `Đã giao`. |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/controller/NhanVienDichVuController.java` | Gắn `@RequireRoles({"NHAN_VIEN"})` (chặn `QUAN_LY` `403`), mở `GET /api/nhan-vien/goi-dich-vu/tong-quan`, `POST /api/nhan-vien/goi-dich-vu/kiem-tra-ton`, `POST /api/nhan-vien/goi-dich-vu`, `PATCH /api/nhan-vien/goi-dich-vu/{maPhieu}/xac-nhan` và `PATCH /api/nhan-vien/goi-dich-vu/{maPhieu}/tu-choi`. |
| Sửa      | `backend/src/main/java/com/anh10/karaoke/config/DataSeeder.java`                   | Seed đủ 8 phiếu gọi dịch vụ mẫu (`DV-0001`..`DV-0008`, trong đó `DV-0007` và `DV-0008` ở trạng thái `Chờ xác nhận`) giống hệt `store.js`.                                                                                                                                                         |
| Tạo mới | `frontend/src/pages/internal/StaffServiceOrderPage.jsx`                            | Màn hình `MH08` chuẩn `goi-dich-vu.html`: Khối đơn chờ xác nhận trên cùng + Split 2 cột (Thực đơn kèm badge `Hết hàng` / `Sắp hết` theo `TS10` & Giỏ ghi nhận món cho phòng đang hát có tô đỏ dòng vượt tồn) + Bảng lịch sử phiếu theo phòng.                                  |
| Tạo mới | `backend/src/test/java/com/anh10/karaoke/StaffServiceOrderTest.java`               | Test `MockMvc`: duyệt đơn `DV-0008` trừ đúng số lượng tồn trong bảng `DICHVU`; gọi món `DV09` (`tonKho = 0`) bị chặn `400` (RB11); lập phiếu cho phòng đang `Trống` bị chặn `400`; Quản lý truy cập API bị chặn `403`.                                                             |

### Kiểm thử & Chạy Demo

- **JUnit 5 + MockMvc:** Chạy `StaffServiceOrderTest` xác minh trừ kho chính xác và không bao giờ âm kho (RB09, RB11).
- **Chạy Demo:** Đăng nhập `nhanvien` → vào `MH08` → thử thêm 5 gói `Khô bò vắt chanh` (tồn kho chỉ còn `3`) và bấm **Kiểm tra tồn kho** thấy dòng món tô đỏ báo lỗi ngay → giảm xuống `2` bấm xác nhận giao thành công, tồn kho giảm còn `1`; duyệt tiếp đơn chờ `DV-0008`.

---

## PHẦN 14: Động cơ Tính tiền Giờ hát (Làm tròn `TS01`=15p, Khung giờ, Ưu đãi Hạng & Khuyến mãi, Trừ Cọc) & Xem trước Hóa đơn (`MH09` - Tính tiền)

- **Tên chức năng:** Xây dựng `BillingCalculationService` tính toán chính xác đến từng đồng mọi khoản mục trên hóa đơn theo đúng công thức Biểu mẫu 1.3 và ràng buộc `RB14`, cùng giao diện cấu hình & xem trước Hóa đơn trực tiếp trên `MH09` dành riêng cho **Nhân viên**.
- **Bảng CSDL / Màn hình:** `PHIENPHONG`, `PHONGHAT`, `KHUNGGIO`, `UUDAI`, `HANGTHANHVIEN`, `PHIEUGOIDICHVU`, `THAMSO` — `MH09` (`thanh-toan.html` phần tính tiền; chỉ `NHAN_VIEN`, RB14).

### Mô tả chức năng & Workflow chi tiết

Phần này tách riêng toàn bộ logic tính tiền thành một động cơ chuẩn hóa ở Backend để cả màn hình Xem trước hóa đơn (`MH09`), màn hình Khiếu nại (`MH10`) và bước Chốt xuất hóa đơn (Phần 16) dùng chung 1 nguồn tính toán duy nhất:

- **Công thức làm tròn thời lượng theo `TS01` (15 phút):**

  - Đổi `GioVao` và `GioRa` ra phút (nếu hát qua 00:00 đêm thì cộng `24 * 60` phút): $\Delta = \text{PhutRa} - \text{PhutVao}$.
  - Số bước làm tròn: $\text{SoBuoc} = \lceil \Delta / \text{TS01} \rceil$, suy ra $\text{SoGioTinhTien} = \frac{\text{SoBuoc} \times \text{TS01}}{60}$ (ví dụ hát 1 giờ 25 phút với `TS01=15` → làm tròn lên 1 giờ 30 phút = `1.5` giờ).
- **Công thức tổng hợp 4 khoản mục (`RB14`):**

  1. $\text{DonGiaGioApDung} = \text{round}(\text{GiaTheoGio} \times \text{HeSoKhungGio})$.
  2. $\text{TienGioHat} = \text{round}(\text{SoGioTinhTien} \times \text{DonGiaGioApDung})$.
  3. $\text{TienDichVu} = \sum (\text{SoLuong} \times \text{DonGia})$ của toàn bộ các phiếu dịch vụ `Đã giao` thuộc phiên phòng hiện tại.
  4. $\text{TamTinh} = \text{TienGioHat} + \text{TienDichVu}$.
  5. $\text{TienUuDai} = \text{GiamThanhVien}(\text{HangTV}) + \text{GiamKhuyenMai}(\text{MaUuDai})$ (đọc % giảm hạng Bạc/Vàng từ `TS05`/`TS06` và kiểm tra hiệu lực ngày khuyến mãi `RB15`).
  6. $\text{TongThanhToan} = \max(0, \text{TamTinh} - \text{TienUuDai} - \text{TienCoc})$; điểm tích lũy dự kiến: $\lfloor \text{TongThanhToan} / \text{TS07} \rfloor$ (`10.000đ = 1 điểm`).

  - *Kiểm chứng khớp 100% Biểu mẫu 1.3 trong báo cáo Word:* Phòng `P05` (`150.000đ/h`), khách Hạng Vàng (`10%`), hát `18:30 → 21:00` (`2.5h` → `375.000đ`) + Dịch vụ `DV-0004` (`125.000đ`) = Tạm tính `500.000đ` - Vàng `50.000đ` - Cọc `150.000đ` = **`300.000 đ`** (`+30 điểm`)!

**Workflow Nhân viên xem trước & đối chiếu hóa đơn (`MH09`):**

1. Nhân viên mở `/thanh-toan` (chỉ tài khoản `NHAN_VIEN` mới vào được; `QUAN_LY` bị chặn `403` theo nguyên tắc Quản lý không trực tiếp lập hóa đơn).
2. Khi Nhân viên chọn phòng đang hát (VD `P05`), thay đổi `Giờ ra`, chọn `Khung giờ / Loại ngày` hoặc chọn `Khuyến mãi áp dụng` → Frontend gọi `POST /api/nhan-vien/thanh-toan/tam-tinh`.
3. Cột phải `Xem trước hóa đơn thanh toán` render tờ hóa đơn chuẩn Biểu mẫu 1.3 theo thời gian thực để Nhân viên in nháp / đối chiếu với khách trước khi thu tiền.

### Danh sách file thay đổi / tạo mới

| Loại     | Đường dẫn file                                                                 | Mô tả chi tiết chức năng từng file                                                                                                                                                                                                                                                                                                                                             |
| :-------- | :--------------------------------------------------------------------------------- | :----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/dto/BillPreviewRequest.java`            | DTO yêu cầu tính thử hóa đơn gồm `maPhong` (`@NotBlank`), `gioVao`, `gioRa`, `maKhungGio` và `maUuDai`.                                                                                                                                                                                                                                                         |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/dto/BillPreviewResponse.java`           | DTO trả về đầy đủ chi tiết tờ hóa đơn tạm tính: thông tin phòng/khách/hạng, `soGioLamTron`, `donGiaGioApDung`, `tienGioHat`, danh sách từng dòng món đã giao, `tienDichVu`, `tamTinh`, `giamThanhVien`, `giamKhuyenMai`, `tongUuDai`, `tienCoc`, `tongThanhToan`, `diemCongDuKien` và trạng thái khiếu nại hiện tại của phòng. |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/service/BillingCalculationService.java` | Service thuần tính toán tài chính đọc `TS01`, `TS05`, `TS06`, `TS07` từ `ThamSoService`, làm tròn mốc 15 phút (hỗ trợ cả ca hát qua nửa đêm), kiểm tra hiệu lực `UuDai` (RB15) và đảm bảo đẳng thức `RB14`.                                                                                                                               |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/controller/ThanhToanController.java`    | REST Controller gắn `@RequireRoles({"NHAN_VIEN"})` (chặn `QUAN_LY` `403`), mở `GET /api/nhan-vien/thanh-toan/phong-dang-hat` và `POST /api/nhan-vien/thanh-toan/tam-tinh`.                                                                                                                                                                                             |
| Tạo mới | `frontend/src/api/thanhToanApi.js`                                               | Module gọi API lấy danh sách phòng đang hát cần thanh toán và tính hóa đơn tạm tính.                                                                                                                                                                                                                                                                                  |
| Tạo mới | `frontend/src/pages/internal/StaffBillingPage.jsx`                               | Màn hình `MH09` chuẩn `thanh-toan.html` (phần cấu hình tính tiền bên trái + tờ `Xem trước hóa đơn thanh toán` chuẩn in ấn bên phải).                                                                                                                                                                                                                      |
| Tạo mới | `backend/src/test/java/com/anh10/karaoke/BillingCalculationTest.java`            | Unit & `MockMvc` Test: kiểm chứng ca chuẩn phòng `P05` (`18:30 -> 21:00`, Vàng 10%, cọc 150k, DV 125k) ra đúng `tongThanhToan = 300.000đ` và `diemCong = 30`; kiểm tra hát `18:00 -> 19:20` làm tròn đúng `1.5h`; kiểm tra ca qua nửa đêm `23:00 -> 00:30` tính đúng `1.5h`.                                                                |

### Kiểm thử & Chạy Demo

- **JUnit 5 + MockMvc:** Chạy `BillingCalculationTest` xác nhận công thức tiền khớp tuyệt đối Biểu mẫu 1.3 và RB14.
- **Chạy Demo:** Đăng nhập `nhanvien` → mở `MH09` chọn phòng `P05` → kiểm tra tờ hóa đơn xem trước hiện đúng `375.000 đ` tiền giờ + `125.000 đ` dịch vụ - `50.000 đ` Vàng - `150.000 đ` cọc = **`300.000 đ`**; đổi thử sang *Giờ cao điểm (x1.2)* hoặc chọn *Ưu đãi sinh nhật (-50.000đ)* thấy số tiền cập nhật tức thời.

---

## PHẦN 15: Luồng Phối hợp Khiếu nại 2 Bước — Nhân viên Gửi Yêu cầu (Khóa tạm Thu tiền) & Quản lý Thẩm định Điều chỉnh / Hoàn kho (`MH09` & `MH10`)

- **Tên chức năng:** Tách bạch hoàn toàn thẩm quyền xử lý khiếu nại và lập hóa đơn: **Nhân viên** tại `MH09` ghi nhận phản ánh của khách & gửi đề xuất điều chỉnh lên **Quản lý** (tạm khóa thu tiền phòng đó); **Quản lý** tại màn hình riêng `MH10` thẩm định phê duyệt điều chỉnh (tự động sửa chi tiết món/giờ ra & hoàn lại tồn kho phần giảm) hoặc từ chối khiếu nại (tuyệt đối không có chức năng thu tiền / lập hóa đơn trên màn hình Quản lý).
- **Bảng CSDL / Màn hình:** `KHIEUNAI`, `CHITIETKHIEUNAI`, `PHIEUGOIDICHVU`, `CHITIETGOIDICHVU`, `DICHVU`, `PHIENPHONG`, `THONGBAO`, `NHATKY` — `MH09` (`thanh-toan.html`) & `MH10` (`quan-ly-khieu-nai.html`).

### Mô tả chức năng & Workflow chi tiết

Phần này hiện thực hóa đúng quy trình kiểm soát nội bộ chặt chẽ giữa quầy thu ngân và cấp quản lý:

- **Khóa đóng băng thu tiền khi đang có khiếu nại chờ xử lý:** Ngay khi Nhân viên tạo phiếu `KHIEUNAI` ở trạng thái `Chờ xử lý` cho một phòng đang hát, hệ thống chưa tự ý sửa số lượng món hay hoàn kho, đồng thời **khóa nút xác nhận thu tiền / lập hóa đơn** của phòng đó ở cả Frontend lẫn Backend (`400 Bad Request` nếu cố gọi API chốt hóa đơn khi còn `KHIEUNAI` `Chờ xử lý`) nhằm ngăn chặn việc xuất hóa đơn sai số tiền.
- **Màn hình chuyên biệt `MH10` cho Quản lý (`quan-ly-khieu-nai.html`):**
  - Hiển thị 3 thẻ KPI (`Chờ Quản lý xử lý`, `Đã chấp nhận điều chỉnh`, `Đã từ chối`), danh sách khiếu nại đang chờ kèm đề xuất từ Nhân viên (`SL gốc → NV đề xuất`) và bảng lịch sử giải quyết.
  - Quản lý mở modal thẩm định, chốt số lượng cuối cùng cho từng món (`0 <= SLDuyet <= SLCu`) và giờ kết thúc hợp lệ, bắt buộc nhập `PhanHoiQuanLy`:
    - *Nhánh Chấp nhận (`Đã chấp nhận`):* Cập nhật `CHITIETGOIDICHVU.SoLuong = SLDuyet` (xóa dòng nếu `SLDuyet == 0`), **hoàn trả ngay chênh lệch `(SLCu - SLDuyet)` vào `DICHVU.SoLuongTon`**, cập nhật `PHIENPHONG.GioRaDuKien` và mở khóa thu tiền.
    - *Nhánh Từ chối (`Đã từ chối`):* Giữ nguyên toàn bộ phiếu dịch vụ và tồn kho, lưu căn cứ từ chối để Nhân viên giải thích cho khách và mở khóa thu tiền theo hóa đơn gốc.

**Workflow Phối hợp 2 bước Nhân viên ↔ Quản lý xử lý khiếu nại:**

1. Tại `MH09`, khách phòng `VIP02` báo chỉ dùng 4 lon Bia Tiger thay vì 6 lon trên phiếu `DV-0005` → Nhân viên bấm **`📨 Gửi yêu cầu khiếu nại lên Quản lý`** → nhập lý do + đề xuất giảm từ `6 → 4` → gọi `POST /api/nhan-vien/khieu-nai`.
2. Hệ thống lưu `KHIEUNAI` (`KN-xxxx`, `TrangThai = 'Chờ xử lý'`) + các dòng `CHITIETKHIEUNAI`, khóa nút thu tiền phòng `VIP02` trên `MH09` và bắn `THONGBAO` sang `QUAN_LY`.
3. Bên máy Quản lý, badge `Xử lý khiếu nại` nhảy số sau tối đa 4 giây → Quản lý mở `MH10`, bấm **`⚖️ Xem xét & Xử lý`**, kiểm tra đề xuất, nhập ý kiến quyết định và bấm **`✓ Chấp nhận & Cập nhật dữ liệu phòng`** (`PATCH /api/quan-ly/khieu-nai/{maKN}/xu-ly`).
4. Backend cập nhật món, hoàn `+2` lon Bia Tiger về kho, ghi `NHATKY` và bắn `THONGBAO` ngược về `NHAN_VIEN`.
5. Màn hình `MH09` của Nhân viên tự động hiện banner xanh kết quả phê duyệt của Quản lý, tờ hóa đơn tự tính lại số tiền mới và mở khóa nút thu tiền!

### Danh sách file thay đổi / tạo mới

| Loại     | Đường dẫn file                                                             | Mô tả chi tiết chức năng từng file                                                                                                                                                                                                                                                                                                                                               |
| :-------- | :----------------------------------------------------------------------------- | :------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/entity/KhieuNai.java`               | Entity ánh xạ bảng `KHIEUNAI` gồm `maKN` (`PK`: `KN-0001`..), `thoiGianGui`, `noiDung` (`NOT NULL`), `deXuatGioRa`, `gioRaDuyet`, `trangThai` (`Chờ xử lý`, `Đã chấp nhận`, `Đã từ chối`), `phanHoiQuanLy`, `thoiGianXuLy`, FK `phongHat`, FK `phienPhong`, FK `nhanVienGui` (`MaNV`) và FK `quanLyXuLy` (`MaNV`, nullable). |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/entity/ChiTietKhieuNai.java`        | Entity ánh xạ bảng `CHITIETKHIEUNAI` gồm `maCTKN` (`PK`), FK `khieuNai`, FK `chiTietGoiDichVu`, FK `dichVu`, `slCu`, `slDeXuat` và `slDuyet` lưu vết minh bạch trước – đề xuất – sau thẩm định.                                                                                                                                                    |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/repository/KhieuNaiRepository.java` | Định nghĩa `existsByPhienPhong_MaPhienPhongAndTrangThai(id, "Chờ xử lý")`, truy vấn danh sách `Chờ xử lý` và lịch sử đã giải quyết sắp theo `thoiGianGui DESC`.                                                                                                                                                                                               |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/dto/CreateComplaintRequest.java`    | DTO Nhân viên gửi phiếu khiếu nại gồm `maPhong` (`@NotBlank`), `noiDung` (`@NotBlank`), `deXuatGioRa` và danh sách `deXuatItems` (`maChiTietGoi`, `slDeXuat >= 0`).                                                                                                                                                                                           |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/dto/ResolveComplaintRequest.java`   | DTO Quản lý ra quyết định gồm `chapNhan` (`@NotNull`), `gioRaDuyet`, danh sách `duyetItems` (`maCTKN`, `slDuyet >= 0`) và `phanHoiQuanLy` (`@NotBlank`).                                                                                                                                                                                                       |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/service/KhieuNaiService.java`       | Service điều phối 2 chiều (`@Transactional`): `nhanVienGuiKhieuNai` chặn gửi trùng khi phòng đã có KN đang chờ; `quanLyXuLyKhieuNai` cập nhật `ChiTietGoiDichVu`, hoàn tồn kho `DichVu`, cập nhật `PhienPhong.gioRaDuKien`, ghi `NhatKy` và phát `ThongBao`.                                                                                      |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/controller/KhieuNaiController.java` | Tách quyền rõ ràng trên 2 nhóm endpoint: `@RequireRoles({"NHAN_VIEN"}) POST /api/nhan-vien/khieu-nai` (Nhân viên gửi) và `@RequireRoles({"QUAN_LY"}) GET /api/quan-ly/khieu-nai`, `PATCH /api/quan-ly/khieu-nai/{maKN}/xu-ly` (Quản lý thẩm định).                                                                                                                |
| Sửa      | `backend/src/main/java/com/anh10/karaoke/config/DataSeeder.java`             | Seed sẵn khiếu nại mẫu `KN-0003` (`Chờ xử lý` tại phòng `VIP02`), `KN-0002` (`Đã chấp nhận`) và `KN-0001` (`Đã từ chối`) khớp `store.js`.                                                                                                                                                                                                           |
| Tạo mới | `frontend/src/api/khieuNaiApi.js`                                            | Module gọi API gửi yêu cầu khiếu nại (cho `MH09`) và lấy danh sách / thẩm định khiếu nại (cho `MH10`).                                                                                                                                                                                                                                                               |
| Sửa      | `frontend/src/pages/internal/StaffBillingPage.jsx`                           | Tích hợp modal `📨 Gửi yêu cầu xử lý khiếu nại lên Quản lý`, banner vàng tạm khóa nút thu tiền khi phòng đang `Chờ xử lý` và banner hiển thị kết quả phản hồi của Quản lý khi đã duyệt xong.                                                                                                                                                    |
| Tạo mới | `frontend/src/pages/manager/ManagerComplaintPage.jsx`                        | Màn hình `MH10` chuẩn `quan-ly-khieu-nai.html` dành riêng cho Quản lý: 3 KPI + Bảng khiếu nại chờ xử lý + Modal thẩm định đối chiếu `SL gốc / NV đề xuất / QL chốt` + Bảng lịch sử (hoàn toàn không có khu vực thu tiền hay lập hóa đơn).                                                                                                   |
| Tạo mới | `backend/src/test/java/com/anh10/karaoke/TwoStepComplaintFlowTest.java`      | Test `MockMvc`: Nhân viên gửi KN không làm đổi tồn kho ngay; Nhân viên cố sửa/duyệt KN qua API Quản lý bị `403`; Quản lý chấp nhận giảm `6 -> 4` lon Bia Tiger làm `tonKho` tăng đúng `+2`; Quản lý từ chối giữ nguyên `tonKho`.                                                                                                            |

### Kiểm thử & Chạy Demo

- **JUnit 5 + MockMvc:** Chạy `TwoStepComplaintFlowTest` kiểm chứng luồng phối hợp 2 vai trò và hoàn kho chính xác.
- **Chạy Demo:** Mở `MH09` (Nhân viên) chọn phòng `VIP02` thấy nút thu tiền đang bị khóa do chờ `KN-0003` → chuyển sang `MH10` (Quản lý) bấm chấp nhận giảm 2 lon Bia Tiger → quay lại `MH09` thấy hóa đơn giảm `40.000đ`, kho Bia Tiger tăng `+2` và nút thu tiền mở khóa.

---

## PHẦN 16: Thu tiền Mặt / VietQR, Xuất Hóa đơn PDF, Tự động Tích điểm Nâng hạng & Giải phóng Phòng về Trống (`MH09` - Chốt HĐ)

- **Tên chức năng:** Hoàn tất giao dịch thanh toán trên `MH09` dành riêng cho **Nhân viên**: hỗ trợ thu **Tiền mặt** hoặc **Chuyển khoản / Quét mã VietQR** (có nhánh xử lý giao dịch QR thất bại chọn lại phương thức), lưu `HOADON` + `CHITIETHOADON` + `THANHTOAN`, xuất tệp PDF hóa đơn in cho khách, tự động cộng điểm & nâng hạng thành viên (`Bạc`/`Vàng` theo `TS08`/`TS09`) và đóng `PHIENPHONG` đưa phòng về trạng thái `Trống`.
- **Bảng CSDL / Màn hình:** `HOADON`, `CHITIETHOADON`, `THANHTOAN`, `PHIENPHONG`, `PHONGHAT`, `KHACHHANG`, `HANGTHANHVIEN` — `MH09` (`thanh-toan.html`; chỉ `NHAN_VIEN`, RB13, RB14).

### Mô tả chức năng & Workflow chi tiết

Phần này thực hiện transaction chốt sổ quan trọng nhất của vòng đời phục vụ khách hàng tại quán:

- **Lưu cứng toàn bộ dòng hóa đơn (`HOADON` & `CHITIETHOADON`):** Tại thời điểm Nhân viên xác nhận đã nhận tiền, hệ thống lưu dòng tiền giờ hát và toàn bộ các dòng dịch vụ vào `CHITIETHOADON`, lưu cứng 4 khoản thành phần vào `HOADON` thỏa mãn `RB14` (`TongTien = TienGioHat + TienDichVu - TienUuDai - TienCoc`) và lưu bản ghi `THANHTOAN` (`SoTien > 0` khi có phát sinh thu thêm hoặc ghi nhận khấu trừ cọc, kèm `PhuongThuc` và `MaGiaoDichNganHang`).
- **Tự động tích điểm & Xét nâng hạng thành viên (`TS07`, `TS08`, `TS09`):**
  - Cộng `DiemCong = floor(TongTien / TS07)` vào `KHACHHANG.DiemTichLuy`.
  - Đối chiếu tổng điểm mới với ngưỡng động: nếu `DiemTichLuy >= TS09` (`150` điểm) → tự động nâng lên hạng `VANG`; nếu `>= TS08` (`50` điểm) → tự động nâng lên hạng `BAC`!
- **Giải phóng phòng đồng bộ & Xuất PDF hóa đơn:** Đóng `PHIENPHONG` (`DangMo = false` → vô hiệu hóa ngay `maPhienCode` để khách cũ không thể gọi món nữa), chuyển các `PHIEUGOIDICHVU` của phiên sang `Đã thanh toán`, đưa `PHONGHAT.TrangThai` về `Trống` và cho phép tải/in hóa đơn PDF tiếng Việt chuẩn khổ K80 / A5.

**Workflow Chốt thanh toán & Giải phóng phòng (`MH09`):**

1. Sau khi đối chiếu hóa đơn tạm tính (và không còn khiếu nại `Chờ xử lý`), Nhân viên chọn phương thức `Tiền mặt` hoặc `Chuyển khoản/QR` (hiển thị mã VietQR kèm số tiền và nội dung `KXH-P05-...`; nếu giao dịch QR lỗi, Nhân viên bấm `❌ Giao dịch chưa thành công` để ghi nhận cảnh báo và đổi sang Tiền mặt).
2. Nhân viên bấm **`✅ Xác nhận đã nhận tiền & In hóa đơn`** → gọi `POST /api/nhan-vien/thanh-toan/hoan-tat`.
3. `HoaDonCheckoutService` (`@Transactional`) kiểm tra không có khiếu nại treo → lưu `HOADON`, `CHITIETHOADON`, `THANHTOAN` → chốt các đơn món → cộng điểm & xét nâng hạng `KHACHHANG` → đóng `PHIENPHONG` & chuyển `PHONGHAT` về `Trống`.
4. Nhân viên bấm **`🖨️ Tải PDF / In hóa đơn`** (`GET /api/nhan-vien/hoa-don/{maHD}/pdf`) để xuất phiếu hóa đơn giao cho khách.

### Danh sách file thay đổi / tạo mới

| Loại     | Đường dẫn file                                                              | Mô tả chi tiết chức năng từng file                                                                                                                                                                                                                                                                                                                                                            |
| :-------- | :------------------------------------------------------------------------------ | :-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/entity/HoaDon.java`                  | Entity ánh xạ bảng `HOADON` gồm `maHoaDon` (`PK`: `HD-0001`..), `ngayLap`, `gioVao`, `gioRa`, `soGioLamTron`, `tienGioHat`, `tienDichVu`, `tienUuDai`, `tienCoc`, `tongTien` (RB14), `diemCong`, `trangThai` (`Đã thanh toán`), FK `phongHat`, FK `phienPhong`, FK `phieuDatPhong`, FK `khachHang`, FK `uuDai` và FK `nhanVienLap` (`MaNV`).  |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/entity/ChiTietHoaDon.java`           | Entity ánh xạ bảng `CHITIETHOADON` gồm `maChiTietHD` (`PK`), FK `hoaDon`, `loaiChiTiet` (`GIO_HAT`, `DICH_VU`), `noiDung`, `soLuong`, `donGia` và `thanhTien`.                                                                                                                                                                                                           |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/entity/ThanhToan.java`               | Entity ánh xạ bảng `THANHTOAN` gồm `maThanhToan` (`PK`), FK `hoaDon`, `thoiGianTT`, `soTien` (RB13), `phuongThuc` (`Tiền mặt`, `Chuyển khoản/QR`), `maGiaoDich` và `trangThai`.                                                                                                                                                                                      |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/repository/HoaDonRepository.java`    | Truy vấn danh sách hóa đơn hoàn tất gần nhất và các câu query tổng hợp doanh thu / giờ hát theo khoảng ngày cho Báo cáo thống kê Phần 20.                                                                                                                                                                                                                                    |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/dto/CheckoutConfirmRequest.java`     | DTO chốt thu tiền gồm `maPhong` (`@NotBlank`), `gioVao`, `gioRa`, `maKhungGio`, `maUuDai`, `phuongThuc` (`@NotBlank`) và `maGiaoDich`.                                                                                                                                                                                                                                        |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/service/HoaDonCheckoutService.java`  | Service `@Transactional` chặn chốt HĐ nếu còn khiếu nại `Chờ xử lý`, lưu `HoaDon` + `ChiTietHoaDon` + `ThanhToan`, tích điểm & tự động nâng hạng thành viên theo `TS08`/`TS09`, đóng `PhienPhong`, đưa `PhongHat` về `Trống` và sinh file PDF hóa đơn bằng OpenPDF.                                                                             |
| Sửa      | `backend/src/main/java/com/anh10/karaoke/controller/ThanhToanController.java` | Bổ sung `@RequireRoles({"NHAN_VIEN"}) POST /api/nhan-vien/thanh-toan/hoan-tat`, `GET /api/nhan-vien/hoa-don/lich-su` và `GET /api/nhan-vien/hoa-don/{maHD}/pdf`.                                                                                                                                                                                                                            |
| Sửa      | `backend/src/main/java/com/anh10/karaoke/config/DataSeeder.java`              | Seed 8 hóa đơn lịch sử (`HD-0011`..`HD-0018`) kèm chi tiết món khớp `store.js` để bảng lịch sử hóa đơn và biểu đồ báo cáo có dữ liệu đầy đặn ngay từ đầu.                                                                                                                                                                                                    |
| Sửa      | `frontend/src/pages/internal/StaffBillingPage.jsx`                            | Hoàn thiện khu vực chọn Tiền mặt / VietQR (mô phỏng mã QR động theo số tiền + nút mô phỏng lỗi QR), nút chốt thu tiền, bảng lịch sử 6 hóa đơn gần nhất và nút tải PDF / in hóa đơn.                                                                                                                                                                               |
| Tạo mới | `backend/src/test/java/com/anh10/karaoke/CheckoutAndLoyaltyTest.java`         | Test `MockMvc`: chốt phòng `VIP02` đang có `KN-0003` (`Chờ xử lý`) bị chặn `400`; chốt phòng `P05` thành công sinh `HD-0019`, cộng `+30` điểm, đóng mã phiên `P05-8421` và chuyển `P05` về `Trống`; khách `140` điểm cộng thêm `20` điểm tự động nâng từ `BAC` lên `VANG`; Quản lý gọi API lập hóa đơn bị chặn `403`. |

### Kiểm thử & Chạy Demo

- **JUnit 5 + MockMvc:** Chạy `CheckoutAndLoyaltyTest` xác minh trọn vẹn giao dịch thanh toán, nâng hạng tự động và chặn Quản lý lập hóa đơn.
- **Chạy Demo:** Trên `MH09` (Nhân viên), chọn phòng `P05` → đổi sang `Chuyển khoản / Quét mã QR` xem mã VietQR `300.000 đ` → thử bấm `❌ Giao dịch chưa thành công` thấy hướng dẫn đổi phương thức → chuyển về `Tiền mặt` bấm xác nhận → phòng `P05` về `Trống`, tải thử file PDF hóa đơn.

---

## PHẦN 17: Luồng Phối hợp Kho 2 Bước — Nhân viên Kiểm hàng Lập Phiếu Yêu cầu (`Chờ duyệt`) & Quản lý Phê duyệt Cộng Tồn kho (`MH11` & `MH12`)

- **Tên chức năng:** Tách bạch hoàn toàn người lập phiếu và người phê duyệt nhập kho: **Nhân viên** tại `MH11` kiểm hàng giao từ nhà cung cấp và lập **Phiếu yêu cầu nhập kho (`Chờ duyệt`)** — chưa cộng tồn kho; **Quản lý** tại màn hình riêng `MH12` (không có biểu mẫu lập phiếu) thẩm định chứng từ/đơn giá và bấm **Phê duyệt** để hệ thống cộng tồn kho ngay lập tức (hoặc **Từ chối** kèm lý do).
- **Bảng CSDL / Màn hình:** `PHIEUNHAPHANG`, `CHITIETPHIEUNHAP`, `NHACUNGCAP`, `DICHVU`, `THONGBAO`, `NHATKY` — `MH11` (`nhap-hang.html`) & `MH12` (`quan-ly-duyet-kho.html`; RB16, RB17).

### Mô tả chức năng & Workflow chi tiết

Phần này hiện thực hóa chính xác cơ chế phân quyền kho 2 bước đã xây dựng trên `nhap-hang.html` và `quan-ly-duyet-kho.html`:

- **Bước 1 — Nhân viên lập phiếu yêu cầu (`MH11`, chỉ `NHAN_VIEN`):**
  - Nhân viên chọn/nhập Nhà cung cấp, Mã đơn giao hàng, Người giao, trạng thái đối chiếu (`Khớp` hoặc `Chênh lệch`) và thêm từng dòng mặt hàng thuộc danh mục (`SoLuong > 0` theo RB16, `DonGiaNhap > 0` theo RB17).
  - Nếu hàng giao lệch nghiêm trọng không nhận, Nhân viên bấm **`🚫 Từ chối nhận hàng`** để lưu biên bản `Từ chối nhận` (0đ, tồn kho không đổi).
  - Nếu đề nghị nhập kho, Nhân viên bấm **`📨 Gửi phiếu yêu cầu lên Quản lý duyệt`** → lưu `PHIEUNHAPHANG` ở trạng thái **`Chờ duyệt`** (`MaNVLap = currentUser.maNV`, **tồn kho `DICHVU.SoLuongTon` giữ nguyên chưa cộng**).
- **Bước 2 — Quản lý thẩm định & phê duyệt (`MH12`, chỉ `QUAN_LY`):**
  - Giao diện `MH12` hoàn toàn **không có form lập phiếu nhập hàng**; trên đầu hiển thị 3 thẻ KPI (`Phiếu yêu cầu chờ duyệt`, `Mặt hàng sắp hết / hết tồn <= TS10`, `Phiếu đã duyệt nhập kho`).
  - Quản lý mở modal xem chi tiết từng dòng hàng (`Tồn hiện tại → +SL nhập → Tồn sau duyệt`, đơn giá nhập, thành tiền):
    - Bấm **`✓ Phê duyệt & Cộng tồn kho ngay`**: Backend khóa dòng `DICHVU`, cộng `SoLuongTon += SoLuong`, đổi trạng thái phiếu sang `Đã nhập kho`, lưu `MaQLDuyet`, ghi `NHATKY` và thông báo cho Nhân viên.
    - Bấm **`✕ Từ chối phiếu`**: Bắt buộc nhập `LyDoPhanHoi`, đổi trạng thái sang `Từ chối duyệt`, tồn kho giữ nguyên không đổi.

**Workflow Phối hợp 2 bước Yêu cầu & Phê duyệt Nhập kho:**

1. Nhân viên mở `MH11`, thấy `Coca-Cola (lon)` đang có tồn hiện tại `= 0` → lập phiếu yêu cầu nhập 48 lon đơn giá `11.000đ` từ NCC → bấm gửi duyệt (`POST /api/nhan-vien/nhap-hang/yeu-cau`) → sinh phiếu `Chờ duyệt`, bắn `THONGBAO` sang `QUAN_LY`.
2. Bên máy Quản lý, badge `Duyệt phiếu nhập hàng` trên Sidebar tăng lên → Quản lý mở `MH12`, bấm **`📋 Xem & Duyệt`** trên phiếu `NH-0016` → kiểm tra cột `Tồn 0 → +48 → Tồn sau duyệt 48` → bấm **`✓ Phê duyệt & Cộng tồn kho ngay`** (`PATCH /api/quan-ly/nhap-hang/{maPhieu}/phe-duyet`).
3. Hệ thống cộng tồn kho `Coca-Cola` lên `48` ngay lập tức, mặt hàng này trên cả Cổng Khách (`MH04`) và Cổng Nhân viên (`MH08`) lập tức chuyển từ `Hết hàng` sang `Đang bán (Còn 48)`!

### Danh sách file thay đổi / tạo mới

| Loại     | Đường dẫn file                                                                  | Mô tả chi tiết chức năng từng file                                                                                                                                                                                                                                                                                                                                                                                                         |
| :-------- | :---------------------------------------------------------------------------------- | :----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/entity/PhieuNhapHang.java`               | Entity ánh xạ bảng `PHIEUNHAPHANG` gồm `maPhieuNhap` (`PK`: `NH-0001`..), `ngayLap`, `nhaCungCapTen`, `maDonGiaoHang`, `nguoiGiao`, `doiChieu` (`Khớp`, `Chênh lệch`), `trangThai` (`Chờ duyệt`, `Đã nhập kho`, `Từ chối duyệt`, `Từ chối nhận`), `ghiChu`, `tongTienNhap`, `thoiGianDuyet`, `lyDoPhanHoi`, FK `nhanVienLap` (`MaNV`) và FK `quanLyDuyet` (`MaNV`, nullable). |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/entity/ChiTietPhieuNhap.java`            | Entity ánh xạ bảng `CHITIETPHIEUNHAP` gồm `maChiTietNhap` (`PK`), FK `phieuNhapHang`, FK `dichVu`, `soLuong` (`> 0`, RB16), `donGiaNhap` (`> 0`, RB17), `chenhLech` và `thanhTien`.                                                                                                                                                                                                                                   |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/repository/PhieuNhapHangRepository.java` | Truy vấn danh sách phiếu `Chờ duyệt`, lịch sử phiếu nhập kho theo kỳ báo cáo và đếm badge `pendingImports`.                                                                                                                                                                                                                                                                                                                   |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/dto/CreateImportRequestDto.java`         | DTO Nhân viên gửi phiếu yêu cầu nhập kho gồm `nhaCungCap` (`@NotBlank`), `maDonGiaoHang` (`@NotBlank`), `nguoiGiao`, `doiChieu`, `ghiChu`, cờ `tuChoiNhanTaiKho` và danh sách `items` (`maDichVu`, `soLuong > 0`, `donGiaNhap > 0`, `chenhLech`).                                                                                                                                                           |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/dto/ApproveImportRequestDto.java`        | DTO Quản lý phê duyệt hoặc từ chối phiếu nhập kho gồm `pheDuyet` (`@NotNull`) và `lyDoPhanHoi` (bắt buộc không rỗng khi `pheDuyet == false`).                                                                                                                                                                                                                                                                             |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/service/NhapKhoWorkflowService.java`     | Service `@Transactional`: `nhanVienLapYeuCau` lưu phiếu `Chờ duyệt` (hoặc `Từ chối nhận`) tuyệt đối chưa cộng tồn kho; `quanLyQuyetDinhPhieu` kiểm tra phiếu đang `Chờ duyệt`, nếu duyệt thì cộng `DichVu.soLuongTon`, nếu từ chối thì giữ nguyên kho, ghi `NhatKy` và phát `ThongBao`.                                                                                                         |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/controller/NhapKhoController.java`       | Phân quyền cứng 2 đầu: `@RequireRoles({"NHAN_VIEN"}) POST /api/nhan-vien/nhap-hang/yeu-cau`, `GET /api/nhan-vien/nhap-hang` (chặn Quản lý lập phiếu `403`); `@RequireRoles({"QUAN_LY"}) GET /api/quan-ly/nhap-hang`, `PATCH /api/quan-ly/nhap-hang/{maPhieu}/quyet-dinh` (chặn Nhân viên tự duyệt `403`).                                                                                                             |
| Sửa      | `backend/src/main/java/com/anh10/karaoke/config/DataSeeder.java`                  | Seed 6 phiếu nhập mẫu (`NH-0011`..`NH-0016`, gồm 2 phiếu `Chờ duyệt` `NH-0015` và `NH-0016`) khớp `store.js`.                                                                                                                                                                                                                                                                                                               |
| Tạo mới | `frontend/src/api/nhapKhoApi.js`                                                  | Module gọi API lập phiếu yêu cầu nhập kho (cho Nhân viên) và duyệt/từ chối phiếu nhập kho (cho Quản lý).                                                                                                                                                                                                                                                                                                                         |
| Tạo mới | `frontend/src/pages/internal/StaffImportRequestPage.jsx`                          | Màn hình `MH11` chuẩn `nhap-hang.html`: Form kiểm nhận & thêm dòng hàng yêu cầu nhập + nút gửi trình Quản lý duyệt + bảng theo dõi trạng thái & lý do phản hồi của Quản lý.                                                                                                                                                                                                                                       |
| Tạo mới | `frontend/src/pages/manager/ManagerImportApprovalPage.jsx`                        | Màn hình `MH12` chuẩn `quan-ly-duyet-kho.html` dành riêng cho Quản lý (không có form lập phiếu): 3 KPI + Bảng phiếu chờ duyệt kèm preview `Tồn trước → Tồn sau` + Modal phê duyệt / từ chối + Bảng lịch sử.                                                                                                                                                                                                    |
| Tạo mới | `backend/src/test/java/com/anh10/karaoke/TwoStepWarehouseFlowTest.java`           | Test `MockMvc`: Nhân viên gửi phiếu `Chờ duyệt` thì `tonKho` chưa tăng; Quản lý gọi API lập phiếu bị `403`; Nhân viên gọi API duyệt phiếu bị `403`; Quản lý từ chối thiếu lý do bị `400`; Quản lý phê duyệt `NH-0016` làm `DV09` tăng từ `0` lên `48`, bấm duyệt lại lần 2 bị chặn `400`.                                                                                        |

### Kiểm thử & Chạy Demo

- **JUnit 5 + MockMvc:** Chạy `TwoStepWarehouseFlowTest` kiểm chứng toàn bộ phân quyền kho 2 bước và RB16, RB17.
- **Chạy Demo:** Đăng nhập `nhanvien` lập 1 phiếu yêu cầu nhập kho → thấy trạng thái `⏳ Chờ Quản lý duyệt` và tồn kho chưa đổi → chuyển sang `Quản lý` mở `MH12` bấm phê duyệt `NH-0016` → kiểm tra `Coca-Cola` tăng ngay từ `0` lên `48` lon.

---

## PHẦN 18: Quản trị Danh mục Phòng hát & Danh mục Thực đơn Dịch vụ cho Quản lý (`MH13` & `MH14`)

- **Tên chức năng:** Hai màn hình quản trị danh mục cốt lõi dành riêng cho **Quản lý**: `MH13` (`Quản lý danh sách phòng` — thêm mới, sửa tên, loại phòng, sức chứa `> 0`, giá giờ `> 0`, chuyển bảo trì khi không có khách hát) và `MH14` (`Quản lý danh sách dịch vụ` — thêm mới, sửa đơn giá bán `> 0`, bật/tắt trạng thái `Đang bán` / `Ngừng bán`).
- **Bảng CSDL / Màn hình:** `PHONGHAT`, `LOAIPHONG`, `DICHVU`, `NHOMDICHVU`, `NHATKY` — `MH13` (`quan-ly-phong.html`) & `MH14` (`quan-ly-dich-vu.html`; chỉ `QUAN_LY`, RB03, RB04, RB08, RB09).

### Mô tả chức năng & Workflow chi tiết

Phần này đảm bảo Quản lý làm chủ cấu hình kinh doanh của quán mà không làm hỏng các phiên giao dịch đang chạy:

- **Quản lý phòng hát (`MH13`):**
  - Thêm phòng mới: kiểm tra không trùng `MaPhong` (chuẩn hóa in hoa `P06`, `VIP04`), `SucChua > 0` (`RB03`), `GiaTheoGio > 0` (`RB04`).
  - Sửa phòng: nếu phòng đang ở trạng thái `Đang hát`, **khóa không cho đổi trạng thái sang `Bảo trì`/`Trống`** ngay trong modal danh mục để bảo vệ phiên hát hiện tại; mọi thay đổi giá thuê theo giờ được ghi vào `NHATKY` (chỉ áp dụng cho phiên mới/tạm tính mới, không làm sai lệch các `HOADON` lịch sử đã lưu cứng).
- **Quản lý dịch vụ (`MH14`):**
  - Thêm/sửa mặt hàng: kiểm tra không trùng `TenDichVu` (không phân biệt hoa thường), `DonGiaBan > 0` (`RB08`), `SoLuongTon >= 0` (`RB09`).
  - Nút bật/tắt nhanh **`Ngừng bán` / `Mở bán lại`**: khi chuyển sang `Ngừng bán`, mặt hàng lập tức ẩn khỏi thực đơn gọi món của Khách (`MH01`, `MH04`) và Nhân viên (`MH08`) mà vẫn giữ toàn vẹn khóa ngoại cho các hóa đơn cũ.

**Workflow Quản lý cập nhật Phòng & Dịch vụ (`MH13`, `MH14`):**

1. Quản lý mở `MH13` → tìm kiếm nhanh theo mã/tên phòng → bấm **`+ Thêm phòng mới`** (VD: `VIP04`, sức chứa `18`, giá `320.000 đ/h`) → `POST /api/quan-ly/phong` → lưu `PHONGHAT` + ghi `NHATKY` → phòng mới xuất hiện ngay trên lưới tra cứu `MH01` và sơ đồ phòng `MH06`.
2. Quản lý mở `MH14` → lọc nhóm `Đồ ăn` → bấm **`Ngừng bán`** hoặc **`Mở bán lại`** trên mặt hàng `DV10 - Hạt hướng dương` → `PATCH /api/quan-ly/dich-vu/{maDV}/trang-thai` → hiệu lực tức thì trên toàn hệ thống.

### Danh sách file thay đổi / tạo mới

| Loại     | Đường dẫn file                                                                  | Mô tả chi tiết chức năng từng file                                                                                                                                                                                                            |
| :-------- | :---------------------------------------------------------------------------------- | :-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/dto/RoomUpsertRequest.java`              | DTO thêm/sửa phòng hát gồm `maPhong` (`@NotBlank`), `tenPhong` (`@NotBlank`), `maLoaiPhong` (`@NotBlank`), `sucChua` (`@Positive`, RB03), `giaTheoGio` (`@Positive`, RB04) và `trangThai`.                              |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/dto/ServiceUpsertRequest.java`           | DTO thêm/sửa dịch vụ gồm `tenDichVu` (`@NotBlank`), `maNhomDV` (`@NotBlank`), `donGiaBan` (`@Positive`, RB08), `soLuongTon` (`@PositiveOrZero`, RB09) và `trangThai`.                                                       |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/service/QuanLyDanhMucService.java`       | Service dành cho Quản lý: kiểm tra trùng `maPhong`, trùng `tenDichVu`, chặn đổi trạng thái phòng đang `Đang hát`, lưu thay đổi và ghi `NhatKy` (`THEM_PHONG`, `SUA_PHONG`, `THEM_DICH_VU`, `DOI_TRANG_THAI_DV`). |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/controller/QuanLyDanhMucController.java` | Gắn `@RequireRoles({"QUAN_LY"})`, mở CRUD `/api/quan-ly/phong` (`GET`, `POST`, `PUT /{maPhong}`) và `/api/quan-ly/dich-vu` (`GET`, `POST`, `PUT /{maDV}`, `PATCH /{maDV}/trang-thai`).                                       |
| Tạo mới | `frontend/src/pages/manager/ManagerRoomsPage.jsx`                                 | Màn hình `MH13` chuẩn `quan-ly-phong.html`: ô tìm kiếm tức thời, bảng danh sách phòng và modal Thêm / Chỉnh sửa phòng hát (tự khóa trường trạng thái nếu phòng đang có khách hát).                                 |
| Tạo mới | `frontend/src/pages/manager/ManagerServicesPage.jsx`                              | Màn hình `MH14` chuẩn `quan-ly-dich-vu.html`: bộ lọc nhóm món, bảng thực đơn kèm tồn kho và nút bật/tắt `Ngừng bán` / `Mở bán lại` 1 chạm + modal Thêm/Sửa dịch vụ.                                              |
| Tạo mới | `backend/src/test/java/com/anh10/karaoke/ManagerCatalogTest.java`                 | Test `MockMvc`: thêm trùng mã phòng `P05` bị `400`; nhập `sucChua = 0` hoặc `giaTheoGio = -10000` bị `400` (RB03, RB04); thêm trùng tên dịch vụ bị `400`; Nhân viên gọi API danh mục bị chặn `403`.             |

### Kiểm thử & Chạy Demo

- **JUnit 5 + MockMvc:** Chạy `ManagerCatalogTest`.
- **Chạy Demo:** Đăng nhập `quanly` → vào `MH13` thêm thử phòng trùng mã `P01` thấy thông báo lỗi rõ ràng → thêm phòng `P06` hợp lệ → qua `MH14` bấm `Mở bán lại` cho `Hạt hướng dương` và kiểm tra trang chủ `MH01` hiển thị món ngay.

---

## PHẦN 19: Quản trị Tài khoản Nhân sự, Khóa phiên Tức thì, Tra cứu Nhật ký & Cấu hình Tham số động `TS01`–`TS10` (`MH15`)

- **Tên chức năng:** Màn hình quản trị hệ thống `MH15` dành cho **Quản lý** gồm 3 khu vực: (1) Quản lý tài khoản (tạo tài khoản `NHAN_VIEN`/`QUAN_LY`, khóa/mở khóa tài khoản kèm thu hồi ngay phiên `PHIENDANGNHAP`, cấp lại mật khẩu mặc định); (2) Cấu hình trực tiếp 10 tham số động `THAMSO` (`TS01`–`TS10`) không cần khởi động lại server; (3) Tra cứu bảng nhật ký kiểm toán `NHATKY`.
- **Bảng CSDL / Màn hình:** `TAIKHOAN`, `NHANVIEN`, `PHIENDANGNHAP`, `THAMSO`, `NHATKY` — `MH15` (`quan-ly-tai-khoan.html`; chỉ `QUAN_LY`, RB01, RB02).

### Mô tả chức năng & Workflow chi tiết

Phần này nâng cấp trang `quan-ly-tai-khoan.html` (`MH15`) thành trung tâm kiểm soát an ninh và tham số vận hành của Quản lý:

- **Tạo tài khoản nhân sự (`RB01`, `RB02`):** Kiểm tra `TenDangNhap` chưa tồn tại (`RB01`) và mã `MaNV` chưa được cấp tài khoản khác (`RB02`), tự khởi tạo hồ sơ `NHANVIEN` + `TAIKHOAN` băm BCrypt mật khẩu.
- **Chống tự khóa mình & Thu hồi phiên tức thì:**
  - Chặn Quản lý tự bấm khóa chính tài khoản đang đăng nhập của mình.
  - Khi Quản lý khóa một tài khoản bất kỳ (`TrangThai = 'Đã khóa'`), Backend xóa toàn bộ bản ghi của tài khoản đó trong `PHIENDANGNHAP` ngay trong cùng transaction → người bị khóa đang mở trình duyệt sẽ lập tức bị đẩy ra trang đăng nhập (`401`) ở nhịp Polling tiếp theo!
- **Chỉnh sửa Tham số động `TS01`–`TS10` & Nhật ký `NHATKY`:** Cho phép Quản lý chỉnh trực tiếp mốc làm tròn phút (`TS01`), thời gian giữ phòng (`TS02`), % giảm hạng Bạc/Vàng (`TS05`, `TS06`), ngưỡng cảnh báo tồn kho (`TS10`)... Mọi thao tác đều tự động ghi vết cũ → mới vào `NHATKY`.

**Workflow Quản trị Tài khoản & Tham số (`MH15`):**

1. Quản lý mở `MH15` → lọc theo vai trò (`Nhân viên` / `Quản lý` / `Khách hàng`) → bấm **`+ Tạo tài khoản nhân sự`** (`NV05`, `nhanvien4`, vai trò `NHAN_VIEN`) → `POST /api/quan-ly/tai-khoan`.
2. Quản lý bấm **`🔒 Khóa`** trên một tài khoản nhân viên nghỉ việc (`PATCH /api/quan-ly/tai-khoan/{maTK}/khoa-mo`) → phiên đăng nhập của nhân viên đó bị hủy tức thì; hoặc bấm **`🔑 Cấp lại MK`** để đặt lại mật khẩu khởi tạo BCrypt.
3. Quản lý chuyển qua Tab **Tham số hệ thống (`THAMSO`)** đổi `TS10` (ngưỡng cảnh báo tồn kho) từ `5` lên `8` → `PUT /api/quan-ly/tham-so` → kiểm tra Tab **Nhật ký kiểm toán (`NHATKY`)** ghi nhận chi tiết người sửa, thời điểm và giá trị cũ/mới.

### Danh sách file thay đổi / tạo mới

| Loại     | Đường dẫn file                                                                  | Mô tả chi tiết chức năng từng file                                                                                                                                                                                                                                                           |
| :-------- | :---------------------------------------------------------------------------------- | :------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/dto/CreateStaffAccountRequest.java`      | DTO tạo tài khoản nhân sự gồm `maNV` (`@NotBlank`), `hoTen` (`@NotBlank`), `soDienThoai`, `tenDangNhap` (`@NotBlank`), `matKhau` (`@Size(min = 6)`) và `vaiTro` (`NHAN_VIEN` hoặc `QUAN_LY`).                                                                      |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/dto/ThamSoUpdateDto.java`                | DTO cập nhật tham số hệ thống gồm `maTS` (`TS01`–`TS10`), `giaTri` (`@NotNull @Positive`) và `ghiChu`.                                                                                                                                                                         |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/service/QuanLyHeThongService.java`       | Service `@Transactional`: tạo tài khoản nhân sự kiểm tra RB01 & RB02; khóa/mở tài khoản (chặn tự khóa mình + xóa `PhienDangNhap` ngay khi khóa); cấp lại mật khẩu BCrypt; cập nhật `ThamSo` và truy vấn lọc `NhatKy`.                                             |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/controller/QuanLyHeThongController.java` | Gắn `@RequireRoles({"QUAN_LY"})`, mở `/api/quan-ly/tai-khoan` (`GET`, `POST`, `PATCH /{maTK}/khoa-mo`, `PATCH /{maTK}/cap-lai-mk`), `GET/PUT /api/quan-ly/tham-so` và `GET /api/quan-ly/nhat-ky`.                                                                               |
| Tạo mới | `frontend/src/pages/manager/ManagerSystemPage.jsx`                                | Màn hình `MH15` nâng cấp từ `quan-ly-tai-khoan.html` với 3 Tab gọn gàng: (1) **Tài khoản hệ thống** (lọc vai trò, tạo TK nhân sự, khóa/mở, cấp lại MK); (2) **Tham số cấu hình (`TS01`–`TS10`)**; (3) **Nhật ký kiểm toán (`NHATKY`)**.   |
| Tạo mới | `backend/src/test/java/com/anh10/karaoke/ManagerSystemTest.java`                  | Test `MockMvc`: tạo trùng `tenDangNhap` hoặc trùng `maNV` bị `400` (RB01, RB02); Quản lý tự khóa chính mình bị `400`; khóa `nhanvien2` làm token đang hoạt động của `nhanvien2` nhận `401` ngay lập tức; cập nhật `TS06` ghi chuẩn bản ghi `NHATKY`. |

### Kiểm thử & Chạy Demo

- **JUnit 5 + MockMvc:** Chạy `ManagerSystemTest` xác minh thu hồi phiên tức thì và kiểm tra RB01, RB02.
- **Chạy Demo:** Đăng nhập `nhanvien2` ở trình duyệt B, đăng nhập `quanly` ở trình duyệt A → Quản lý bấm `🔒 Khóa` `nhanvien2` → chỉ 4 giây sau trình duyệt B tự động văng về màn hình đăng nhập; mở Tab Nhật ký thấy dòng log `KHOA_TAI_KHOAN` vừa ghi.

---

## PHẦN 20: Báo cáo Thống kê Doanh thu / Dịch vụ / Tồn kho, Xuất Excel (`.xlsx`) / PDF (`.pdf`) / CSV & Kiểm thử Hồi quy End-to-End (`MH16`)

- **Tên chức năng:** Màn hình Báo cáo thống kê `MH16` dành riêng cho **Quản lý** với 3 loại báo cáo chuyên sâu (**Doanh thu & Số giờ hát**, **Dịch vụ bán ra theo mặt hàng**, **Tình trạng tồn kho & Chi phí nhập hàng**) kèm biểu đồ thanh trực quan, xuất tệp **Excel (`.xlsx`)**, **PDF (`.pdf`)** và **CSV (`.csv` UTF-8 BOM)**, cùng bộ kiểm thử hồi quy End-to-End khép kín cả 3 vai trò.
- **Bảng CSDL / Màn hình:** `HOADON`, `CHITIETHOADON`, `DICHVU`, `PHIEUNHAPHANG`, `THAMSO` — `MH16` (`bao-cao.html`; chỉ `QUAN_LY`).

### Mô tả chức năng & Workflow chi tiết

Phần cuối cùng hoàn thiện bức tranh điều hành kinh doanh cho Quản lý trên `bao-cao.html` (`MH16`) và kiểm định toàn bộ 30 bảng của dự án:

- **3 chế độ phân tích dữ liệu thực theo kỳ (`tuNgay → denNgay`, kiểm tra `denNgay >= tuNgay`):**
  1. **`REVENUE` (Doanh thu & Số giờ hát):** Tổng hợp từ các `HOADON` đã thanh toán trong kỳ: 4 thẻ KPI (*Tổng doanh thu thực thu*, *Tổng số giờ hát làm tròn 15p*, *Doanh thu dịch vụ*, *Doanh thu TB / hóa đơn*), biểu đồ ngang so sánh doanh thu theo từng Loại phòng (`Nhỏ`, `Thường`, `Lớn`, `VIP`) và bảng chi tiết từng hóa đơn.
  2. **`SERVICES` (Dịch vụ bán ra theo mặt hàng):** Tổng hợp từ `CHITIETHOADON` (`loaiChiTiet == 'DICH_VU'`): 4 thẻ KPI (*Số mặt hàng phát sinh bán*, *Tổng sản lượng bán*, *Tổng doanh thu dịch vụ*, *Món bán chạy nhất*), biểu đồ xếp hạng doanh thu theo món và bảng chi tiết sản lượng.
  3. **`INVENTORY` (Tình trạng tồn kho & Nhập hàng):** Tổng hợp từ `DICHVU` và các `PHIEUNHAPHANG` có `TrangThai == 'Đã nhập kho'` trong kỳ: 4 thẻ KPI (*Tổng mặt hàng quản lý*, *Số mặt hàng tồn thấp/hết `<= TS10`*, *Số phiếu đã duyệt nhập kho*, *Tổng chi phí nhập hàng*), biểu đồ mức tồn kho (tự đổi màu cam/đỏ cho món `<= TS10`) và bảng cảnh báo tồn kho.
- **Xuất báo cáo đa định dạng:** Hỗ trợ tải về máy cả 3 định dạng chuẩn văn phòng: `.xlsx` (Apache POI có định dạng tiền tệ VNĐ & header màu Navy), `.pdf` (OpenPDF nhúng font Unicode tiếng Việt chuẩn dấu) và `.csv` (kèm BOM `\uFEFF` mở trực tiếp bằng Microsoft Excel không lỗi font).

**Workflow Xem & Xuất Báo cáo Thống kê (`MH16`):**

1. Quản lý mở `/bao-cao` (mặc định khoảng 30 ngày gần nhất tính đến `Hôm nay`) → chọn loại báo cáo (`REVENUE` / `SERVICES` / `INVENTORY`) và khoảng ngày → bấm **`📊 Xem báo cáo`** → gọi `GET /api/quan-ly/bao-cao?loai=&tuNgay=&denNgay=`.
2. Nếu khoảng thời gian không có phát sinh dữ liệu (nhánh ngoại lệ chuẩn đặc tả UC `BaoCaoThongKe`), giao diện ẩn vùng biểu đồ và hiển thị cảnh báo vàng `📭 Không có dữ liệu trong khoảng thời gian đã chọn`.
3. Quản lý bấm **`📥 Xuất Excel`**, **`📄 Xuất PDF`** hoặc **`📥 Xuất CSV`** → gọi `GET /api/quan-ly/bao-cao/export?loai=&format=xlsx|pdf|csv&tuNgay=&denNgay=` tải tệp báo cáo về máy.

### Danh sách file thay đổi / tạo mới

| Loại     | Đường dẫn file                                                            | Mô tả chi tiết chức năng từng file                                                                                                                                                                                                                                                                                                                                                                                                            |
| :-------- | :---------------------------------------------------------------------------- | :-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Sửa      | `backend/pom.xml`                                                           | Khai báo `org.apache.poi:poi-ooxml` (xuất báo cáo Excel `.xlsx`) và `com.github.librepdf:openpdf` (xuất Hóa đơn PDF ở Phần 16 và Báo cáo PDF tiếng Việt ở Phần 20).                                                                                                                                                                                                                                                         |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/dto/ReportResponseDto.java`        | DTO trả dữ liệu báo cáo thống nhất cho cả 3 chế độ gồm `loaiBaoCao`, `tuNgay`, `denNgay`, `coDuLieu` (boolean), danh sách 4 thẻ `kpis`, danh sách `chartItems` (`label`, `value`, `percent`, `isWarning`) và các dòng `tableRows`.                                                                                                                                                                          |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/service/BaoCaoThongKeService.java` | Service tổng hợp số liệu `REVENUE`, `SERVICES`, `INVENTORY` (chỉ tính các `PhieuNhapHang` đã được Quản lý duyệt `Đã nhập kho`, không tính phiếu `Chờ duyệt`/`Từ chối`), cùng bộ kết xuất `exportExcel`, `exportPdf` và `exportCsv` (`\uFEFF` UTF-8).                                                                                                                                            |
| Tạo mới | `backend/src/main/java/com/anh10/karaoke/controller/BaoCaoController.java`  | Gắn `@RequireRoles({"QUAN_LY"})`, mở `GET /api/quan-ly/bao-cao` và `GET /api/quan-ly/bao-cao/export` trả `ResponseEntity<byte[]>` kèm `Content-Disposition: attachment`.                                                                                                                                                                                                                                                             |
| Tạo mới | `frontend/src/api/baoCaoApi.js`                                             | Module gọi API lấy dữ liệu thống kê và tải file báo cáo nhị phân (`responseType: 'blob'`) cho `.xlsx`, `.pdf`, `.csv`.                                                                                                                                                                                                                                                                                                          |
| Tạo mới | `frontend/src/pages/manager/ManagerReportsPage.jsx`                         | Màn hình `MH16` chuẩn `bao-cao.html`: Bộ lọc 3 loại báo cáo & khoảng ngày + 4 thẻ KPI + Khung 2 cột (Biểu đồ thanh ngang Cinema Navy có tô màu cảnh báo tồn kho thấp & Bảng chi tiết số liệu) + Cụm nút Xuất Excel / PDF / CSV / In báo cáo.                                                                                                                                                                     |
| Tạo mới | `backend/src/test/java/com/anh10/karaoke/ReportAndFullE2ETest.java`         | Test `MockMvc` tổng kết End-to-End: kiểm tra lỗi `denNgay < tuNgay` trả `400`; khoảng ngày rỗng trả `coDuLieu = false`; xuất `.xlsx`/`.pdf`/`.csv` trả HTTP `200` với `byte.length > 0`; và chạy 1 kịch bản E2E xuyên suốt cả 3 vai trò từ Đặt phòng → Nhận phòng sinh mã phiên → Gọi món → Khiếu nại 2 bước → Thanh toán → Nhập kho 2 bước → Báo cáo doanh thu khớp từng đồng! |

### Kiểm thử & Chạy Demo Tổng kết Toàn Dự án

- **JUnit 5 + MockMvc:** Chạy toàn bộ test suite (`.\mvnw.cmd test`) xác nhận 100% test của cả 20 phần đều xanh (`Failures: 0, Errors: 0`).
- **Kịch bản Chạy Demo Tổng kết End-to-End (1 vòng khép kín 3 vai trò — đúng phân quyền mới):**
  1. **Khách hàng (`MH01` → `MH03`):** Tra cứu lưới 10 phòng → Đăng nhập SĐT → Đặt phòng trực tuyến (`Chờ xác nhận`).
  2. **Nhân viên (`MH07` → `MH06`):** Xem lịch đặt Tab 3 mặc định **Hôm nay (`Today`)** & thử chọn phòng trên Lưới màu Tab 1 → Qua Tab 2 xác nhận phiếu online → Vào Sơ đồ phòng nhận khách mở phòng, sinh **Mã phiên phòng** mới.
  3. **Khách tại phòng & Nhân viên (`MH04` → `MH08`):** Khách dùng Mã phiên phòng gọi thêm đồ ăn/thức uống → Nhân viên duyệt đơn món, hệ thống kiểm tra và trừ tồn kho tự động.
  4. **Phối hợp Khiếu nại & Thu tiền (`MH09` → `MH10` → `MH09`):** Khách thắc mắc số lượng món → Nhân viên gửi phiếu khiếu nại lên Quản lý (nút thu tiền tạm khóa) → **Quản lý** vào `MH10` chấp nhận điều chỉnh & hoàn tồn kho (không có nút lập hóa đơn) → **Nhân viên** thu tiền, in Hóa đơn PDF, hệ thống cộng điểm thành viên và chuyển phòng về `Trống`.
  5. **Phối hợp Kho & Báo cáo Quản lý (`MH11` → `MH12` → `MH16`):** Nhân viên lập phiếu yêu cầu nhập bổ sung mặt hàng hết tồn (`Chờ duyệt`) → **Quản lý** vào `MH12` phê duyệt cộng tồn kho ngay → Mở `MH16` xem biểu đồ doanh thu/tồn kho mới nhất và xuất file Báo cáo Excel & PDF.
