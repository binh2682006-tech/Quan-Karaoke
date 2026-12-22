# Hệ thống Quản lý & Đặt phòng Quán Karaoke Xuân Huy

> **Nhóm thực hiện:** ANH10 — Môn Phân tích Thiết kế Hướng đối tượng (2026–2027)
> **Phạm vi:** 30 bảng CSDL MySQL, 16 màn hình (`MH01`–`MH16`), 10 tham số vận hành động (`TS01`–`TS10`), phân tách chặt 3 vai trò (`Khách hàng`, `Nhân viên`, `Quản lý`) trên 2 cổng giao diện tông màu **Cinema Navy**.

---

## 1. Công nghệ sử dụng

| Thành phần         | Công nghệ / Thư viện                                                                                                                                                    |
| :------------------- | :-------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Backend**    | Spring Boot `4.2.0` (Java 21, Maven), Spring Web MVC, Spring Data JPA, Spring Validation, `spring-security-crypto` (BCrypt), Spring Scheduling (`@Scheduled`), Lombok |
| **Database**   | MySQL `8.4` + phpMyAdmin `5` (Docker Compose, `utf8mb4_unicode_ci`, múi giờ `+07:00`)                                                                             |
| **Frontend**   | React `19` + Vite `8` + Tailwind CSS `v4` + Lucide Icons + `react-router-dom` + `axios`                                                                           |
| **Xuất tệp** | **OpenPDF** (Hóa đơn PDF & Báo cáo PDF), **Apache POI** (`.xlsx`), **CSV UTF-8 BOM**                                                               |
| **Kiểm thử** | JUnit 5 + Spring Boot MockMvc + H2 in-memory (20 test class / 76 test cases)                                                                                                |

---

## 2. Cấu trúc thư mục

```text
Quán Karaoke Xuân Huy/
├── backend/                     # Mã nguồn Spring Boot (com.anh10.karaoke) — 30 JPA Repository
├── frontend/                    # Ứng dụng React + Vite (16 màn hình MH01–MH16)
├── web-karaoke-xuan-huy/        # Bản prototype giao diện HTML/CSS/JS gốc (16 trang)
├── Kế hoạch/
│   ├── báo cáo.docx             # Báo cáo PTTKHĐT (đã rà soát & đánh dấu sửa đổi chữ đỏ)
│   ├── SoDoHoatDong/            # 12 file .drawio (6 sơ đồ hoạt động + 6 sơ đồ quy trình 2.1.2)
│   └── SoDoUML/                 # 27 file .drawio (Use Case, Lớp phân tích, Lớp thiết kế, Mục 3.5)
├── docker-compose.yml           # Cấu hình MySQL 8.4 & phpMyAdmin
├── KE_HOACH_XAY_DUNG_20_PHAN.md # Kế hoạch xây dựng chi tiết 20 phần (đã hoàn thành 20/20)
└── README.md
```

---

## 3. Phân quyền 3 Vai trò & 16 Màn hình (`MH01`–`MH16`)

### Cổng Khách hàng (Top Navbar)

|   Mã   | Đường dẫn          | Chức năng chính                                                                                           |
| :------: | :--------------------- | :----------------------------------------------------------------------------------------------------------- |
| `MH01` | `/`                  | Trang chủ & Tra cứu (Lưới 10 phòng, Bảng giá khung giờ, Thực đơn dịch vụ)                       |
| `MH02` | `/dang-nhap`         | Đăng nhập Khách (SĐT) • Đăng ký Thành viên mới • Đăng nhập Nội bộ                          |
| `MH03` | `/khach-dat-phong`   | Đặt phòng trực tuyến (mặc định Online, kiểm tra chống trùng lịch)                                |
| `MH04` | `/khach-goi-dich-vu` | Gọi dịch vụ tại phòng đang hát (**khóa xác thực Chủ phòng hoặc Mã phiên `P05-8421`**) |
| `MH05` | `/khach-lich-su`     | Phiếu của tôi (Hạng/Điểm tích lũy, Banner Mã phiên phòng, Hủy phiếu chờ xác nhận)            |

### Cổng Nội bộ — Nhân viên (`NHAN_VIEN`)

