# Kế hoạch Đồng bộ & Hiện đại hóa Giao diện Showcase (Cosmic Navy) — v5 (Freebuff 1-Hour Brief)

> **Định hướng:** Giữ bố cục & cách dẫn mắt của mẫu **NộiThất** (header căn giữa, tâm điểm Hero full-bleed rõ ràng, search pill hợp nhất, thẻ danh mục tối giản, ít viền, khoảng thở rộng) trên **tone Vũ Trụ (Cosmic Navy `#070B14` / `#0D1426` / `#141F38`, nhấn `#3B82F6` / `#38BDF8`)**.
> **Ràng buộc tuyệt đối:** KHÔNG thay đổi API contract, phân quyền 3 vai trò (`KHACH_HANG`, `NHAN_VIEN`, `QUAN_LY`), routing hay logic nghiệp vụ backend.

---

## 1. Bộ 5 ảnh banner quảng cáo đã tạo sẵn (KHÔNG chữ trong ảnh)

Tất cả ảnh nền đã được lưu sẵn tại `frontend/public/banners/` (tỉ lệ `16:9`, không chữ/logo, vùng giữa tối để đặt typography React sắc nét):

| # | Tệp ảnh (`publicPath`) | Eyebrow | Tiêu đề 2 tông (Trắng + **Cyan**) | Mô tả ngắn | CTA pill |
| :-: | :--- | :--- | :--- | :--- | :--- |
| 1 | `/banners/hero-01-welcome.jpg` | `KHÔNG GIAN ÂM NHẠC HIỆN ĐẠI` | Chào Mừng Tới **Xuân Huy** | Hệ thống 10 phòng hát từ ấm cúng đến VIP âm thanh chuẩn sân khấu — đặt phòng và gọi món trong vài giây. | `Đặt phòng ngay →` (`/khach-dat-phong`) |
| 2 | `/banners/hero-02-discount.jpg` | `ƯU ĐÃI GIỜ VÀNG ĐẦU TUẦN` | Giảm Giá **Đầu Tuần** | Ưu đãi khung giờ vàng buổi trưa (-10%) cùng chính sách tính giờ minh bạch theo mốc 15 phút. | `Xem bảng giá →` (`#tra-cuu`, tab `prices`) |
| 3 | `/banners/hero-03-group.jpg` | `TIỆC SINH NHẬT & HỌP MẶT` | Ưu Đãi **Nhóm Đông** | Phòng Lớn & VIP rộng rãi cho 15–25 khách, ưu đãi sinh nhật (-50.000đ) và nhóm đông (-80.000đ). | `Đặt phòng nhóm →` (`/khach-dat-phong?type=Lớn`) |
| 4 | `/banners/hero-04-combo.jpg` | `PHỤC VỤ TẬN PHÒNG` | Combo Đồ Ăn **& Thức Uống** | Khoai tây chiên, trái cây tươi, bia lạnh và trà đào cam sả — gọi nhanh qua mã phiên phòng ngay trên điện thoại. | `Gọi dịch vụ ngay →` (`/khach-goi-dich-vu`) |
| 5 | `/banners/hero-05-member.jpg` | `CHƯƠNG TRÌNH THÀNH VIÊN` | Tích Điểm **Lên Hạng** | Tự động nâng hạng từ Thường → Bạc (-5%) → Vàng (-10%) sau mỗi lần thanh toán hóa đơn. | `Xem quyền lợi →` (`/khach-lich-su`) |

### Yêu cầu kỹ thuật bắt buộc cho Hero Carousel (`HomeLookupPage.jsx`)
- **Tự động xoay vòng mỗi `3000ms` (3 giây)** qua 5 slide trên.
- **Tạm dừng (pause)** khi chuột hover vào Hero hoặc focus bàn phím đang nằm trong Hero; chạy lại khi rời chuột.
- **Hỗ trợ vuốt ngang (touch swipe)** trên mobile/tablet + nút mũi tên Trái/Phải + 5 thanh gạch chỉ báo (có thể kèm hiệu ứng progress mảnh chạy đúng 3s).
- **Preload** ảnh slide kế tiếp để không nhấp nháy trắng khi chuyển.
- **Lớp scrim tối Cosmic Navy** phủ lên ảnh:
  `linear-gradient(180deg, rgba(7,11,20,0.62) 0%, rgba(7,11,20,0.52) 48%, rgba(7,11,20,0.88) 100%)`
  đảm bảo chữ trắng & cyan luôn đạt tương phản WCAG AA ≥ 4.5:1 trên mọi ảnh.
- Chuyển slide bằng **crossfade mượt (`opacity` 0.55s ease)**, không giật layout.

---

## 2. Kết quả rà soát hiện trạng (`frontend/src/`)

