# Kế hoạch v4 — Ràng buộc giờ nhận phòng & giờ kết thúc phiên

> **Trạng thái:** Kế hoạch trước khi code — **chưa chỉnh sửa mã nguồn**.
> **Mục tiêu:** Không cho nhân viên nhận phòng sớm hơn giờ đặt quá **60 phút** và không cho kết thúc/thanh toán muộn hơn giờ kết thúc quá **60 phút**. Muốn sớm hơn hoặc muộn hơn thì phải **tạo đơn mới**.
> **Phạm vi:** Luồng Nhận phòng (`MH06`, `MH07`) → Gọi dịch vụ (không đổi) → Thanh toán kết thúc phiên (`MH09`), áp dụng cho cả đặt trước và khách vãng lai.

---

## 1. Hiện trạng và lỗ hổng từ code

| # | Vị trí hiện tại                          | Hành vi hiện tại                                                                                                                                                         | Lỗ hổng                                                                                                        |
| :-: | :------------------------------------------- | :-------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | :--------------------------------------------------------------------------------------------------------------- |
| 1 | `SoDoPhongService.moPhienHat()`            | Nhận phiếu `Đã xác nhận`; lấy `gioVao = req.gioVao` nếu có, nếu không lấy `phieuDat.gioBatDau`; **không kiểm tra** `gioVao` so với giờ đặt. | Có thể mở phòng sớm hơn giờ đặt nhiều giờ/ngày; có thể nhận phòng sau khi phiếu đã hết giờ. |
| 2 | `StaffBookingPage.handleNhanPhong()`       | `laMoSom()` chỉ hiện `window.confirm("… sớm hơn giờ hẹn. Vẫn nhận phòng?")` rồi vẫn gọi API.                                                               | Cảnh báo nhưng không chặn; không giới hạn 60 phút.                                                      |
| 3 | `RoomMapPage` (modal nhận phòng)         | Ô `<input type="time">` cho sửa `gioVao` tự do; không hiển thị khoảng giờ được phép.                                                                        | Nhân viên nhập giờ bất kỳ; giao diện không báo giới hạn.                                              |
| 4 | `BillingCalculationService.tinhTamTinh()`  | Nhận `gioVao`, `gioRa` từ request; chỉ kiểm tra `phutRa != phutVao` rồi cộng 24h nếu `phutRa < phutVao`.                                                     | Có thể sửa **giờ vào** hoặc đẩy **giờ ra** muộn tùy ý để thay đổi hóa đơn.        |
| 5 | `HoaDonCheckoutService.hoanTatThanhToan()` | Tính lại hóa đơn qua `tinhTamTinh()` rồi lưu.                                                                                                                      | Cùng lỗ hổng số 4; gọi API trực tiếp vẫn vượt ràng buộc được.                                     |
| 6 | `StaffBillingPage` (`MH09`)              | Cho phép sửa cả `gioVao` và `gioRa`; không hiển thị giờ ra tối đa.                                                                                            | Giao diện mời gọi sửa giờ; không có lối tắt “tạo đơn mới”.                                        |
| 7 | `PhienPhong`                               | Chỉ lưu `GioVao`, `GioRaDuKien` kiểu `LocalTime`; không lưu ngày của phiên.                                                                                   | Không so sánh được chính xác thời điểm tuyệt đối khi phiên qua nửa đêm.                         |

**Ghi chú dữ liệu:** `PhieuDatPhong` đã có `NgayHat`, `GioBatDau`, `GioKetThuc` (hỗ trợ qua đêm nhờ `KhungGioUtil`). `SoDoPhongResponse.LichDatSapToi` đã trả `ngayHat`, `gioBatDau`, `gioKetThuc`. `BillingOverviewResponse.PhongDangHat` chỉ trả `gioVao`, `gioRaDuKien`.

---

## 2. Quy tắc nghiệp vụ mới (đề xuất chốt)

Đơn vị so sánh: **phút**, lấy từ đồng hồ máy chủ (`Asia/Ho_Chi_Minh`), bỏ giây/mili-giây. Mọi mốc được quy đổi thành **ngày + giờ tuyệt đối** (`LocalDateTime`), không so sánh giờ trần.

### 2.1. Nhận phòng (mở phiên hát)

