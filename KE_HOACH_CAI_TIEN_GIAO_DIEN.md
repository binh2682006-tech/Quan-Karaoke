# Kế hoạch Cải tiến Giao diện — Karaoke Xuân Huy

> **Mục tiêu:** Giữ nguyên **tone vũ trụ (Cosmic Navy)** mà nhóm yêu thích, nhưng nâng cấp tổng thể cho **hiện đại, thoáng và tinh tế hơn**: giảm mật độ chữ trên mỗi màn hình, gỡ bỏ cảm giác "hộp lồng hộp" máy móc, và cố định **lưới phòng 3–4 phòng/hàng** để nội dung từng thẻ không bao giờ chen chúc.
> **Ràng buộc:** Giữ nguyên toàn bộ API, routing, logic nghiệp vụ 3 vai trò (`KHACH_HANG`, `NHAN_VIEN`, `QUAN_LY`) và 16 màn hình (`MH01`–`MH16`).

---

## 1. Chẩn đoán hiện trạng (từ code thực tế)

| Vấn đề                                | Biểu hiện cụ thể                                                                                                                                                                                                                                              | Tác động                                                                                                |
| :--------------------------------------- | :---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | :--------------------------------------------------------------------------------------------------------- |
| **Lưới phòng quá chật**       | `room-tile-grid` dùng `repeat(auto-fill, minmax(150px, 1fr))` nên trên màn hình lớn tự dồn 5–6 thẻ/hàng; nội dung mã phòng, tên, badge trạng thái, sức chứa và giá bị bó sát.                                                         | Khó đọc nhanh, chữ dễ xuống dòng xấu, thiếu khoảng thở.                                         |
| **Nội dung một màn quá dày**  | `HomeLookupPage.jsx` (`MH01`) dồn Hero + KPI + tìm kiếm + tab + legend + lưới phòng + panel chi tiết cùng lúc. `StaffBillingPage.jsx` (894 dòng) và `RoomMapPage.jsx` (542 dòng) ghép nhiều khối nghiệp vụ trên một luồng cuộn dài. | Người dùng khó xác định điểm nhìn chính, phải cuộn và lọc mắt liên tục.                  |
| **Hộp lồng hộp (Nested boxes)** | `.card` có viền & nền riêng rồi lồng tiếp `.table-wrap`, `.room-detail-panel`, `.invoice-paper`, `.demo-role-box` đều có viền.                                                                                                               | Cảm giác nặng nề, chia cắt thị giác vụn vặt và tốn diện tích ngang.                           |
| **Bố cục máy móc**             | Nhiều màn lặp lại một khuôn cứng: `card-header` → `tab-bar` → `table-wrap` / `grid-4`. Topbar cũ chứa quá nhiều thông tin tĩnh và dropdown demo.                                                                                          | Thiếu nhịp điệu hiện đại giữa Cổng Khách (mời gọi) và Cổng Nội bộ (sắc nét, hiệu quả). |
| **Icon chưa đồng nhất**        | Một số trang nội bộ/quản lý vẫn còn emoji thay vì dùng bộ `lucide-react` đã cài sẵn.                                                                                                                                                             | Lệch nét và màu sắc giữa các hệ điều hành, giảm vẻ hiện đại.                               |

---

## 2. Định hướng thẩm mỹ: Modern Cosmic Navy (Tone Vũ Trụ Hiện Đại)

Giữ bản sắc **xanh đêm vũ trụ**, nhưng xử lý tinh tế hơn theo hướng **sâu, sạch, ít viền, ánh nhấn tiết chế**:

| Token                                               | Giá trị                                               | Vai trò                                                                                        |
| :-------------------------------------------------- | :------------------------------------------------------ | :---------------------------------------------------------------------------------------------- |
| `--bg-canvas`                                     | `#070B14`                                             | Nền không gian sâu (deep space)                                                              |
| `--bg-surface`                                    | `#0D1426`                                             | Bề mặt khu vực chính                                                                        |
| `--bg-surface-2`                                  | `#141F38`                                             | Hover, header phụ, control thứ cấp                                                           |
| `--bg-surface-hover`                              | `#1B294A`                                             | Trạng thái rê chuột trên card / tile                                                       |
| `--bg-input`                                      | `#090F1E`                                             | Ô nhập liệu sạch, tương phản tốt                                                        |
| `--primary`                                       | `#3B82F6`                                             | Hành động chính (1 CTA nổi bật / khu vực)                                                |
| `--primary-hover`                                 | `#2563EB`                                             | Hover CTA chính                                                                                |
| `--accent` / `--accent-text`                    | `#38BDF8` / `#7DD3FC`                               | Điểm nhấn xanh thiên hà (link, tab active, selected ring)                                  |
| `--accent-soft`                                   | `rgba(56, 189, 248, 0.14)`                            | Nền dịu cho mục đang chọn                                                                  |
| `--text-main` / `--text-muted` / `--text-dim` | `#F1F5F9` / `#CBD5E1` / `#94A3B8`                 | 3 tầng phân cấp chữ rõ ràng (WCAG AA)                                                     |
| `--border` / `--border-strong`                  | `rgba(148,163,184,0.14)` / `rgba(148,163,184,0.28)` | Viền mảnh, thoáng hơn hẳn bản cũ                                                         |
| Trạng thái phòng                                 | Chấm màu + nền dịu 12%                              | Trống `#10B981` • Đang hát `#3B82F6` • Đang dọn `#F59E0B` • Bảo trì `#94A3B8` |

**Nguyên tắc làm web hiện đại hơn (tránh "neon rối mắt"):**

- **Không** đổ gradient cầu vồng hay glow phát sáng tràn lan. Chỉ dùng 1 lớp gradient vũ trụ rất nhẹ ở Hero banner (`#111D38 → #090F1E`) và focus ring xanh dương/cyan mảnh khi chọn.
- **Khai báo độ sâu 1 lần:** mỗi khối chỉ dùng *hoặc* viền mảnh *hoặc* chênh nền/bóng đổ nhẹ — không lồng nhiều tầng viền bên trong nhau.
- **Typography:** giữ **Be Vietnam Pro** (400/500/600/700) + `tabular-nums` cho mọi con số (giá tiền, giờ hát, mã phòng, KPI).
- **Icon:** dùng 100% `lucide-react` đồng nhất kích thước `16–18px`, `strokeWidth={1.75}`.

---

## 3. Quy chuẩn lưới phòng mới (3–4 phòng / hàng)

Áp dụng thống nhất cho mọi nơi có thẻ phòng (`MH01`, `MH06`) để **nội dung không bao giờ chen nhau**:

| Kích thước màn hình      |                  `MH01` (có panel chi tiết bên phải)                  | `MH06` Sơ đồ phòng (chế độ rộng / full) | Khoảng cách (`gap`) | Padding thẻ |
| :---------------------------- | :--------------------------------------------------------------------------: | :-----------------------------------------------: | :---------------------: | :-----------: |
| Desktop lớn (`≥ 1440px`)  | **3 cột** (hoặc **4 cột** nếu chuyển chi tiết sang Drawer) |                 **4 cột**                 |   `16px`–`18px`   | `18px 16px` |
| Laptop (`1024px – 1439px`) |                               **3 cột**                               |                 **3 cột**                 |        `16px`        |   `16px`   |
| Tablet (`640px – 1023px`)  |                               **2 cột**                               |                 **2 cột**                 |        `14px`        |   `16px`   |
| Mobile (`< 640px`)          |                               **1 cột**                               |                 **1 cột**                 |        `12px`        |   `14px`   |

**Giới hạn thông tin bên trong 1 thẻ phòng (tối đa 3 tầng):**