| Hạng mục | Phát hiện thực tế trong code |
| :--- | :--- |
| **Inline styles quá nhiều** | >230 khối `style={{...}}` (`CustomerOrderPage`: 37, `StaffServiceOrderPage`: 35, `StaffBillingPage`: 32, `RoomMapPage`: 25, `LoginPage`: 21, `StaffBookingPage`: 20...). |
| **Emoji UI còn sót** | 15 emoji ở 7 trang nghiệp vụ: `StaffBookingPage` (4), `ManagerComplaintPage` (4), `StaffServiceOrderPage` (3), `CustomerOrderPage` (1), `RoomMapPage` (1), `StaffBillingPage` (1), `StaffImportRequestPage` (1). *(Giữ `ICON_MAP` trong `InternalLayout.jsx` vì backend trả emoji làm key).* |
| **Loading / Feedback thô** | Chỉ có chữ *"Đang tải..."*; thông báo thành công/lỗi đẩy toàn bộ bố cục nhảy xuống. |
| **Responsive Nội bộ** | Dưới `960px`, sidebar bị ép `position: static` thành khối dài trên đỉnh màn hình. |
| **Thiếu Footer Cổng Khách** | `CustomerLayout.jsx` kết thúc hơi cụt, chưa có footer thương hiệu. |
| **File quá dài** | `StaffBookingPage.jsx` (~1022 dòng) và `StaffBillingPage.jsx` (~894 dòng) khó bảo trì. |

---

## 3. Lộ trình thực hiện chi tiết (cho phiên làm việc 1 tiếng)