| Loại khách                                             | Giờ bắt đầu sớm nhất                           | Giờ bắt đầu muộn nhất                                               | Giờ vào ghi nhận                                                                                                                                                                       |
| :------------------------------------------------------- | :--------------------------------------------------- | :------------------------------------------------------------------------ | :---------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Có phiếu đặt trước** (`Đã xác nhận`) | `GioBatDau − 60 phút`                            | `GioKetThuc` (hết giờ đặt thì phiếu hết hiệu lực nhận phòng) | Thời điểm thực tế nhân viên nhận phòng (mặc định là giờ hiện tại; nếu nhân viên nhập thì phải nằm trong khoảng cho phép và không ở tương lai quá 5 phút). |
| **Khách vãng lai** (không phiếu)               | Không ràng buộc sớm (bắt đầu khi khách vào) | —                                                                        | Giờ nhân viên nhập (hoặc giờ hiện tại).                                                                                                                                           |

- Phiên vãng lai có **giờ kết thúc dự kiến = giờ vào + 2 giờ** (giữ nguyên quy ước hiện tại), áp dụng ràng buộc kết thúc muộn ở mục 2.2.
- **Ví dụ:** phiếu `19:30 – 22:00` ngày 23/12 → được nhận phòng từ `18:30` đến `22:00` ngày 23/12.
- **Qua đêm:** phiếu `22:00 – 01:00` ngày 23/12 (kết thúc ngày 24/12) → được nhận phòng từ `21:00` ngày 23/12 đến `01:00` ngày 24/12.
- Ngoài khoảng trên: **từ chối** (HTTP 400) kèm thông báo rõ và hướng dẫn **tạo đơn mới**. Không tự động dời/ghi đè phiếu cũ.
- Nếu nhân viên bấm nút “Nhận phòng nhanh” ở `MH07` (không gửi `gioVao`): máy chủ ghi nhận **giờ hiện tại** và kiểm tra khoảng cho phép. Trong khoảng sớm ≤ 60 phút: cho phép, hiện xác nhận “Nhận phòng sớm X phút (trong mức 60 phút)”.

### 2.2. Kết thúc / thanh toán phiên

| Loại phiên                       | Giờ ra sớm nhất               | Giờ ra muộn nhất                                                                                        |
| :--------------------------------- | :------------------------------- | :--------------------------------------------------------------------------------------------------------- |
| **Có phiếu đặt trước** | `GioVao` thực tế của phiên | `GioKetThuc (+1 ngày nếu qua đêm) + 60 phút`                                                        |
| **Khách vãng lai**         | `GioVao` thực tế của phiên | `GioRaDuKien (+1 ngày nếu qua đêm) + 60 phút` (phiên mới đặt `GioRaDuKien = GioVao + 2 giờ`) |

- **Giờ vào khi thanh toán bị khóa** theo `PhienPhong.GioVao` đã ghi lúc nhận phòng. Giao diện `MH09` chỉ hiển thị (không cho sửa); API nhận `gioVao` khác giá trị đã lưu → trả lỗi 400 “Giờ vào do hệ thống ghi nhận, không được chỉnh sửa.”
- Chỉ được sửa **giờ ra** trong khoảng `[GioVao, Giờ ra muộn nhất]`. Đúng mốc `+60 phút` vẫn hợp lệ; `+61 phút` bị chặn.
- **Ví dụ:** phiếu `19:30 – 22:00` → giờ ra tối đa `23:00`. Nhập `23:00` hợp lệ; `23:01` bị chặn.
- **Qua đêm:** phiếu `22:00 – 01:00` → giờ ra tối đa `02:00` ngày hôm sau.
- **Vãng lai:** vào `19:00` → dự kiến `21:00`, giờ ra tối đa `22:00`.
- Quy tắc phải được kiểm tra ở **cả** `tinhTamTinh` và `hoanTatThanhToan` (máy chủ là nơi quyết định cuối cùng, không tin dữ liệu gửi lên).

### 2.3. Quy tắc “tạo đơn mới”

- **Muốn bắt đầu sớm hơn mức cho phép:** giữ nguyên phiếu cũ; nhân viên lập **phiếu đặt mới** cho khung giờ sớm hơn (kiểm tra trống lịch như bình thường). Nếu khách không dùng phiếu cũ nữa, nhân viên hủy phiếu cũ theo quy trình hủy hiện có.
- **Muốn kết thúc muộn hơn mức cho phép:** không sửa giờ phiên đang chạy và không sửa hóa đơn. Nhân viên phải:
  1. Thanh toán và đóng phiên hiện tại trong mức tối đa cho phép.
  2. Tạo **đơn mới** (đặt phòng hoặc khách vãng lai) cho thời gian tăng thêm, sau khi kiểm tra phòng trống/dọn xong.
