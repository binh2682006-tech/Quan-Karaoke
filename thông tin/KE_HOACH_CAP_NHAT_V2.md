# Kế hoạch Cập nhật v2 — Karaoke Xuân Huy

> **Trạng thái:** Bản kế hoạch đã chốt qua phỏng vấn (`/grill-me`) — **chưa chỉnh sửa code**.
> **Định hướng giao diện:** Giữ tone vũ trụ **Modern Cosmic Navy** (`#070B14` → `#0D1426` → `#141F38`, nhấn `#3B82F6` / `#38BDF8`), font `Be Vietnam Pro`, bề mặt phẳng 1 lớp.
> **Ràng buộc:** Giữ nguyên API contract hiện có (chỉ bổ sung trường/trạng thái cần thiết) và bảo toàn toàn bộ 3 vai trò (`KHACH_HANG`, `NHAN_VIEN`, `QUAN_LY`).

---

## 1. Tổng hợp các vấn đề & quyết định đã chốt

| # | Vấn đề | Nguyên nhân gốc (từ code thực tế) | Quyết định đã chốt |
| :-: | :--- | :--- | :--- |
| 1 | **Bảng thống kê admin (`MH16`) chồng chéo** | [ManagerReportsPage.jsx](file:///c:/Users/win11/Desktop/2026-2027/Phân%20tích%20hướng%20đối%20tượng/Quán%20Karaoke%20Xuân%20Huy/frontend/src/pages/manager/ManagerReportsPage.jsx#L77-L112) ép cứng `gridTemplateColumns: '1fr 1.4fr'` (biểu đồ + bảng 8 cột chung hàng) và KPI 4 cột không responsive; thanh màu cứng `#15213A` / `#2563EB`; dùng class chưa định nghĩa (`form-label`, `form-input`, `data-table`). | Xếp dọc rõ ràng: **KPI** (`4 → 2 → 1` cột) → **Biểu đồ phân tích** (full width, token Cosmic Navy) → **Bảng số liệu chi tiết** (full width, cuộn ngang mượt). |
| 2 | **Tạo giá phòng không nhập được số tròn** | [ManagerRoomsPage.jsx](file:///c:/Users/win11/Desktop/2026-2027/Phân%20tích%20hướng%20đối%20tượng/Quán%20Karaoke%20Xuân%20Huy/frontend/src/pages/manager/ManagerRoomsPage.jsx#L65) đặt `min="1000" step="10000"`. HTML5 tính bước từ `min` nên chỉ chấp nhận `1.000, 11.000, ..., 151.000` (chặn `150.000`, `200.000`, `300.000`). | Đổi sang `min="0" step="10000"` (backend vẫn kiểm tra `> 0`). |
| 3 | **Nhân viên thiếu luồng cập nhật trạng thái phòng sau khi xác nhận đơn đặt** | [StaffBookingPage.jsx](file:///c:/Users/win11/Desktop/2026-2027/Phân%20tích%20hướng%20đối%20tượng/Quán%20Karaoke%20Xuân%20Huy/frontend/src/pages/internal/StaffBookingPage.jsx) sau khi duyệt `Đã xác nhận` không có nút mở/nhận phòng hoặc dẫn sang `MH06`. | Thêm nút **Mở / Nhận phòng** ngay trên đơn `Đã xác nhận` tại `MH07` + nút mở nhanh sang `MH06 /so-do-phong?room=...`. Không khóa cứng giờ nhưng hiện rõ khung giờ hẹn & cảnh báo nhẹ nếu mở sớm. |
| 4 | **Dịch vụ chờ chưa xử lý khi phòng kết thúc** | [HoaDonCheckoutService.java](file:///c:/Users/win11/Desktop/2026-2027/Phân%20tích%20hướng%20đối%20tượng/Quán%20Karaoke%20Xuân%20Huy/backend/src/main/java/com/anh10/karaoke/service/HoaDonCheckoutService.java#L220-L226) chỉ đổi phiếu `Đã giao` → `Đã thanh toán`; các phiếu `Chờ xác nhận` / `Đang chuẩn bị` bị bỏ mặc nguyên trạng. | **Tự động hủy mềm (soft cancel):** chuyển sang `Đã hủy` kèm lý do hệ thống, giữ lịch sử audit/đối soát, ghi `NHATKY`, và giảm badge chờ duyệt bên Nhân viên. |
| 5 | **Các lỗi tương tự phát hiện thêm khi rà codebase** | • [HoaDonCheckoutService.java](file:///c:/Users/win11/Desktop/2026-2027/Phân%20tích%20hướng%20đối%20tượng/Quán%20Karaoke%20Xuân%20Huy/backend/src/main/java/com/anh10/karaoke/service/HoaDonCheckoutService.java#L255): thanh toán xong đặt thẳng phòng về `Trống` (bỏ qua bước dọn) và **không** cập nhật `PhieuDatPhong` → `Đã trả phòng`.<br>• [StaffImportRequestPage.jsx](file:///c:/Users/win11/Desktop/2026-2027/Phân%20tích%20hướng%20đối%20tượng/Quán%20Karaoke%20Xuân%20Huy/frontend/src/pages/internal/StaffImportRequestPage.jsx#L131): `min="100" step="500"` (chặn `10.000`, `15.000`, `20.000` y hệt lỗi giá phòng).<br>• Các trang `MH11`, `MH12`, `MH13`, `MH14`, `MH15`, `MH16` dùng class CSS chưa định nghĩa trong `index.css` (`page-tabs`, `form-label`, `form-input`, `data-table`). | Gom toàn bộ vào kế hoạch v2 để xử lý đồng bộ một lượt. |

---

## 2. Lộ trình thực hiện theo 4 giai đoạn

### Giai đoạn 1 — Chuẩn hóa Backend (Vòng đời phòng, đơn đặt & dịch vụ)

1. **Thanh toán & kết thúc phiên tại [HoaDonCheckoutService.java](file:///c:/Users/win11/Desktop/2026-2027/Phân%20tích%20hướng%20đối%20tượng/Quán%20Karaoke%20Xuân%20Huy/backend/src/main/java/com/anh10/karaoke/service/HoaDonCheckoutService.java):**
   - Trong cùng transaction chốt thanh toán:
     - Phiếu `PhieuGoiDichVu` có trạng thái **`Đã giao`** → chuyển **`Đã thanh toán`**.
     - Phiếu `PhieuGoiDichVu` còn chưa giao (`Chờ xác nhận`, `Đang chuẩn bị`...) → **tự động chuyển `Đã hủy`**, gắn ghi chú hệ thống *"Tự động hủy do phòng đã thanh toán kết thúc phiên"*, ghi `NHATKY` và giảm badge chờ duyệt realtime.
     - Nếu `phien.getPhieuDatPhong() != null` → cập nhật `PhieuDatPhong.trangThai` từ `Đã nhận phòng` sang **`Đã trả phòng`**.
     - Chuyển trạng thái phòng từ `Đang hát` → **`Đang dọn`** (thay vì `Trống`) để nhân viên kiểm tra/dọn phòng rồi bấm chuyển sang `Trống` tại `MH06`.
2. **Rà soát `@Transactional(readOnly = true)` cho các service đọc có `FetchType.LAZY`:**
   - Kiểm tra nhanh `SoDoPhongService`, `BillingCalculationService`, `KhieuNaiService`, `NhanVienDichVuService`, `TraCuuService`, `PhongTrongService`, `NhapKhoWorkflowService` — đảm bảo không còn chỗ nào có thể dính `LazyInitializationException` khi `spring.jpa.open-in-view=false`.
3. **Kiểm tra trạng thái `Đã xác nhận` → `Đang hát` tại `SoDoPhongService.java`:**
   - Đảm bảo API cập nhật trạng thái phòng hỗ trợ chuyển mượt từ `Trống` → `Đang hát` gắn `maPhieuDat`, và `Đang dọn` → `Trống` (khi nhân viên dọn xong).

---

### Giai đoạn 2 — Sửa lỗi nhập liệu số tròn & chuẩn hóa CSS toàn nhóm Quản lý

1. **Sửa bước nhảy giá tiền HTML5:**
   - [ManagerRoomsPage.jsx](file:///c:/Users/win11/Desktop/2026-2027/Phân%20tích%20hướng%20đối%20tượng/Quán%20Karaoke%20Xuân%20Huy/frontend/src/pages/manager/ManagerRoomsPage.jsx#L65): `min="1000" step="10000"` → `min="0" step="10000"` (có thể kiểm tra thêm `giaTheoGio <= 0` báo lỗi rõ trước khi gửi API).
   - [StaffImportRequestPage.jsx](file:///c:/Users/win11/Desktop/2026-2027/Phân%20tích%20hướng%20đối%20tượng/Quán%20Karaoke%20Xuân%20Huy/frontend/src/pages/internal/StaffImportRequestPage.jsx#L131): `min="100" step="500"` → `min="0" step="500"`.
   - Rà lại `ManagerServicesPage.jsx` (`min="1000" step="1000"` chấp nhận số tròn, vẫn cân nhắc đổi `min="0"` cho nhất quán) và `StaffBookingPage.jsx` (`min="0" step="1000"` — đã chuẩn).
2. **Bổ sung / chuẩn hóa CSS trong [index.css](file:///c:/Users/win11/Desktop/2026-2027/Phân%20tích%20hướng%20đối%20tượng/Quán%20Karaoke%20Xuân%20Huy/frontend/src/index.css):**
   - Định nghĩa đồng nhất cho `.page-tabs` (khớp `.tab-bar`), `.form-label` (khớp `label`), `.form-input` (khớp `input/select/textarea`), và `.data-table` (bảng phẳng thoáng, `padding: 12px 14px`, đường kẻ mảnh, `tabular-nums`, hover dịu theo Cosmic Navy).
   - Tự động sửa đồng bộ giao diện cho cả `MH11`, `MH12`, `MH13`, `MH14`, `MH15`, `MH16` mà không phải viết CSS lặp inline.

---

### Giai đoạn 3 — Cải tiến giao diện Báo cáo thống kê (`MH16` — `/impeccable`)

Trên [ManagerReportsPage.jsx](file:///c:/Users/win11/Desktop/2026-2027/Phân%20tích%20hướng%20đối%20tượng/Quán%20Karaoke%20Xuân%20Huy/frontend/src/pages/manager/ManagerReportsPage.jsx):
1. **Thanh bộ lọc gọn 1 hàng:** Loại báo cáo + Từ ngày + Đến ngày + nút `Xem báo cáo` bên trái; nhóm nút phụ `Excel / PDF / CSV` gọn bên phải (xuống hàng đẹp trên màn nhỏ).
2. **Hàng KPI thoáng, responsive:** `4 cột` desktop → `2 cột` tablet → `1 cột` mobile; mỗi KPI dùng bố cục sạch, không chồng chữ.
3. **Tách dọc Biểu đồ và Bảng chi tiết (không còn ép chung 1 hàng):**
   - **Tầng 1 — Biểu đồ phân tích (full width):** chiều rộng đủ thoáng cho nhãn dài; thanh bar dùng biến token (`var(--bg-surface-2)`, `var(--primary)`, `var(--danger)`) thay vì màu cứng.
   - **Tầng 2 — Bảng số liệu chi tiết (full width):** đặt trong vùng cuộn ngang `overflow-x: auto` với `min-width: 0`, căn phải các cột số tiền/số lượng để dễ đối chiếu.
4. **Trạng thái rỗng & lỗi rõ ràng:** hiển thị cảnh báo dùng `.alert-danger` khi lỗi mạng/API và thông báo gọn khi không có dữ liệu trong khoảng ngày.

---

### Giai đoạn 4 — Hoàn thiện luồng Nhận phòng & Dọn phòng (`MH06` + `MH07`)

1. **Tại [StaffBookingPage.jsx](file:///c:/Users/win11/Desktop/2026-2027/Phân%20tích%20hướng%20đối%20tượng/Quán%20Karaoke%20Xuân%20Huy/frontend/src/pages/internal/StaffBookingPage.jsx) (`MH07`):**
   - Trên tab **Tất cả phiếu đặt theo Ngày & Giờ**, với mỗi dòng trạng thái **`Đã xác nhận`**:
     - Hiển thị rõ khung giờ hẹn (`gioBatDau – gioKetThuc`).
     - Thêm nút **`Nhận phòng`** (gọi thẳng API mở phòng gắn `maPhieuDat`, cảnh báo nhẹ nếu mở sớm trước giờ hẹn nhưng **không khóa cứng**).
     - Thêm nút phụ **`Xem sơ đồ`** (chuyển sang `/so-do-phong?room=<maPhong>`).
   - Sau khi bấm `Xác nhận` một phiếu ở tab Chờ xác nhận, thông báo thành công kèm link mở nhanh sang `Sơ đồ phòng` để theo dõi.
2. **Tại [RoomMapPage.jsx](file:///c:/Users/win11/Desktop/2026-2027/Phân%20tích%20hướng%20đối%20tượng/Quán%20Karaoke%20Xuân%20Huy/frontend/src/pages/internal/RoomMapPage.jsx) (`MH06`):**
   - Đọc query `?room=` để tự chọn sẵn đúng phòng khi chuyển từ `MH07` sang.
   - Với phòng ở trạng thái **`Đang dọn`** (sau khi khách thanh toán), hiện nút thao tác nhanh **`Đã dọn xong → Trống`** ngay trong panel chi tiết để nhân viên cập nhật 1 chạm.
   - Rà lưới phòng giữ quy chuẩn **3–4 phòng/hàng** (desktop lớn 4 cột, laptop 3 cột, tablet 2 cột, mobile 1 cột) theo kế hoạch trước.

---

## 3. Kế hoạch kiểm chứng (Verification Checklist)

- [ ] **Backend test:** `cd backend && .\mvnw.cmd clean test` (đặc biệt test lại checkout flow xem phòng → `Đang dọn`, phiếu đặt → `Đã trả phòng`, phiếu dịch vụ chưa giao → `Đã hủy` & ghi nhật ký).
- [ ] **Backend build & API check:** `.\mvnw.cmd clean package -DskipTests`, kiểm tra `MH13`/`MH14`/`MH15`/`MH16` đều trả `200 OK`.
- [ ] **Frontend build:** `cd frontend && npm.cmd run build` không lỗi.
- [ ] **Kiểm thử thủ công:**
  1. Tạo phòng mới với giá tròn `150000`, `200000`, `300000` tại `MH13` → lưu thành công.
  2. Lập phiếu nhập hàng với đơn giá tròn `10000`, `15000` tại `MH11` → lưu thành công.
  3. Xác nhận đơn đặt tại `MH07` → hiện nút `Nhận phòng` & `Xem sơ đồ` → mở phòng chuyển sang `Đang hát` (cảnh báo nhẹ nếu chưa tới giờ).
  4. Gọi 1 đơn dịch vụ để ở `Chờ xác nhận` → thanh toán phòng tại `MH09` → xác nhận đơn dịch vụ tự chuyển `Đã hủy`, phiếu đặt chuyển `Đã trả phòng`, phòng chuyển `Đang dọn`.
  5. Vào `MH06` bấm `Đã dọn xong → Trống` → phòng trở lại sẵn sàng đón khách.
  6. Kiểm tra `MH16` trên màn `1440px`, `1280px`, `768px` → KPI, biểu đồ, bảng tách bạch sạch sẽ, không chồng chéo.