### Giai đoạn 1 — Hero 5 ảnh xoay 3s & Component dùng chung
1. Gắn **5 ảnh `/banners/hero-01..05.jpg`** vào `HERO_SLIDES` của [HomeLookupPage.jsx](file:///c:/Users/win11/Desktop/2026-2027/Phân%20tích%20hướng%20đối%20tượng/Quán%20Karaoke%20Xuân%20Huy/frontend/src/pages/customer/HomeLookupPage.jsx) với auto-rotate 3s, pause on hover, swipe mobile, crossfade mượt, scrim Cosmic Navy.
2. Tạo `components/common/ToastProvider.jsx` (toast nổi góc phải trên, tự ẩn 4s, có nút đóng & stacked gọn).
3. Tạo `components/common/Skeleton.jsx` (shimmer thẻ phòng, hàng bảng, KPI card theo Cosmic Navy).
4. Bổ sung CSS tiện ích trong [index.css](file:///c:/Users/win11/Desktop/2026-2027/Phân%20tích%20hướng%20đối%20tượng/Quán%20Karaoke%20Xuân%20Huy/frontend/src/index.css) để dọn inline style lặp (`stack`, `row-between`, `kv-row`, `kpi-grid`, `drawer-backdrop`, `drawer-panel`, `footer-shell`, `page-tabs`, `form-label`, `form-input`, `data-table`).
5. Thêm **Footer gọn** cho [CustomerLayout.jsx](file:///c:/Users/win11/Desktop/2026-2027/Phân%20tích%20hướng%20đối%20tượng/Quán%20Karaoke%20Xuân%20Huy/frontend/src/components/layout/CustomerLayout.jsx) (thương hiệu XuânHuy, hotline `1900 6868`, giờ mở cửa, link nhanh).
6. Thêm nút hamburger + **Drawer trượt ngang** cho [InternalLayout.jsx](file:///c:/Users/win11/Desktop/2026-2027/Phân%20tích%20hướng%20đối%20tượng/Quán%20Karaoke%20Xuân%20Huy/frontend/src/components/layout/InternalLayout.jsx) khi màn hình `≤ 960px` (nhấn `Esc` hoặc click backdrop để đóng).

### Giai đoạn 2 — Đồng bộ Cổng Khách (`MH03`–`MH05`)
1. **`MH03` (`CustomerBookingPage.jsx`):** Thanh tìm phòng 1 lớp gọn, kết quả phòng **3 cột desktop / 2 tablet / 1 mobile**, panel xác nhận sticky, Skeleton khi tải, Toast khi gửi đơn thành công.
2. **`MH04` (`CustomerOrderPage.jsx`):** Tách rõ **Thực đơn** (lọc nhóm dạng pill) & **Giỏ dịch vụ** cố định bên phải, 1 CTA pill gửi đơn, dọn 37 inline styles & 1 emoji còn sót.
3. **`MH05` (`CustomerHistoryPage.jsx`):** 3 chỉ số thành viên dạng dải metric sạch, ticket mã phiên phòng nổi bật dịu mắt, dọn 17 inline styles.

### Giai đoạn 3 — Đồng bộ Cổng Nhân viên (`MH06`–`MH09`, `MH11`)
1. **`MH06` (`RoomMapPage.jsx`) & `MH07` (`StaffBookingPage.jsx`):** Thẻ phòng 3 tầng, lưới **3 cột laptop / 4 màn lớn / 2 tablet / 1 mobile**, lọc trạng thái chip pill, dọn inline styles & 5 emoji còn sót, dùng Skeleton & Toast.
2. **`MH08` (`StaffServiceOrderPage.jsx`) & `MH09` (`StaffBillingPage.jsx`):** 1 nút CTA pill chính mỗi vùng, dọn 67 inline styles & 4 emoji còn sót; giữ nguyên `@media print` cho hóa đơn.
3. **`MH11` (`StaffImportRequestPage.jsx`):** Đồng bộ `.form-input`, `.form-label`, `.data-table`, thay 1 emoji còn sót.

### Giai đoạn 4 — Đồng bộ Cổng Quản lý (`MH10`, `MH12`–`MH16`)
1. **`MH10` (`ManagerComplaintPage.jsx`) & `MH12` (`ManagerImportApprovalPage.jsx`):** Master–Detail sạch, thay 4 emoji còn sót, dọn inline styles.
2. **`MH13` (`ManagerRoomsPage.jsx`), `MH14` (`ManagerServicesPage.jsx`), `MH15` (`ManagerSystemPage.jsx`):** Form thêm/sửa & tab pill đồng bộ, bảng phẳng padding `12px 14px`, căn phải cột số (`tabular-nums`).
3. **`MH16` (`ManagerReportsPage.jsx`):** Thanh lọc 1 hàng gọn, KPI 4 cột responsive → Biểu đồ full-width (token Cosmic Navy) → Bảng số liệu full-width (`overflow-x: auto`).

### Giai đoạn 5 — Nâng cấp chất lượng & Tương tác nâng cao (gợi ý cho phiên 1 giờ)
1. **Keyboard Shortcuts:** Phím `/` tự focus ô tìm kiếm trên `MH01`; phím `Esc` đóng mọi Modal/Drawer đang mở.
2. **Tách component gọn** cho 2 file lớn (`StaffBillingPage.jsx` → `InvoicePreviewCard`, `PaymentMethodPanel`, `ComplaintModal`; `StaffBookingPage.jsx` → `PendingBookingsTab`, `ScheduleTab`) mà **không đổi logic/API**.
3. **Animated tab underline / hover lift tinh tế** trên thẻ danh mục và thẻ phòng (tôn trọng `prefers-reduced-motion`).
4. **Kiểm tra trạng thái rỗng/lỗi/đang tải** trên tất cả 16 màn hình (không còn trang trắng hay chữ lỗi chìm).
5. **Tối ưu ảnh & bundle:** Đảm bảo 5 ảnh banner load qua `/banners/...`, không có đường dẫn tuyệt đối `C:\...` hay import lỗi khi build.

---

## 4. Yêu cầu kiểm tra & QA BẮT BUỘC trước khi bàn giao

> **Freebuff KHÔNG được báo hoàn thành cho đến khi đã tự kiểm tra và ghi lại kết quả toàn bộ checklist sau:**

- [ ] **Build sạch:** Chạy `cd frontend && npm.cmd run build` → `exit code 0`, không có warning/error mới về CSS hoặc JSX.
- [ ] **Kiểm tra 5 ảnh banner:** Mở `http://localhost:5173` kiểm tra cả 5 file `/banners/hero-01..05.jpg` đều trả HTTP `200`, hiển thị nét đúng tỉ lệ (`object-fit: cover`), không méo, không nhấp nháy.
- [ ] **Kiểm tra auto-rotate 3s:** Quan sát Hero tự chuyển đủ 5 slide theo chu kỳ ~3s; hover vào Hero → slide tạm dừng; rời chuột → chạy tiếp; click dot / mũi tên hoạt động đúng.
- [ ] **Kiểm tra tương phản chữ trên ảnh:** Chữ trắng + cyan trên **tất cả 5 banner** đều đọc rõ ràng nhờ lớp scrim tối (không bị chìm ở bất kỳ ảnh nào).
- [ ] **Quét emoji còn sót:** Chạy lệnh kiểm tra `frontend/src/pages/` và `frontend/src/components/` xác nhận **0 emoji UI** còn sót (ngoài `ICON_MAP` trong `InternalLayout.jsx`).
- [ ] **Kiểm tra lỗi Console / Network:** Mở F12 Console & Network trên `MH01`, `MH02`, `MH03`, `MH06`, `MH07`, `MH09`, `MH16` → **0 lỗi JS runtime / 0 ảnh 404**.
- [ ] **Kiểm tra Responsive 4 mốc:** `1440×900`, `1280×800`, `768×1024`, `390×844`:
  - Không tràn ngang (`document.documentElement.scrollWidth <= window.innerWidth`).
  - Lưới phòng đúng **3–4 cột desktop / 2 tablet / 1 mobile**.
  - Mobile Drawer của `InternalLayout` mở/đóng mượt khi `≤ 960px`.
  - Footer `CustomerLayout` cân đối, không đè nội dung.
- [ ] **Kiểm tra `@media print`:** Mở Print Preview trên `MH09` → ẩn sidebar/topbar/toast/nút điều hướng, chỉ còn tờ hóa đơn sạch nền trắng chữ tối.
- [ ] **Kiểm tra git diff sạch:** Không sửa nhầm file backend/config, không sinh file rác/cache (`.freebuff/`), liệt kê rõ danh sách file đã sửa và kết quả từng mục QA trong báo cáo bàn giao.