- **Không tự động** cộng giờ, không tự động tách hóa đơn, không tự động hủy phiếu cũ.
- Mọi thông báo lỗi nghiệp vụ có kèm nút/đường dẫn **“Tạo đơn mới”** mở màn hình lập phiếu nhân viên `/dat-phong` với thông tin điền sẵn (mã phòng/loại phòng, ngày, giờ mong muốn, số điện thoại khách nếu có).

---

## 3. Thiết kế kỹ thuật

### 3.1. Backend

1. **Lưu ngày của phiên** — `entity/PhienPhong.java`

   - Thêm trường `LocalDate ngayVao` (cột `NgayVao`, `ddl-auto=update` tự thêm cột).
   - Gán khi mở phiên. Với dữ liệu cũ/seed chưa có `NgayVao`: nếu có phiếu đặt thì lấy `phieuDat.ngayHat`; nếu không thì lấy `LocalDate.now()`.
   - Cập nhật `DataSeeder` để các phiên mẫu có `ngayVao = LocalDate.now()`.
2. **Bộ tính mốc ràng buộc dùng chung** — thêm `service/ThoiGianRangBuocUtil.java` (hoặc mở rộng `KhungGioUtil`)

   - Hằng số: `PHUT_CHO_PHEP = 60`, `THOI_LUONG_VANG_LAI_PHUT = 120`.
   - Hàm thuần (dễ test):
     - `khoangNhanPhong(PhieuDatPhong)` → `(somNhat, muonNhat)` dạng `LocalDateTime`, xử lý qua đêm.
     - `gioRaToiDa(PhienPhong, PhieuDatPhong)` → `LocalDateTime` = kết thúc đặt/dự kiến + 60 phút (cộng ngày nếu qua đêm).
     - `phanGiaiGioTrongNgay(LocalTime gio, LocalDateTime tu, LocalDateTime den)` → chọn ngày + giờ phù hợp trong `[tu, den]` (hỗ trợ nhập giờ qua nửa đêm), trả lỗi nếu không có mốc hợp lệ.
3. **Chặn nhận phòng sớm/muộn** — `service/SoDoPhongService.moPhienHat()`

   - Có phiếu: tính `somNhat`, `muonNhat`; xác định `gioVaoThucTe` (từ request nếu có, nếu không thì giờ hiện tại bỏ giây) và kiểm tra nằm trong `[somNhat, muonNhat]` và không vượt quá hiện tại + 5 phút.
   - Thông báo lỗi cụ thể:
     - Sớm quá: `Chỉ được nhận phòng sớm tối đa 60 phút (từ HH:mm ngày dd/MM/yyyy). Vui lòng tạo đơn mới nếu khách muốn bắt đầu sớm hơn.`
     - Muộn quá: `Đã quá giờ nhận phòng của phiếu (kết thúc HH:mm ngày dd/MM/yyyy). Vui lòng tạo đơn mới.`
   - Lưu `phien.setNgayVao(ngayVaoThucTe)`, `gioVao` theo giờ thực tế; giữ nguyên `gioRaDuKien` và toàn bộ logic gửi thông báo hiện có.
   - Vãng lai: lưu `ngayVao` theo giờ vào đã chọn.
4. **Chặn sửa giờ khi tính tiền & thanh toán** — `BillingCalculationService.tinhTamTinh()`, `HoaDonCheckoutService.hoanTatThanhToan()`

   - Khi có phiên mở:
     - Nếu request gửi `gioVao` khác `phien.gioVao` → lỗi 400.
     - Phân giải `gioRa` thành `LocalDateTime` trong khoảng `[GioVao, gioRaToiDa]`. Nếu vượt `gioRaToiDa` → lỗi 400: `Giờ ra vượt quá mức tối đa HH:mm ngày dd/MM/yyyy (chỉ được muộn tối đa 60 phút). Vui lòng thanh toán phiên hiện tại rồi tạo đơn mới cho thời gian tăng thêm.`
     - Nếu `gioRa` không nằm sau `GioVao` theo thời gian tuyệt đối → lỗi 400.
   - Sau khi hợp lệ, tiếp tục dùng động cơ tính hóa đơn hiện có (TS01, khung giờ, ưu đãi, dịch vụ) không đổi kết quả tính.
   - `HoaDonCheckoutService` gọi lại `tinhTamTinh` nên ràng buộc được áp dụng hai lần; giữ nguyên lưu `HoaDon`, tích điểm, đóng phiên, chuyển `Đang dọn`.