1. **Hàng trên:** Mã phòng đậm (`P05`, `VIP02`) + chấm trạng thái gọn.
2. **Hàng giữa:** Tên phòng + nhãn trạng thái dịu.
3. **Hàng dưới (ngăn bằng khoảng trống hoặc 1 đường kẻ mảnh):** Loại phòng • Sức chứa (trái) và Đơn giá ngắn gọn `150k/h` (phải).

> Mọi thông tin dài hơn (khách hiện tại, mã phiên, giờ vào/ra, lịch đặt sắp tới, nút hành động) **chỉ hiển thị ở panel chi tiết bên phải / Drawer** khi người dùng bấm chọn phòng.

---

## 4. Lộ trình thực hiện theo 5 giai đoạn

### Giai đoạn 1 — Nền móng Design System & Khung Layout *(Đã áp dụng nền, cần giữ & chuẩn hóa màu Cosmic)*

- Nạp font `Be Vietnam Pro` trong [index.html](<file:///c:/Users/win11/Desktop/2026-2027/Phân%20tích%20hướng%20đối%20tượng/Quán%20Karaoke%20Xuân%20Huy/frontend/index.html>).
- Chuẩn hóa biến màu **Modern Cosmic Navy** trong [index.css](<file:///c:/Users/win11/Desktop/2026-2027/Phân%20tích%20hướng%20đối%20tượng/Quán%20Karaoke%20Xuân%20Huy/frontend/src/index.css>), làm phẳng `.card`, `.table-wrap`, `.badge`, `.alert`.
- Giữ khung [CustomerLayout.jsx](<file:///c:/Users/win11/Desktop/2026-2027/Phân%20tích%20hướng%20đối%20tượng/Quán%20Karaoke%20Xuân%20Huy/frontend/src/components/layout/CustomerLayout.jsx>) thoáng và [InternalLayout.jsx](<file:///c:/Users/win11/Desktop/2026-2027/Phân%20tích%20hướng%20đối%20tượng/Quán%20Karaoke%20Xuân%20Huy/frontend/src/components/layout/InternalLayout.jsx>) gọn (sidebar `236px`, topbar `60px`, switcher vai trò demo thu xuống footer).

### Giai đoạn 2 — Cổng Khách hàng & Đăng nhập (`MH01`–`MH05`)

- **`MH01` ([HomeLookupPage.jsx](<file:///c:/Users/win11/Desktop/2026-2027/Phân%20tích%20hướng%20đối%20tượng/Quán%20Karaoke%20Xuân%20Huy/frontend/src/pages/customer/HomeLookupPage.jsx>)):**
  - Chuyển `.room-tile-grid` từ `auto-fill minmax(150px, 1fr)` sang **3 cột cố định** trên desktop (hoặc 4 cột khi không mở panel chi tiết), tăng padding thẻ và khoảng cách giữa các hàng.
  - Giữ Hero gọn, chỉ số trống/đang phục vụ hiển thị thoáng không đóng nhiều lớp hộp.
- **`MH02` ([LoginPage.jsx](<file:///c:/Users/win11/Desktop/2026-2027/Phân%20tích%20hướng%20đối%20tượng/Quán%20Karaoke%20Xuân%20Huy/frontend/src/pages/auth/LoginPage.jsx>)):**
  - Giữ bố cục 2 cột thoáng, tài khoản demo dạng chip gọn bên dưới nút đăng nhập.
  - Bổ sung thông báo rõ hơn nếu không kết nối được Backend (`localhost:8080`) hoặc lỗi CORS.
- **`MH03`–`MH05` (`CustomerBookingPage`, `CustomerOrderPage`, `CustomerHistoryPage`):**
  - Rà lại khoảng cách form, bỏ viền lồng viền, làm rõ bước chính trên mỗi trang.
  - Thống nhất hiển thị Mã phiên phòng dạng thẻ gọn, dễ copy/đọc nhanh.

### Giai đoạn 3 — Vận hành cốt lõi của Nhân viên (`MH06`–`MH09`, `MH11`)

- **`MH06` ([RoomMapPage.jsx](<file:///c:/Users/win11/Desktop/2026-2027/Phân%20tích%20hướng%20đối%20tượng/Quán%20Karaoke%20Xuân%20Huy/frontend/src/pages/internal/RoomMapPage.jsx>)):**
  - Cố định lưới phòng **3 cột trên laptop (`1024–1439px`) / 4 cột trên màn lớn (`≥1440px`)** để từng phòng có đủ không gian hiển thị mã, tên, sức chứa và trạng thái.
  - Dùng full viền mảnh + nền tint dịu (và chấm màu góc trên) thay vì dải sọc lệch một bên; chỉ hiển thị thao tác hợp lệ theo trạng thái trong panel chi tiết.
- **`MH07` (`StaffBookingPage.jsx`):**
  - Làm thoáng lưới khung giờ `InteractiveRoomSlotGrid.jsx`, legend gọn đúng 1 hàng.
- **`MH08` (`StaffServiceOrderPage.jsx`):**
  - Bố cục 2 cột cân đối: **Menu dịch vụ** bên trái (dễ bấm) — **Đơn hiện tại** bên phải cố định (có cảnh báo tồn kho tinh tế ngay tại dòng món).
- **`MH09` ([StaffBillingPage.jsx](<file:///c:/Users/win11/Desktop/2026-2027/Phân%20tích%20hướng%20đối%20tượng/Quán%20Karaoke%20Xuân%20Huy/frontend/src/pages/internal/StaffBillingPage.jsx>)):**
  - Tách **"Lịch sử hóa đơn"** sang **Tab riêng** để màn thu tiền gọn đúng 1 màn hình: Chọn phòng → Hóa đơn tạm tính sạch → Thanh toán (Tiền mặt / VietQR).

### Giai đoạn 4 — Phân hệ Quản lý & Báo cáo (`MH10`, `MH12`–`MH16`)

- **`MH10` (`ManagerComplaintPage.jsx`) & `MH12` (`ManagerImportApprovalPage.jsx`):**
  - Chuyển sang bố cục **Master–Detail**: danh sách phiếu bên trái (dễ quét trạng thái), vùng thẩm định/duyệt bên phải (ít phải mở modal).
- **`MH13` (`ManagerRoomsPage.jsx`), `MH14` (`ManagerServicesPage.jsx`), `MH15` (`ManagerSystemPage.jsx`):**
  - Bảng phẳng padding thoáng (`12px 16px`), bỏ viền kép; form Thêm/Sửa mở bằng **Drawer trượt bên phải** thay vì nhồi lên đầu trang.
- **`MH16` (`ManagerReportsPage.jsx`):**
  - Tối đa 3–4 KPI lớn, thoáng trên 1 hàng; bộ lọc ngày gọn; gom nút xuất Excel/PDF/CSV gọn gàng.

### Giai đoạn 5 — Hoàn thiện, Responsive & Kiểm chứng

- Thay nốt emoji còn sót ở các trang nội bộ/quản lý bằng `lucide-react`.
- Kiểm tra lưới phòng **3–4 cột (desktop) / 2 cột (tablet) / 1 cột (mobile)** ở `1440px`, `1280px`, `768px`, `390px`.
- Kiểm tra `@media print` cho hóa đơn trên `MH09`.
- Kiểm tra độ tương phản chữ/nền (WCAG AA ≥ 4.5:1), focus ring bàn phím, hover/disabled/empty/loading states.
- Chạy `npm.cmd run build` và chụp ảnh màn hình từng nhóm trang để rà lần cuối.

---

## 5. Điểm chốt trước khi triển khai tiếp

1. **Lưới phòng `MH01` (có panel chi tiết bên phải):** giữ cố định **3 cột** trên desktop (nhìn rất thoáng) hay muốn **4 cột** và đẩy chi tiết phòng sang Drawer bật ra khi bấm? - 4 cột và đẩy chi tiết qua
2.