|   Mã   | Đường dẫn    | Chức năng chính                                                                                                          |
| :------: | :--------------- | :-------------------------------------------------------------------------------------------------------------------------- |
| `MH06` | `/so-do-phong` | Sơ đồ lưới 10 phòng — Nhận/mở phòng (sinh Mã phiên 4 số), dọn phòng                                          |
| `MH07` | `/dat-phong`   | Đặt phòng 3 Tab: (1) Lập phiếu & Lưới màu 10 phòng • (2) Duyệt phiếu chờ • (3) Lịch theo ngày               |
| `MH08` | `/goi-dich-vu` | Duyệt đơn gọi món, cảnh báo tồn kho (`TS10`), ghi phiếu trực tiếp (khóa chống âm kho)                       |
| `MH09` | `/thanh-toan`  | Tính tiền (làm tròn `TS01`=15p, hệ số khung giờ, ưu đãi, trừ cọc), gửi khiếu nại, thu Mặt/VietQR & in PDF |
| `MH11` | `/nhap-hang`   | Kiểm nhận hàng NCC & lập phiếu yêu cầu nhập kho (`Chờ duyệt` — chưa cộng tồn kho)                           |

### Cổng Nội bộ — Quản lý (`QUAN_LY`)

|   Mã   | Đường dẫn          | Chức năng chính                                                                                                |
| :------: | :--------------------- | :---------------------------------------------------------------------------------------------------------------- |
| `MH06` | `/so-do-phong`       | Sơ đồ lưới 10 phòng ở chế độ **Giám sát Chỉ xem (Read-Only)**                                  |
| `MH10` | `/quan-ly-khieu-nai` | Thẩm định khiếu nại 2 bước (điều chỉnh SL/giờ ra & hoàn tồn kho — **không lập hóa đơn**) |
| `MH12` | `/quan-ly-duyet-kho` | Phê duyệt (cộng tồn kho ngay) hoặc Từ chối kèm lý do (**không tự lập phiếu**)                  |
| `MH13` | `/quan-ly-phong`     | Quản lý danh mục Phòng hát (thêm, sửa loại, sức chứa, giá giờ, bảo trì)                             |
| `MH14` | `/quan-ly-dich-vu`   | Quản lý danh mục Dịch vụ (thêm, sửa đơn giá, mở bán / ngừng bán)                                    |
| `MH15` | `/quan-ly-tai-khoan` | Tài khoản nhân sự (khóa phiên tức thì), Tham số động (`TS01`–`TS10`) & Nhật ký kiểm toán      |
| `MH16` | `/bao-cao`           | Báo cáo Doanh thu / Dịch vụ / Tồn kho & Xuất **Excel (`.xlsx`) / PDF (`.pdf`) / CSV (`.csv`)**  |

---

## 4. Hướng dẫn cài đặt & chạy dự án

### Yêu cầu môi trường

- **Docker Desktop** (để chạy MySQL 8.4 & phpMyAdmin)
- **Java 21+** (đã kèm sẵn Maven Wrapper `mvnw.cmd`)
- **Node.js 18+** & npm

### Bước 1: Khởi chạy Database (Docker)

Mở Docker Desktop, sau đó tại thư mục gốc dự án chạy:

```powershell
docker compose up -d
```

- **MySQL:** `localhost:3306` — DB: `karaoke_xuan_huy` — User: `karaoke` / Pass: `karaoke123` (Root: `root` / `root123`)
- **phpMyAdmin:** `http://localhost:8081`

### Bước 2: Chạy Backend (Spring Boot)

```powershell
cd backend
.\mvnw.cmd package -DskipTests
java -jar target\karaoke-xuan-huy-0.0.1-SNAPSHOT.jar
```

> **Lưu ý Windows (đường dẫn có dấu tiếng Việt):** Nên đóng gói `.jar` rồi chạy bằng đường dẫn tương đối như trên (hoặc chạy trực tiếp `KaraokeApplication.java` trong IDE) thay vì `.\mvnw.cmd spring-boot:run`, vì khi Maven fork `java.exe` với classpath chứa ký tự Unicode (`ư, ớ, đ, ố, ợ`) trên codepage mặc định có thể gây lỗi `ClassNotFoundException: com.anh10.karaoke.KaraokeApplication`.