5. **Bổ sung DTO (chỉ thêm trường, không phá API cũ)**

   - `BillingOverviewResponse.PhongDangHat`: thêm `gioRaToiDa` (HH:mm), `ngayVao` (ISO), `laKhachVangLai` (boolean), `gioDatKetThuc` (HH:mm, có thể null), `ngayHatDat` (ISO, có thể null).
   - `BillPreviewResponse`: thêm `gioRaToiDa`, `ngayRaToiDa` (hoặc chuỗi hiển thị `gioRaToiDaText`).
   - `SoDoPhongResponse.PhienHienTai`: thêm `gioRaToiDa`.
   - `SoDoPhongResponse.LichDatSapToi`: đã có `ngayHat`, `gioBatDau`, `gioKetThuc`; có thể thêm `gioNhanSomNhat` để hiển thị thống nhất.

### 3.2. Frontend

1. **`frontend/src/pages/internal/RoomMapPage.jsx` (`MH06`) — modal nhận phòng**

   - Dùng `Time24Select` cho “Giờ bắt đầu hát” thay `<input type="time">`.
   - Khi chọn phiếu: hiển thị dòng gợi ý `Được nhận phòng từ HH:mm đến HH:mm ngày dd/MM`; mặc định giờ vào = giờ hiện tại (hoặc giờ hẹn nếu đang trong khoảng).
   - Vãng lai: ghi chú `Dự kiến 2 giờ — tối đa +60 phút`.
   - Kiểm tra sớm ở giao diện; nếu sai vẫn hiện lỗi từ máy chủ trong `alert-danger` kèm nút **“Tạo đơn mới”** (điều hướng `/dat-phong?...`).
   - Không tự ý đổi giờ hẹn hoặc tự tạo đơn khi bấm lưu.
2. **`frontend/src/pages/internal/StaffBookingPage.jsx` (`MH07`) — tab lịch đặt**

   - Thay `laMoSom()` + `window.confirm` bằng kiểm tra chặt:
     - Hiện tại < `bắt đầu − 60 phút` hoặc > `kết thúc`: chặn, hiện `scheduleAlert` lỗi kèm nút **“Tạo đơn mới”**.
     - Trong khoảng sớm ≤ 60 phút: hiện xác nhận nhẹ “Nhận phòng sớm X phút (trong mức cho phép 60 phút)”.
   - Nút “Nhận phòng” vẫn gửi `{ trangThaiMoi: 'Đang hát', maPhieuDat }`; máy chủ ghi nhận giờ hiện tại.
   - Đọc tham số truy vấn `?maPhong=&gioBatDau=&gioKetThuc=&sdt=&moi=1` để điền sẵn form lập phiếu mới (phục vụ nút “Tạo đơn mới”).
3. **`frontend/src/pages/internal/StaffBillingPage.jsx` (`MH09`) — thanh toán**

   - “Giờ vào” chuyển thành ô chỉ đọc/disabled, lấy từ phiên.
   - “Giờ ra” dùng `Time24Select`; hiển thị `Tối đa HH:mm` kèm ngày nếu qua nửa đêm.
   - Khi giờ ra vượt mức: hiển thị `alert-danger` từ máy chủ, khóa nút thanh toán, kèm nút **“Tạo đơn mới”** (ghi rõ: cần thanh toán phiên hiện tại trước rồi mới tạo đơn cho thời gian thêm).
   - Khi đổi phòng, nạp lại giờ vào thực tế và giờ ra mặc định của phiên.
4. **Tiện ích dùng chung** — `frontend/src/utils/khungGio.js`: thêm hàm tính khoảng nhận phòng, giờ ra tối đa, định dạng ngày giờ tuyệt đối và `laQuaGio` để `MH06`, `MH07`, `MH09` dùng chung logic hiển thị.

---

## 4. Kịch bản kiểm chứng (acceptance)

