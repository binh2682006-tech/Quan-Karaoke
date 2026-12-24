# Kế hoạch Thay đổi v3 — Rà soát Logic Đặt phòng & Giao diện

> **Trạng thái:** Bản kế hoạch v3 (kế thừa định hướng **Modern Cosmic Navy** & quy chuẩn lưới phòng **3–4 phòng/hàng**) — **chưa chỉnh sửa code**.
> **Phạm vi:** Rà soát toàn diện 4 lỗi người dùng vừa báo cùng các điểm lệch logic/giao diện liên quan trong luồng Đặt phòng → Nhận phòng → Gọi dịch vụ → Kết thúc phiên.

---

## 1. Bảng chẩn đoán nguyên nhân gốc (từ code thực tế)

| # | Vấn đề báo cáo | Nguyên nhân gốc chính xác | Tệp liên quan |
| :-: | :--- | :--- | :--- |
| 1 | **Chấm đỏ & thông báo Đặt phòng không đồng bộ** | • `ThongBaoService.layGoiDongBo()` đang đếm **thông báo chưa đọc** (`daDoc = false`) thay vì đếm số phiếu thực sự đang `Chờ xác nhận` trong CSDL.<br>• `NhanVienDatPhongService.xacNhanPhieuOnline()` & `huyPhieuDat()` **không gọi** `thongBaoService.danhDauDaDocTheoThamChieu(DAT_PHONG_MOI, maPhieu)` nên duyệt xong chấm đỏ vẫn không giảm.<br>• Bấm *"Đánh dấu tất cả đã đọc"* trên chuông làm chấm đỏ về `0` dù vẫn còn đơn chờ.<br>• `StaffBookingPage.jsx` **không nghe** sự kiện `realtime:refresh` nên tab *Yêu cầu chờ xác nhận* không tự nạp lại khi có khách mới đặt. | [ThongBaoService.java](file:///c:/Users/win11/Desktop/2026-2027/Phân%20tích%20hướng%20đối%20tượng/Quán%20Karaoke%20Xuân%20Huy/backend/src/main/java/com/anh10/karaoke/service/ThongBaoService.java#L131-L136)<br>[NhanVienDatPhongService.java](file:///c:/Users/win11/Desktop/2026-2027/Phân%20tích%20hướng%20đối%20tượng/Quán%20Karaoke%20Xuân%20Huy/backend/src/main/java/com/anh10/karaoke/service/NhanVienDatPhongService.java#L199-L263)<br>[StaffBookingPage.jsx](file:///c:/Users/win11/Desktop/2026-2027/Phân%20tích%20hướng%20đối%20tượng/Quán%20Karaoke%20Xuân%20Huy/frontend/src/pages/internal/StaffBookingPage.jsx) |
| 2 | **Không đặt được khung giờ AM (hoặc qua đêm)** | • Cả Frontend (`toMinutes(gioKetThuc) <= toMinutes(gioBatDau)`) lẫn Backend (`!gioKetThuc.isAfter(gioBatDau)`) đều **chặn thẳng** khung giờ qua nửa đêm (VD: `22:00 → 01:00 AM`, `21:00 → 00:00`).<br>• Ô `<input type="time">` hiển thị 12h AM/PM theo locale Windows gây nhầm `AM/PM` và dễ chọn `12:00 AM` (`00:00`) làm giờ kết thúc → bị từ chối.<br>• Trong CSDL, `KhungGio` (`GIO_THUONG`) bắt đầu từ `00:00` → hệ thống cho phép hoạt động cả ngày & qua đêm nhưng logic kiểm tra chưa hỗ trợ. | [CustomerBookingPage.jsx](file:///c:/Users/win11/Desktop/2026-2027/Phân%20tích%20hướng%20đối%20tượng/Quán%20Karaoke%20Xuân%20Huy/frontend/src/pages/customer/CustomerBookingPage.jsx#L94-L97)<br>[StaffBookingPage.jsx](file:///c:/Users/win11/Desktop/2026-2027/Phân%20tích%20hướng%20đối%20tượng/Quán%20Karaoke%20Xuân%20Huy/frontend/src/pages/internal/StaffBookingPage.jsx#L156-L169)<br>[PhongTrongService.java](file:///c:/Users/win11/Desktop/2026-2027/Phân%20tích%20hướng%20đối%20tượng/Quán%20Karaoke%20Xuân%20Huy/backend/src/main/java/com/anh10/karaoke/service/PhongTrongService.java#L66-L68)<br>[KhachDatPhongService.java](file:///c:/Users/win11/Desktop/2026-2027/Phân%20tích%20hướng%20đối%20tượng/Quán%20Karaoke%20Xuân%20Huy/backend/src/main/java/com/anh10/karaoke/service/KhachDatPhongService.java#L74-L77) |
| 3 | **Lưới đặt phòng của nhân viên chưa sửa** | • `InteractiveRoomSlotGrid.jsx` vẫn dùng `.room-tile-grid` cũ (`auto-fill, minmax(150px, 1fr)`) nên dồn **5–6 phòng/hàng**.<br>• Mỗi thẻ nhồi **5 tầng nội dung** (mã+chấm, tên, badge, `lyDoChiTiet` dài, loại+sức chứa+giá) → chật, chữ xuống dòng lệch nhau. | [InteractiveRoomSlotGrid.jsx](file:///c:/Users/win11/Desktop/2026-2027/Phân%20tích%20hướng%20đối%20tượng/Quán%20Karaoke%20Xuân%20Huy/frontend/src/components/booking/InteractiveRoomSlotGrid.jsx#L66-L95) |
| 4 | **Khách hàng không thấy trạng thái "Đang hát" sau khi nhân viên xác nhận đã đến** | • `SoDoPhongService.java` khi nhận khách từ phiếu đặt chỉ đổi `phieuDat.trangThai = "Đã nhận phòng"` và `phong.trangThai = "Đang hát"`, **chưa gửi thông báo** cho khách.<br>• `CustomerHistoryPage.jsx` giữ nguyên chữ `"Đã nhận phòng"` trên bảng phiếu đặt (chưa hiển thị rõ `"Đang hát"` khi phiên đang mở), và nếu `phien.khachHang` bị `null` (mở phòng trực tiếp không gắn phiếu/SĐT) thì banner *"Phòng của bạn đang hát"* không bao giờ xuất hiện.<br>• `HomeLookupPage.jsx` (`MH01`) chưa tự refresh realtime trạng thái phòng. | [SoDoPhongService.java](file:///c:/Users/win11/Desktop/2026-2027/Phân%20tích%20hướng%20đối%20tượng/Quán%20Karaoke%20Xuân%20Huy/backend/src/main/java/com/anh10/karaoke/service/SoDoPhongService.java#L186-L194)<br>[CustomerHistoryPage.jsx](file:///c:/Users/win11/Desktop/2026-2027/Phân%20tích%20hướng%20đối%20tượng/Quán%20Karaoke%20Xuân%20Huy/frontend/src/pages/customer/CustomerHistoryPage.jsx#L26-L32)<br>[HomeLookupPage.jsx](file:///c:/Users/win11/Desktop/2026-2027/Phân%20tích%20hướng%20đối%20tượng/Quán%20Karaoke%20Xuân%20Huy/frontend/src/pages/customer/HomeLookupPage.jsx) |

---

## 2. Rà soát bổ sung logic Đặt phòng & Giao diện hiện tại

Những điểm lệch khác phát hiện khi rà cùng lúc (để gom xử lý triệt để, tránh vá lẻ):

1. **Nguồn sự thật của 4 chấm đỏ Sidebar (`pendingBookings`, `pendingOrders`, `pendingComplaints`, `pendingImports`):**
   - Hiện tại cả 4 đều phụ thuộc vào `THONGBAO.DaDoc = false`. Chỉ cần đọc chuông là mất số, hoặc quên gọi `danhDauDaDocTheoThamChieu` là kẹt số.
   - **Giải pháp chuẩn:** `ThongBaoService.layGoiDongBo()` nên đếm trực tiếp từ 4 bảng nghiệp vụ thực tế (`PHIEUDATPHONG` trạng thái `Chờ xác nhận`, `PHIEUGOIDICHVU` trạng thái `Chờ xác nhận`, `KHIEUNAI` trạng thái chờ xử lý, `PHIEUNHAPHANG` trạng thái `Chờ duyệt`). Chuông thông báo vẫn dùng `DaDoc` riêng cho danh sách tin nhắn.
2. **Kiểm tra trùng lịch qua nửa đêm (`demXungDot`):**
   - Khi hỗ trợ đặt phòng qua đêm (VD: `22:00 → 01:00`), cần quy đổi mọi khung giờ sang **số phút tính từ `00:00` ngày hát** (nếu `end <= start` thì `end += 1440`) để tính đúng thời lượng giờ hát và chống trùng lịch chính xác, tránh lỗi `00:00` hay `01:00 AM`.
3. **Liên kết `PhieuDatPhong` ↔ `PhienPhong` ↔ `ThanhToan`:**
   - Khi nhân viên mở phòng từ phiếu đặt → `phieuDat.trangThai = "Đã nhận phòng"`, `phong.trangThai = "Đang hát"`, `phien.dangMo = true`, gắn `khachHang` của phiếu đặt.
   - Khi khách thanh toán trả phòng (`HoaDonCheckoutService.java` — kế thừa từ v2):
     - Tự động hủy mềm các `PhieuGoiDichVu` chưa giao (`Đã hủy` + ghi `NHATKY`).
     - Cập nhật `PhieuDatPhong` → `"Đã trả phòng"`.
     - Chuyển phòng sang `"Đang dọn"` (nhân viên dọn xong bấm `"Đã dọn xong → Trống"` tại `MH06`).
4. **Rà lại giao diện hiện tại:**
   - `ManagerReportsPage.jsx` (`MH16`): vẫn cần xếp dọc **KPI → Biểu đồ → Bảng** & bổ sung class CSS thiếu (`page-tabs`, `form-label`, `form-input`, `data-table`) từ v2.
   - `ManagerRoomsPage.jsx` & `StaffImportRequestPage.jsx`: vẫn cần sửa `min="0"` để nhập được giá tròn (kế thừa từ v2).
   - `HomeLookupPage.jsx` (`MH01`): thêm polling nhẹ (hoặc nút làm mới) để khách thấy trạng thái phòng đổi gần như ngay lập tức.

---

## 3. Lộ trình thực hiện v3 (theo thứ tự ưu tiên)

### Giai đoạn 1 — Đồng bộ chấm đỏ, thông báo & trạng thái "Đang hát" (Backend)
1. **[ThongBaoService.java](file:///c:/Users/win11/Desktop/2026-2027/Phân%20tích%20hướng%20đối%20tượng/Quán%20Karaoke%20Xuân%20Huy/backend/src/main/java/com/anh10/karaoke/service/ThongBaoService.java):**
   - Đếm trực tiếp 4 badge (`pendingBookings`, `pendingOrders`, `pendingComplaints`, `pendingImports`) từ CSDL thay vì đếm `daDoc = false`.
   - `unreadCount` trên biểu tượng chuông vẫn giữ nguyên đếm thông báo chưa đọc.
2. **[NhanVienDatPhongService.java](file:///c:/Users/win11/Desktop/2026-2027/Phân%20tích%20hướng%20đối%20tượng/Quán%20Karaoke%20Xuân%20Huy/backend/src/main/java/com/anh10/karaoke/service/NhanVienDatPhongService.java):**
   - Gọi `thongBaoService.danhDauDaDocTheoThamChieu(ThongBaoService.DAT_PHONG_MOI, phieu.getMaPhieuDat())` trong cả `xacNhanPhieuOnline()` và `huyPhieuDat()` để chuông thông báo sạch theo nghiệp vụ.
3. **[SoDoPhongService.java](file:///c:/Users/win11/Desktop/2026-2027/Phân%20tích%20hướng%20đối%20tượng/Quán%20Karaoke%20Xuân%20Huy/backend/src/main/java/com/anh10/karaoke/service/SoDoPhongService.java):**
   - Khi mở phòng từ phiếu đặt (`Đã xác nhận → Đang hát`), **gửi thông báo ngay cho tài khoản khách hàng** kèm Mã phiên phòng (`P05-xxxx`) và giờ vào.
   - Đảm bảo luôn gán `phien.setKhachHang(phieuDat.getKhachHang())` để trang khách (`MH04`, `MH05`) nhận diện đúng chủ phòng.
4. **Hợp nhất mục kết thúc phiên từ v2** trong `HoaDonCheckoutService.java` (hủy mềm dịch vụ chưa giao, `PhieuDatPhong` → `Đã trả phòng`, phòng → `Đang dọn`, gửi thông báo kết thúc phiên cho khách).

### Giai đoạn 2 — Chuẩn hóa logic đặt phòng khung giờ AM & qua đêm (Backend + Frontend)
1. **Quy ước chọn giờ 24h rõ ràng (không bị lỗi locale AM/PM):**
   - Thay `<input type="time">` (hoặc bổ sung dropdown chọn giờ 24h `00:00`, `00:30`, `01:00`, ..., `23:30`) tại `CustomerBookingPage.jsx` và `StaffBookingPage.jsx` để khách & nhân viên **chọn thẳng giờ AM/PM 24h không bao giờ nhầm**.
   - Nếu chọn khung giờ qua nửa đêm (VD: `22:00 → 01:00`), hiển thị nhãn rõ **`(+1 ngày)`** để tránh hiểu nhầm.
2. **Cập nhật kiểm tra khung giờ & trùng lịch:**
   - Trong `PhongTrongService.java`, `KhachDatPhongService.java`, `NhanVienDatPhongService.java`:
     - Chấp nhận khung giờ sáng (`00:00 – 12:00`) lẫn khung giờ qua nửa đêm (tối đa 12 giờ/phiên để chặn nhập nhầm vô lý như `21:00 → 20:00`).
     - Viết hàm dùng chung chuẩn hóa khoảng thời gian `[startMin, endMin)` khi tính thời lượng & kiểm tra chồng lấn (`demXungDot`).

### Giai đoạn 3 — Sửa lưới đặt phòng nhân viên (`MH07`) & đồng bộ realtime Frontend
1. **[InteractiveRoomSlotGrid.jsx](file:///c:/Users/win11/Desktop/2026-2027/Phân%20tích%20hướng%20đối%20tượng/Quán%20Karaoke%20Xuân%20Huy/frontend/src/components/booking/InteractiveRoomSlotGrid.jsx):**
   - Đổi lưới sang chuẩn **3–4 phòng/hàng** (`grid-slot-rooms`: desktop lớn 4 cột, laptop 3 cột, tablet 2 cột, mobile 1 cột, `gap: 16px`, `padding: 16px`).
   - Giảm mật độ mỗi thẻ xuống **3 tầng sạch**:
     1. Mã phòng + chấm trạng thái
     2. Tên phòng + nhãn trạng thái ngắn gọn (`Khả dụng` / `Đang hát` / `Trùng lịch` / `Bảo trì`)
     3. Loại phòng • sức chứa (trái) + giá `150k/h` (phải)
   - Đưa `lyDoChiTiet` ra **tooltip / dòng trạng thái nhỏ khi chọn phòng** thay vì nhét chặt vào từng ô.
2. **[StaffBookingPage.jsx](file:///c:/Users/win11/Desktop/2026-2027/Phân%20tích%20hướng%20đối%20tượng/Quán%20Karaoke%20Xuân%20Huy/frontend/src/pages/internal/StaffBookingPage.jsx):**
   - Lắng nghe `window` event `realtime:refresh` để tự làm mới danh sách **Yêu cầu chờ xác nhận** & lưới phòng ngay khi có khách đặt mới/hủy.
   - Hiển thị số đếm trực tiếp trên nhãn tab: `Yêu cầu chờ xác nhận (N)` đồng bộ tuyệt đối với chấm đỏ sidebar.
3. **[CustomerHistoryPage.jsx](file:///c:/Users/win11/Desktop/2026-2027/Phân%20tích%20hướng%20đối%20tượng/Quán%20Karaoke%20Xuân%20Huy/frontend/src/pages/customer/CustomerHistoryPage.jsx) (`MH05`) & [HomeLookupPage.jsx](file:///c:/Users/win11/Desktop/2026-2027/Phân%20tích%20hướng%20đối%20tượng/Quán%20Karaoke%20Xuân%20Huy/frontend/src/pages/customer/HomeLookupPage.jsx) (`MH01`):**
   - Trên bảng phiếu đặt của khách, khi trạng thái là `Đã nhận phòng` (và phiên phòng đang mở) → hiển thị nhãn nổi bật **`Đang hát`** (kèm mã phiên phòng).
   - Khi nhận sự kiện `realtime:refresh` (hoặc polling 4–8s), tự cập nhật trạng thái phòng trên `MH01` & `MH05`.

### Giai đoạn 4 — Hoàn thiện các hạng mục tồn đọng từ v2 (CSS, giá tròn, `MH16`)
- Sửa `min="0" step="10000"` (`ManagerRoomsPage.jsx`) và `min="0" step="500"` (`StaffImportRequestPage.jsx`).
- Xếp dọc lại `ManagerReportsPage.jsx` (`KPI → Biểu đồ → Bảng`) + thêm class `.page-tabs`, `.form-label`, `.form-input`, `.data-table` vào `index.css` theo Modern Cosmic Navy.
- Nút **Nhận phòng** & **Xem sơ đồ** trên đơn `Đã xác nhận` (`MH07`) và nút **Đã dọn xong → Trống** (`MH06`).

---

## 4. Kịch bản kiểm chứng sau khi triển khai

1. **Chấm đỏ & đồng bộ:** Khách tạo 1 đơn đặt mới → chấm đỏ sidebar Nhân viên tăng +1 và tab *Yêu cầu chờ xác nhận (1)* tự hiện. Nhân viên bấm *"Đánh dấu đã đọc"* trên chuông → chấm đỏ vẫn là **1** (vì đơn chưa duyệt). Nhân viên bấm *Xác nhận* (hoặc *Hủy*) → chấm đỏ về **0** ngay lập tức.
2. **Đặt giờ AM & qua đêm:** Đặt thử khung `08:00 – 10:00` (sáng), `00:30 – 02:30` (khuya), và `22:00 – 01:00 (+1 ngày)` (qua nửa đêm) trên cả cổng Khách và cổng Nhân viên → đều tìm phòng & lưu phiếu đúng.
3. **Lưới đặt phòng `MH07`:** Trên `1440px` hiển thị 4 phòng/hàng, trên `1280px` hiển thị 3 phòng/hàng, tablet 2 cột, mobile 1 cột — chữ thoáng, không chen lấn.
4. **Cập nhật "Đang hát" cho khách:** Nhân viên bấm *Nhận phòng* cho đơn đã xác nhận → khách nhận thông báo có mã phiên, `MH05` hiện badge **`Đang hát`** + banner mã phiên để gọi món, `MH01` cập nhật phòng thành `Đang hát`.
5. **Thanh toán kết thúc phiên:** Các đơn dịch vụ chưa giao tự chuyển `Đã hủy`, phiếu đặt → `Đã trả phòng`, phòng → `Đang dọn`.
6. **Build & test:** `cd backend && .\mvnw.cmd clean test`, `.\mvnw.cmd clean package -DskipTests`, `cd frontend && npm.cmd run build`.