Backend chạy tại `http://localhost:8080`. Khi khởi động lần đầu, `DataSeeder` tự động nạp dữ liệu mẫu idempotent (10 phòng, 10 dịch vụ, 10 tham số `TS01`–`TS10`, 8 tài khoản, phiên phòng, đơn dịch vụ, khiếu nại, hóa đơn và 6 phiếu nhập kho).

### Bước 3: Chạy Frontend (React + Vite)

Mở một terminal mới:

```powershell
cd frontend
npm.cmd install
npm.cmd run dev
```

Mở trình duyệt tại `http://localhost:5173`.

### Chạy kiểm thử & Build

```powershell
# Chạy toàn bộ 20 bộ test Backend (dùng H2 in-memory, không cần bật Docker)
cd backend
.\mvnw.cmd clean test

# Build bản production Frontend
cd frontend
npm.cmd run build
```

---

## 5. Tài khoản Demo mặc định

Mật khẩu chung cho tất cả tài khoản mẫu: **`123456`**

| Cổng đăng nhập | Tài khoản    | Vai trò / Hạng                                                                | Trạng thái                             |
| :----------------- | :------------- | :------------------------------------------------------------------------------ | :--------------------------------------- |
| Nội bộ           | `quanly`     | Quản lý (`NV01` — Nguyễn Xuân Huy)                                       | Hoạt động                             |
| Nội bộ           | `nhanvien`   | Nhân viên (`NV02` — Phạm Thái Tùng)                                     | Hoạt động                             |
| Nội bộ           | `nhanvien2`  | Nhân viên (`NV03` — Vũ Đức Huy)                                         | Hoạt động                             |
| Nội bộ           | `nhanvien3`  | Nhân viên (`NV04`)                                                          | Đã khóa *(demo chặn đăng nhập)* |
| Khách hàng       | `0988123456` | Hạng Vàng (`TV-0345`, đang hát `P05` — Mã phiên `P05-8421`)        | Hoạt động                             |
| Khách hàng       | `0912345678` | Hạng Bạc (`TV-0102`, đang hát `VIP02` — Mã phiên `VIP02-3915`)     | Hoạt động                             |
| Khách hàng       | `0909888777` | Hạng Thường (`TV-0088`, đang hát `VIP03` — Mã phiên `VIP03-6204`) | Hoạt động                             |
| Khách hàng       | `0934555666` | Khách chưa có phòng *(demo nhập Mã phiên `P05-8421` để gọi món)* | Hoạt động                             |

---

## 6. Nghiệp vụ cốt lõi & Tham số động (`TS01`–`TS10`)

- **Khiếu nại 2 bước:** Nhân viên gửi khiếu nại trên `MH09` (tự động khóa tạm nút thu tiền) → Quản lý thẩm định trên `MH10` (chấp nhận điều chỉnh + hoàn tồn kho hoặc từ chối kèm lý do) → mở khóa để Nhân viên tính lại & thu tiền.
- **Nhập kho 2 bước:** Nhân viên lập phiếu `Chờ duyệt` trên `MH11` (chưa cộng kho) → Quản lý phê duyệt trên `MH12` (cộng tồn kho ngay) hoặc từ chối kèm lý do bắt buộc.
- **Tham số động chỉnh trực tiếp tại `MH15`:**
  - `TS01 = 15`: Bước làm tròn tiền giờ hát (phút)
  - `TS02 = 15`: Thời gian giữ phòng đặt trước tối đa (phút)
  - `TS03 = 1.20` / `TS04 = 1.35`: Hệ số giá giờ cao điểm / cuối tuần
  - `TS05 = 5` / `TS06 = 10`: % giảm giá hạng Bạc / Vàng
  - `TS07 = 10000`: Số tiền quy đổi 1 điểm tích lũy (VNĐ)
  - `TS08 = 50` / `TS09 = 150`: Mốc điểm tự động nâng hạng Bạc / Vàng
  - `TS10 = 5`: Ngưỡng cảnh báo tồn kho thấp