| # | Bước                                                                                            | Kết quả mong đợi                                                                                    |
| :-: | :------------------------------------------------------------------------------------------------ | :------------------------------------------------------------------------------------------------------ |
| 1 | Phiếu hôm nay `19:30 – 22:00`; lúc `18:29` bấm nhận phòng                              | Bị chặn: sớm quá 60 phút, có nút “Tạo đơn mới”.                                            |
| 2 | Cùng phiếu; nhận phòng lúc `18:30` và lúc `19:15`                                      | Cho phép; phiên ghi `GioVao` đúng giờ thực tế.                                                 |
| 3 | Cùng phiếu; lúc `22:01` mới nhận phòng                                                    | Bị chặn: quá giờ nhận phòng, phải tạo đơn mới.                                               |
| 4 | Cùng phiên; thanh toán với giờ ra `22:00`                                                  | Hợp lệ.                                                                                               |
| 5 | Cùng phiên; thanh toán với giờ ra `23:00`                                                  | Hợp lệ (đúng +60 phút).                                                                            |
| 6 | Cùng phiên; thanh toán với giờ ra `23:01` (cả trên giao diện lẫn gọi API trực tiếp) | Bị chặn 400 kèm thông báo và hướng dẫn tạo đơn mới.                                        |
| 7 | Gọi API thanh toán với `gioVao` sửa thành `18:30` khác giờ phiên                      | Bị chặn 400: giờ vào không được chỉnh sửa.                                                    |
| 8 | Phiếu qua đêm `22:00 – 01:00`: nhận lúc `21:00`, trả lúc `02:00`                    | Hợp lệ; trả lúc `02:01` bị chặn.                                                                |
| 9 | Khách vãng lai vào `19:00`: trả lúc `22:00` hợp lệ; `22:01` bị chặn                | Đúng quy tắc dự kiến 2h + tối đa 60 phút.                                                       |
| 10 | Nhấn “Tạo đơn mới” từ thông báo lỗi                                                    | Mở `/dat-phong` điền sẵn phòng/giờ/số điện thoại; không làm thay đổi phiếu/phiên cũ. |

**Test tự động:**

- Cập nhật/thêm test trong `SoDoPhongTest`, các test thanh toán hiện có (`CheckoutAndLoyaltyTest`, test billing nếu có) cho các mốc: đúng biên −60/+60, vượt biên −61/+61, qua đêm, vãng lai, sửa `gioVao`.
- Test dùng mốc giờ tương đối so với `LocalDateTime.now()` để không phụ thuộc giờ chạy; rà lại các test đang mở phiên với giờ cố định để tránh hỏng do ràng buộc mới.
- Chạy `./mvnw.cmd clean test` và `npm.cmd run build`; sau đó kiểm tra trực quan 3 màn hình `MH06`, `MH07`, `MH09` bằng Chrome.

---

## 5. Thứ tự triển khai

1. **Giai đoạn 1 — Nền tảng & nhận phòng:** thêm `PhienPhong.ngayVao`, util thời gian, `DataSeeder`; sửa `SoDoPhongService.moPhienHat()` + DTO `SoDoPhongResponse`.
2. **Giai đoạn 2 — Tính tiền & thanh toán:** sửa `BillingCalculationService.tinhTamTinh()` và DTO overview/preview.
3. **Giai đoạn 3 — Giao diện:** `RoomMapPage`, `StaffBookingPage`, `StaffBillingPage`, util FE, luồng “Tạo đơn mới” điền sẵn.
4. **Giai đoạn 4 — Kiểm chứng:** bổ sung/sửa test backend, build frontend, chạy thử các kịch bản mục 4.

---

## 6. Điểm cần xác nhận trước khi code

Nếu không có ý kiến khác, triển khai theo mặc định sau:

1. **Hạn nhận phòng muộn nhất** của phiếu đặt = giờ kết thúc đặt (`GioKetThuc`). Quá mốc này phải tạo đơn mới.
2. **Giờ bắt đầu ghi nhận** là giờ thực tế nhận phòng (mặc định giờ hiện tại), không còn tự động lấy giờ hẹn khi nhận sớm.
3. **Khách vãng lai** giữ dự kiến 2 giờ, tối đa kết thúc muộn +60 phút.
4. **Giờ vào ở màn hình thanh toán bị khóa**, chỉ được sửa giờ ra trong giới hạn.
5. **Đơn mới** do nhân viên chủ động tạo; hệ thống không tự hủy phiếu cũ và không tự cộng giờ.
6. Phạm vi **chỉ áp dụng cho cổng nội bộ** (nhận phòng & thanh toán); khách hàng tự đặt qua `/khach-dat-phong` giữ nguyên quy tắc đặt lịch hiện tại.
