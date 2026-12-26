# Kịch bản quay video demo — Phần mềm quản lý Karaoke Xuân Huy

- **Thời lượng chính:** ~14 phút (khung 10–15 phút; có ghi chú chỗ cắt ngắn nếu cần).
- **Hình thức:** quay 1 màn hình, có lời thoại đầy đủ (đọc trực tiếp khi quay hoặc thu riêng rồi chèn).
- **Phạm vi:** toàn bộ giao diện 16 màn hình MH01–MH16, 3 vai trò (Khách hàng, Nhân viên, Quản lý), 6 quy trình nghiệp vụ chính và các tình huống ngoại lệ. Không quay code, CSDL hay tài liệu thiết kế.
- **Tài liệu tham chiếu:** `thông tin/báo cáo_da_cap_nhat.docx` và mã nguồn hiện tại (`frontend/src`, backend seed).

---

## 1. Chuẩn bị trước khi bấm ghi (không tính thời lượng)

### 1.1. Reset dữ liệu về seed trước khi quay (bắt buộc)
> Quan trọng: DB hiện tại có thể đã lệch so với seed do các lần test trước (ví dụ P01 đang Đang hát, VIP01 đang Đang dọn, hóa đơn đã tới HD-0020). Kịch bản giả định dữ liệu sạch sau seed, nên luôn reset trước khi quay.
1. Tại thư mục gốc dự án, xóa volume và dựng lại MySQL:
   - `docker compose down -v`
   - `docker compose up -d`
2. Chạy lại backend để `DataSeeder` nạp dữ liệu mẫu (chạy từ IDE, hoặc trên Git Bash: `cd backend && ./mvnw spring-boot:run`).
3. Chạy frontend: `cd frontend && npm run dev`.
4. Kiểm tra nhanh trạng thái seed (đối chiếu bảng 1.3): P01, P03, P04, L01, VIP01 Trống; P02 Đang dọn; L02 Bảo trì; P05, VIP02, VIP03 Đang hát; hóa đơn mới nhất là HD-0018.

### 1.2. Khởi động hệ thống
1. Mở trình duyệt tại địa chỉ frontend (mặc định `http://localhost:5173`).
2. Dùng cửa sổ trình duyệt sạch: tắt bookmark bar, ẩn các tab không liên quan, thu phóng 100% (nếu chữ nhỏ trong video có thể 110%).
3. Khung hình đề xuất 1920×1080, chỉ quay vùng nội dung web.
4. Chuẩn bị sẵn **Chrome ẩn danh (InPrivate)** để đăng nhập sẵn `nhanvien2 / 123456` — dùng cho cảnh khóa tài khoản thu hồi phiên tức thì ở C15. Không bấm đăng xuất tab này.

### 1.3. Dữ liệu mẫu sau khi seed (không cần tạo tay)
| Trạng thái | Phòng |
| :-- | :-- |
| Trống | P01, P03, P04, L01, VIP01 |
| Đang dọn | P02 |
| Bảo trì | L02 |
| Đang hát | P05 (mã phiên `P05-8421`, khách Mai Giang Đông Gun — Vàng, cọc 150.000đ), VIP02 (`VIP02-3915`, Nguyễn Phương Bình — Bạc, cọc 200.000đ), VIP03 (`VIP03-6204`, Lê Hoàng Nam — Thường, cọc 200.000đ) |

- 10 phòng, 4 loại phòng: Nhỏ (120k/h), Thường (150k/h), Lớn (260–280k/h), VIP (250–320k/h).
- 3 khung giờ: Giờ thường (00–17h, hệ số 1.0), Cao điểm (17–24h, 1.2), Cuối tuần/ngày lễ (1.35).
- Thực đơn: 9 món đang bán + 1 món ngừng bán (Hạt hướng dương). Tồn thấp: Khô bò vắt chanh còn 3, Đĩa trái cây lớn còn 7; **Coca-Cola (DV09) tồn 0**; Nước suối còn 45.
- Đơn chờ xác nhận: `DV-0008` (P05: 4 Heineken + 1 Khô mực), `DV-0007` (VIP02: 3 Trà đào + 2 Khoai tây).
- Đơn đã giao: `DV-0004` (P05), `DV-0005` (VIP02), `DV-0006` (VIP03)...
- Khiếu nại chờ xử lý: `KN-0003` (VIP02, khách phản ánh Bia Tiger 6 → 4 lon, đề xuất giờ ra 21:30). Lịch sử có `KN-0002` (đã chấp nhận), `KN-0001` (đã từ chối).
- Phiếu nhập chờ duyệt: `NH-0016` (Coca-Cola 48 lon), `NH-0015` (Bia Tiger 48 lon + Khô bò 20 gói). Đã duyệt: NH-0014, NH-0013, NH-0011; đã từ chối: NH-0012.
- Hóa đơn lịch sử: `HD-0011` → `HD-0018`.
- Tham số mặc định: TS01=15 phút làm tròn, TS02=15 phút giữ phòng, TS03=1.20, TS04=1.35, TS05=5%, TS06=10%, TS07=10.000đ/điểm, TS08=50 điểm, TS09=150 điểm, TS10=5.

### 1.4. Tài khoản demo
| Vai trò | Đăng nhập | Mật khẩu | Ghi chú |
| :-- | :-- | :-- | :-- |
| Khách hàng (Vàng) | `0988123456` | `123456` | Mai Giang Đông Gun, chủ phòng P05 đang hát |
| Khách hàng (Bạc) | `0912345678` | `123456` | Nguyễn Phương Bình, chủ phòng VIP02 |
| Khách đi cùng (không có phòng) | `0934555666` | `123456` | Trần Thị Minh Anh — dùng cho cảnh tùy chọn C4b nhập mã phiên |
| Nhân viên | `nhanvien` | `123456` | Phạm Thái Tùng |
| Nhân viên 2 | `nhanvien2` | `123456` | Vũ Đức Huy — mở sẵn ở cửa sổ ẩn danh |
| Quản lý | `quanly` | `123456` | Nguyễn Xuân Huy |

Trên trang đăng nhập có nút điền nhanh tài khoản khách và nhân sự — nên dùng để tránh gõ sai.

### 1.5. Chọn giờ cho cảnh đặt phòng (C3) và nhận phòng (C7)
- Chọn **ngày hôm nay**, giờ nhận phòng = **giờ hiện tại + 30 phút**, giờ kết thúc = **+1 giờ** (ví dụ quay lúc 14:20 → chọn 14:50–15:50). Lý do: hệ thống chỉ cho nhận phòng sớm tối đa 60 phút so với giờ hẹn.
- Nếu quay sát nửa đêm, chọn khung giờ ngày mai và bỏ bước nhận phòng live (chỉ nói lời thoại).
- Chọn loại phòng **Thường**, 8 người để chắc chắn có phòng trống (P03 hoặc P04).

### 1.6. Quy ước khi quay
- Di chuyển chuột chậm, dừng 1–2 giây ở mỗi thông báo/thành công để người xem đọc kịp.
- Khi chuyển vai trò: bấm `Đăng xuất` → đăng nhập tài khoản mới. Có thể cắt ghép giữa các phần A/B/C.
- Nên thu lời thoại theo từng cảnh rồi ghép (dễ sửa), hoặc đọc trực tiếp theo kịch bản.
- Các cảnh có ghi **(tùy chọn)** có thể bỏ nếu thời gian gấp; tổng kịch bản chính vẫn đủ chức năng.

---

## 2. Kịch bản chi tiết

### Phần 0 — Mở đầu

#### Cảnh 0 | 0:00 – 0:35 | Trang chủ khách (chưa đăng nhập)
**Thao tác**
- Mở `/` (trang chủ). Để banner tự chạy hoặc bấm mũi tên chuyển 1–2 slide.
- Đưa chuột lướt qua thanh điều hướng trên: `Trang chủ`, `Đặt phòng`, `Gọi dịch vụ`, `Phiếu của tôi`.

**Lời thoại**
> "Xin chào thầy và các bạn. Đây là video demo phần mềm quản lý quán Karaoke Xuân Huy. Hệ thống phục vụ ba vai trò: Khách hàng, Nhân viên và Quản lý, với mười sáu màn hình chức năng. Video sẽ đi theo một ngày vận hành thực tế: khách tra cứu và đặt phòng, gọi dịch vụ tại phòng; nhân viên mở phòng, ghi món, nhập hàng, thanh toán và in hóa đơn; quản lý duyệt kho, xử lý khiếu nại, cấu hình hệ thống và xem báo cáo. Quán có mười phòng: Nhỏ, Thường, Lớn và VIP."

---

### Phần A — Cổng Khách hàng (0:35 – 4:50)

#### Cảnh 1 | 0:35 – 1:25 | MH01 — Trang chủ & Tra cứu công khai
**Thao tác**
- Để banner tự chuyển (3 giây/slide), chỉ vào nút chấm/mũi tên nếu cần.
- Cuộn nhẹ xuống khu vực tab `Danh sách phòng` → bấm `Bảng giá khung giờ` → bấm `Thực đơn dịch vụ`.
- Gõ thử vào ô tìm kiếm "tìm phòng hoặc thực đơn" (ví dụ `trà đào`) rồi xóa; bấm 1 thẻ danh mục nhanh (ví dụ `Phòng VIP`).
- Cuộn xuống footer (hotline, giờ mở cửa, liên kết nhanh).

**Lời thoại**
> "Đây là cổng tra cứu công khai. Banner tự động chuyển năm ảnh giới thiệu về không gian, ưu đãi và chương trình thành viên. Ngay bên dưới là ba tab tra cứu: Danh sách phòng theo bốn loại, Bảng giá khung giờ và Thực đơn dịch vụ. Bảng giá thể hiện rõ giá theo loại phòng và hệ số khung giờ: giờ thường hệ số một phẩy không, giờ cao điểm từ mười bảy đến hai mươi bốn giờ hệ số một phẩy hai, cuối tuần và ngày lễ hệ số một phẩy ba lăm; thời lượng hát được làm tròn theo mốc mười lăm phút. Ô tìm kiếm giúp khách tìm nhanh phòng hoặc món ăn. Khách chưa đăng nhập vẫn tra cứu được; khi muốn đặt phòng thì bấm Đặt phòng ngay."

#### Cảnh 2 | 1:25 – 1:55 | MH02 — Đăng nhập / Đăng ký
**Thao tác**
- Bấm `Đăng nhập` ở góc phải trên (hoặc mở `/dang-nhap`).
- Bấm nhanh tab `Đăng ký` cho thấy các trường: Số điện thoại, Họ và tên, Email nhận thông báo, Mật khẩu. Không bấm tạo.
- Chuyển lại tab `Khách hàng` → bấm nút điền nhanh `Mai Giang Đông Gun (Vàng)` → bấm `Đăng nhập`.

**Lời thoại**
> "Trang đăng nhập hỗ trợ ba nhóm: Khách hàng đăng nhập bằng số điện thoại, khách mới có thể đăng ký tài khoản chỉ với số điện thoại, họ tên, email và mật khẩu; và cổng nội bộ cho Nhân viên, Quản lý. Video dùng tài khoản mẫu Mai Giang Đông Gun, hạng Vàng, mật khẩu một hai ba bốn năm sáu."

#### Cảnh 3 | 1:55 – 3:05 | MH03 — Đặt phòng trực tuyến
**Thao tác**
- Vào `Đặt phòng` hoặc bấm `Đặt phòng ngay` ở trang chủ.
- Chọn `Loại phòng` = Thường; `Số người` = 8; `Ngày hát` = hôm nay; `Giờ nhận phòng` = giờ hiện tại + 30 phút; `Giờ kết thúc dự kiến` = +1 giờ.
- (Ngoại lệ — nhanh, ~8 giây): đặt Giờ kết thúc **trùng** Giờ nhận phòng (ví dụ 19:00 → 19:00) → bấm `Kiểm tra phòng` → thấy cảnh báo đỏ "Khung giờ không hợp lệ: giờ kết thúc phải sau giờ nhận phòng (ca qua đêm tối đa 12 giờ)." → sửa lại giờ đúng. Lưu ý: không dùng cặp như 22:00 → 01:00 vì hệ thống hỗ trợ ca qua nửa đêm (+1 ngày); lỗi chỉ xảy ra khi thời lượng bằng 0 hoặc vượt 12 giờ.
- Bấm `Kiểm tra phòng` → danh sách `Chọn phòng trống phù hợp` hiện ra (P03, P04…). Bấm chọn P03 (hoặc phòng trống đầu tiên).
- Nhập `Yêu cầu thêm (nếu có)`: "Chuẩn bị thêm 1 micro".
- Bấm `Gửi yêu cầu đặt phòng` → chờ thông báo thành công (phiếu trạng thái Chờ xác nhận).

**Lời thoại**
> "Khách chọn loại phòng, số người và khung giờ mong muốn rồi bấm Kiểm tra phòng. Hệ thống tự lọc các phòng không bảo trì, đủ sức chứa và không trùng khung giờ với phiếu đã có, sau đó trả về danh sách phòng trống kèm giá. Hệ thống hỗ trợ cả ca qua nửa đêm: nếu giờ kết thúc nhỏ hơn hoặc bằng giờ nhận phòng thì được hiểu là cộng thêm một ngày, miễn là thời lượng không quá mười hai giờ; ví dụ 22:00 đến 01:00 là hợp lệ. Nếu chọn giờ kết thúc trùng giờ nhận phòng hoặc ca dài quá mười hai giờ, hệ thống báo lỗi khung giờ không hợp lệ ngay. Video chọn phòng Thường cho tám người, nhập yêu cầu thêm và gửi. Phiếu được tạo ở trạng thái Chờ xác nhận và giữ phòng tạm. Theo tham số TS02, nếu quá thời gian giữ phòng, mặc định mười lăm phút, mà chưa được xử lý hoặc khách chưa đến, hệ thống sẽ tự động hủy phiếu và giải phóng phòng."

#### Cảnh 4 | 3:05 – 4:10 | MH04 — Gọi dịch vụ tại phòng
**Thao tác**
- Vào `Gọi dịch vụ`.
- Chỉ vào thẻ đầu trang: `Gọi dịch vụ — Phòng P05 (Phòng 05)`, nhãn `Mã phiên: P05-8421`, badge `Chủ phòng đang hát`.
- Lọc nhóm `Thức uống` → bấm thêm `Bia Tiger (lon)` ×2, `Trà đào cam sả` ×1 (hoặc dùng nút cộng trong thực đơn).
- Thử thêm `Coca-Cola (lon)` (tồn 0) để thấy cảnh báo không đủ tồn kho (nếu có thông báo), rồi xóa khỏi giỏ nếu cần.
- Kiểm tra `Giỏ dịch vụ` → bấm `Gửi yêu cầu phục vụ` → thông báo thành công.

**Lời thoại**
> "Màn hình gọi dịch vụ được khóa theo phiên phòng đang hát để tránh gọi nhầm phòng. Vì tài khoản này là chủ phòng P05, hệ thống tự mở khóa và hiển thị rõ mã phiên P05-8421; khách đi cùng không phải chủ phòng sẽ phải nhập đúng mã phiên này mới gọi được. Khách chọn món theo nhóm, thêm vào giỏ và gửi yêu cầu. Hệ thống kiểm tra tồn kho trước khi nhận đơn; món đã hết như Coca-Cola sẽ không đủ tồn để gọi. Đơn mới được tạo ở trạng thái Chờ xác nhận và chuyển ngay tới màn hình Nhân viên."

#### (Tùy chọn) Cảnh 4b | +25 giây | Khách đi cùng nhập mã phiên
**Thao tác**
- Đăng xuất → đăng nhập `0934555666 / 123456` (Trần Thị Minh Anh, chưa có phòng đang hát).
- Vào `Gọi dịch vụ` → màn hình `Xác thực phòng đang hát để gọi dịch vụ`.
- Nhập mã sai (ví dụ `P05-0000`) → bấm `Mở khóa phòng` → thấy thông báo lỗi.
- Nhập `P05-8421` → bấm `Mở khóa phòng` → vào được phòng, badge `Đã xác thực mã phiên`; chỉ ra nút `Đổi mã phiên phòng`.
- Đăng xuất, đăng nhập lại tài khoản khách chính nếu cần cho cảnh sau.

**Lời thoại**
> "Với khách đi cùng không phải chủ phòng, hệ thống bắt buộc nhập mã phiên phòng do nhân viên cấp khi nhận phòng. Nhập sai mã sẽ bị chặn; nhập đúng P05-8421 mới mở khóa gọi món."

#### Cảnh 5 | 4:10 – 4:50 | MH05 — Phiếu của tôi
**Thao tác**
- Vào `Phiếu của tôi` (`/khach-lich-su`).
- Chỉ vào 3 thẻ chỉ số: `Hạng thành viên` (Vàng, giảm 10%), `Điểm tích lũy`, `Tổng số phiếu đặt`.
- Chỉ vào thẻ **Phòng của bạn đang hát**: badge `Đang hát`, `P05`, `Phòng 05`, `Vào lúc...`, `Mã phiên phòng: P05-8421`, nút `Gọi dịch vụ ngay`.
- Cuộn xuống bảng `Lịch sử đặt phòng`: chỉ phiếu vừa gửi đang `Chờ xác nhận` và nút `Hủy yêu cầu`; bấm thử `Hủy yêu cầu` → hộp thoại nhập lý do hiện ra → bấm Hủy/đóng để không hủy phiếu (phiếu này sẽ được nhân viên xác nhận ở C7). Nếu muốn hủy thật, tạo 2 phiếu từ C3: hủy 1 phiếu, giữ 1 phiếu.
- Cuộn xuống `Đơn dịch vụ đã gọi` (đơn mới gửi + các đơn đã giao).

**Lời thoại**
> "Trang Phiếu của tôi tổng hợp hạng thành viên, điểm tích lũy và toàn bộ phiếu đặt. Thẻ Phòng của bạn đang hát làm mới giao diện gần đây: mã phòng P05 và tên Phòng 05 hiển thị lớn, kèm giờ vào, mã phiên phòng P05-8421 và nút gọi dịch vụ ngay. Bên dưới là lịch sử đặt phòng với trạng thái rõ ràng, phiếu mới đang Chờ xác nhận; khách chỉ được tự hủy phiếu ở trạng thái Chờ xác nhận và phải nhập lý do. Cuối trang là các đơn dịch vụ khách đã gọi."

---

### Phần B — Cổng Nhân viên (4:50 – 10:45)

#### Cảnh 6 | 4:50 – 5:55 | Đăng nhập nội bộ + MH06 Sơ đồ phòng
**Thao tác**
- `Đăng xuất` → mở `/dang-nhap`, tab cổng nội bộ → bấm điền nhanh `Nhân viên` → `Đăng nhập cổng nội bộ`.
- Chỉ vào sidebar: nhóm `Vận hành quán` (Sơ đồ phòng, Đặt phòng, Gọi dịch vụ, Thanh toán, Nhập hàng) và nhóm `Giám sát & Phê duyệt` / `Quản trị hệ thống` (chỉ Quản lý mới thấy đầy đủ). Chỉ vào chuông thông báo góc phải.
- Ở `Sơ đồ phòng`: chỉ 4 thẻ KPI (Phòng Trống, Đang hát, Đang dọn, Bảo trì), thanh lọc trạng thái, chú giải 4 màu, lưới 10 phòng.
- Bấm ô phòng **P05**: xem panel phải — khách đứng tên, mã phiên phòng, tiền cọc, lịch đặt sắp tới, nút `Gọi dịch vụ`, `Thanh toán`.
- Bấm ô phòng **P02** (Đang dọn) → bấm `Đã dọn xong → Trống` → thông báo thành công, P02 chuyển xanh.
- (Ngoại lệ): bấm ô **L02** (Bảo trì) → `Cập nhật trạng thái` → chọn `Đang hát` → `Lưu thay đổi` → hệ thống báo phòng Bảo trì phải chuyển về Trống trước → đóng modal (Hủy).

**Lời thoại**
> "Sau khi đăng nhập cổng nội bộ bằng tài khoản nhân viên, sidebar chỉ hiển thị các chức năng vận hành và nhóm chức năng quản lý. Chuông thông báo tự cập nhật mỗi bốn giây để báo phiếu đặt và phiếu gọi món mới. Sơ đồ phòng hiển thị bốn chỉ số trạng thái, lưới mười phòng theo bốn màu và bộ lọc. Bấm vào phòng đang hát P05 để xem khách, mã phiên, tiền cọc và lịch đặt sắp tới, kèm nút chuyển nhanh sang gọi dịch vụ hoặc thanh toán. Nhân viên xử lý xong dọn phòng P02 bằng nút Đã dọn xong. Với phòng đang Bảo trì như L02, hệ thống chặn chuyển thẳng sang Đang hát, bắt buộc đưa về Trống trước để đảm bảo đúng quy trình."

#### Cảnh 7 | 5:55 – 7:15 | MH07 — Đặt phòng 3 tab
**Thao tác**
- Vào `Đặt phòng`.
- **Tab 1 `Lập phiếu & Lưới trạng thái phòng`**: chỉ khu `Khung giờ & nhu cầu đặt phòng` (Loại phòng, Ngày hát, Giờ bắt đầu, Giờ kết thúc, Số người); chỉ lưới trạng thái phòng theo màu.
  - Chọn loại Thường, ngày hôm nay, giờ bắt đầu = giờ hiện tại, kết thúc = +1 giờ, 2 người.
  - Bấm chọn 1 phòng trống (ví dụ P01) trên lưới.
  - Nhập `Số điện thoại khách`: `0988123456` → hệ thống nhận diện khách và hạng thành viên; nhập Số người, Tiền cọc (ví dụ 100000), ghi chú.
  - Bấm `Lập phiếu & Xác nhận ngay` → thông báo thành công (phiếu `Đã xác nhận`).
- **Tab 2 `Yêu cầu chờ xác nhận`**: chỉ phiếu online khách vừa gửi ở C3 → bấm `✓ Xác nhận` → thông báo; chỉ nút `Hủy` (có nhập lý do) để demo trường hợp từ chối.
- **Tab 3 `Tất cả phiếu đặt theo Ngày & Giờ`**: chỉ bộ lọc ngày/loại phòng/trạng thái, danh sách phiếu hôm nay sắp xếp theo giờ. Tìm phiếu của khách vừa được xác nhận, bấm `Nhận phòng` → xác nhận hộp thoại (nhận sớm trong 60 phút) → phòng chuyển `Đang hát` và sinh mã phiên mới.
  - (Nếu thời điểm quay không cho nhận phòng, bỏ thao tác live này và chỉ nói lời thoại.)
- (Tùy chọn ngoại lệ): ở Tab 1 chọn đúng khung giờ + phòng vừa đặt để thấy hệ thống không trả phòng trùng / báo lỗi trùng khung giờ.

**Lời thoại**
> "Màn hình đặt phòng có ba tab. Tab một vừa lập phiếu tại quầy vừa hiển thị lưới trạng thái mười phòng theo bốn màu để nhân viên chọn phòng trực quan. Hệ thống kiểm tra chống trùng khung giờ, nhận diện khách qua số điện thoại và lưu phiếu Đã xác nhận ngay. Tab hai dành cho các yêu cầu online đang Chờ xác nhận: nhân viên đối chiếu lịch phòng rồi Xác nhận, hệ thống gán nhân viên xác nhận và gửi thông báo cho khách, hoặc Hủy kèm lý do. Tab ba là toàn bộ lịch đặt theo ngày và giờ, mặc định hôm nay. Khi khách đến, nhân viên bấm Nhận phòng để mở phòng; hệ thống cho nhận sớm tối đa sáu mươi phút, tự sinh phiên phòng và mã phiên bốn số. Nếu chọn phòng đã kín giờ, hệ thống sẽ báo trùng lịch. Phiếu quá hạn giữ phòng TS02 mà khách chưa đến sẽ bị tự động hủy."

#### Cảnh 8 | 7:15 – 8:15 | MH08 — Gọi dịch vụ & quản lý tồn kho
**Thao tác**
- Vào `Gọi dịch vụ`.
- Chỉ khu `Đơn chờ xác nhận`: thấy đơn online `DV-0008` (P05), `DV-0007` (VIP02) và đơn khách vừa gửi ở C4. Chỉ các cột tồn kho/cảnh báo tồn thấp (Khô bò tồn 3, Đĩa trái cây tồn 7).
- Bấm `✓ Xác nhận & Giao` cho **đơn khách vừa gửi** → thông báo trừ kho và cộng vào hóa đơn phòng.
- Với `DV-0007` (VIP02), bấm `Từ chối` → nhập lý do (ví dụ "Tạm hết Trà đào") → `Xác nhận từ chối` (hoặc bấm Hủy nếu muốn giữ đơn).
- **Giữ nguyên `DV-0008` (P05, Chờ xác nhận)**: không bấm giao, để lát nữa ở C10 thấy hệ thống tự động hủy khi thanh toán P05.
- Khu `Thực đơn & tồn kho` + `Phiếu gọi trực tiếp`: chọn `Phòng đang hát` = VIP03; thêm 1 món (ví dụ `Bia Tiger (lon)` ×2); chỉ cảnh báo tồn kho; thử thêm `Coca-Cola` để thấy không đủ tồn → xóa; bấm `Xác nhận giao & Cộng hóa đơn` → thông báo thành công.
- Cuộn `Lịch sử phiếu gọi món`: chỉ trạng thái các đơn (Chờ xác nhận, Đã giao, Đã hủy/Đã thanh toán).

**Lời thoại**
> "Màn hình gọi dịch vụ nhận đơn online từ khách theo thời gian thực. Mỗi đơn hiển thị tồn kho hiện tại và cảnh báo tồn thấp theo tham số TS10, mặc định bằng năm. Khi nhân viên xác nhận và giao, hệ thống kiểm tra tồn kho theo cơ chế khóa dòng chống âm kho, trừ tồn ngay và cộng món vào hóa đơn của phiên phòng. Nếu không đáp ứng được, nhân viên bấm Từ chối và nhập lý do, tồn kho không thay đổi. Nhân viên cũng có thể ghi đơn trực tiếp tại quầy cho phòng đang hát: chọn phòng, chọn món, hệ thống kiểm tra tồn kho trước khi lưu. Phần dưới là lịch sử toàn bộ phiếu gọi món. Video cố ý giữ đơn DV-0008 của phòng P05 ở trạng thái Chờ xác nhận để lát nữa thấy hệ thống tự động hủy khi thanh toán."

#### Cảnh 9 | 8:15 – 8:50 | MH11 — Yêu cầu nhập hàng (Nhân viên)
**Thao tác**
- Vào `Yêu cầu nhập hàng`.
- Ở `Lập phiếu yêu cầu nhập kho (Chưa cộng tồn kho)`:
  - Chọn/nhập `Nhà cung cấp` (ví dụ `Công ty TNHH Đồ uống Phương Bình`), `Mã đơn giao hàng` (ví dụ `DG-2026-0920`), `Người giao` (ví dụ `Nguyễn Văn Giao`), `Đối chiếu` = Khớp.
  - Dòng 1: `Bia Tiger (lon)` — SL 48 — Đơn giá nhập 18.000.
  - Bấm `+ Thêm dòng hàng`: `Khô bò vắt chanh` — SL 20 — Đơn giá nhập 40.000; chỉ tổng dự kiến tự tính.
  - Bấm `Gửi phiếu yêu cầu lên Quản lý duyệt` → thông báo phiếu chờ duyệt, chưa cộng tồn kho. Ghi lại mã phiếu mới (ví dụ NH-0017) để dùng ở C12.
- Chỉ nút `Từ chối nhận hàng` (dùng khi hàng không đạt) và bảng `Lịch sử phiếu yêu cầu nhập hàng`.

**Lời thoại**
> "Khi nhà cung cấp giao hàng, nhân viên lập phiếu yêu cầu nhập kho: nhà cung cấp, mã đơn giao, người giao, kết quả đối chiếu và từng mặt hàng với số lượng, đơn giá nhập. Tổng tiền dự kiến được tính tự động. Ở bước một, phiếu được lưu ở trạng thái Chờ duyệt và chưa cộng vào tồn kho; nếu hàng không đạt, nhân viên chọn Từ chối nhận hàng. Phiếu gửi lên sẽ chờ Quản lý thẩm định ở màn hình duyệt kho."

#### Cảnh 10 | 8:50 – 10:45 | MH09 — Thanh toán, khiếu nại 2 bước & hóa đơn
**Thao tác**
- Vào `Thanh toán`.
- **Tab `Thu tiền & Hóa đơn`** → danh sách phòng đang hát.
  1. Chọn **VIP02**: chỉ cảnh báo vàng "Đang chờ Quản lý giải quyết khiếu nại của phòng VIP02 — tạm khóa nút xác nhận thu tiền"; chỉ nút gửi khiếu nại đang bị vô hiệu.
  2. Chọn **VIP03**: bấm `Gửi yêu cầu khiếu nại lên Quản lý` → trong modal: nhập nội dung (ví dụ "Khách báo chỉ dùng 6 trong 8 lon Bia Tiger, trả lại 2 lon chưa khui"), ở bảng mặt hàng nhập SL đề xuất cho Bia Tiger từ 8 xuống 6, nhập giờ kết thúc đề xuất, bấm gửi → thông báo đã gửi, hóa đơn VIP03 bị khóa chờ Quản lý.
  3. Chọn **P05** (Mai Giang Đông Gun, Vàng). Từ từ chỉ vào hóa đơn tạm tính: tiền giờ hát (số giờ làm tròn 15 phút, đơn giá theo khung giờ), tiền dịch vụ (các phiếu đã giao), giảm giá thành viên Vàng 10%, khuyến mãi, trừ tiền cọc 150.000đ, tổng thanh toán. Chỉ dòng ghi chú "Hóa đơn tạm tính tự động cập nhật khi đổi phòng, giờ ra, khung giờ hoặc khuyến mãi."
  4. Đổi `Phương thức thanh toán` = `Chuyển khoản / Quét mã QR` → chỉ ô mã VietQR, số tiền, nội dung. Bấm `Giao dịch chưa thành công` → thấy cảnh báo đỏ hướng dẫn thử lại hoặc chọn Tiền mặt.
  5. Chọn lại `Tiền mặt` → bấm `Xác nhận đã nhận tiền mặt & In hóa đơn` → thông báo thành công. Chỉ hóa đơn vừa lập (trạng thái Đã thanh toán, điểm cộng), nút `Tải PDF / In hóa đơn` → bấm để tải PDF (hoặc bấm `In hóa đơn` trên khung xem trước). Chỉ phòng P05 sau khi thanh toán chuyển sang `Đang dọn`.
  6. Mở nhanh `Gọi dịch vụ` → `Lịch sử phiếu gọi món`: chỉ đơn `DV-0008` của P05 đã tự động chuyển `Đã hủy` kèm ghi chú tự động hủy do phòng đã thanh toán kết thúc phiên (nếu đơn đã được giao thì không bị hủy). Với phòng được nhận từ phiếu đặt trước (ở C7), phiếu đặt tương ứng sẽ chuyển `Đã trả phòng`; thao tác này cũng được ghi nhật ký kiểm toán (xem ở C15).
- **Tab `Lịch sử hóa đơn`**: chỉ danh sách hóa đơn gần đây (HD-0011…HD-0018 + hóa đơn vừa tạo), bấm `Tải PDF`/in lại một hóa đơn cũ.

**Lời thoại**
> "Màn hình thanh toán gồm hai tab. Ở tab Thu tiền và Hóa đơn, hệ thống tự tính tiền giờ hát theo giá phòng và hệ số khung giờ, làm tròn theo mốc mười lăm phút, cộng tiền dịch vụ đã giao, áp dụng giảm giá theo hạng thành viên và khuyến mãi, trừ tiền đặt cọc để ra tổng thanh toán. Nếu phòng có khiếu nại chờ xử lý như VIP02, hệ thống tạm khóa nút thu tiền. Nhân viên không tự sửa hóa đơn mà bấm Gửi yêu cầu khiếu nại lên Quản lý: chọn mặt hàng đề nghị giảm số lượng hoặc đề xuất giờ kết thúc, nhập nội dung rồi gửi; hóa đơn bị khóa cho đến khi Quản lý chốt. Với phòng P05, video chọn chuyển khoản QR để thấy mã VietQR, thử trường hợp giao dịch chưa thành công để thấy cảnh báo, sau đó chọn Tiền mặt và xác nhận. Hệ thống lưu hóa đơn và giao dịch, cộng điểm tích lũy, tự nâng hạng nếu đủ ngưỡng, đóng phiên phòng và chuyển phòng sang Đang dọn. Đồng thời, nếu phòng được nhận từ phiếu đặt trước thì phiếu đặt chuyển sang Đã trả phòng; các đơn dịch vụ chưa giao của phiên, như đơn DV-0008, sẽ tự động chuyển Đã hủy kèm ghi chú, và toàn bộ thao tác được ghi nhật ký kiểm toán. Hóa đơn có thể in trực tiếp hoặc tải PDF. Tab Lịch sử hóa đơn cho phép xem và tải lại toàn bộ hóa đơn cũ."

---

### Phần C — Cổng Quản lý (10:45 – 13:45)

#### Cảnh 11 | 10:45 – 11:05 | Đăng nhập Quản lý + MH06 chế độ Giám sát
**Thao tác**
- `Đăng xuất` → tab nhân sự → điền nhanh `Quản lý` → `Đăng nhập cổng nội bộ`.
- Chỉ sidebar của Quản lý (đầy đủ nhóm Giám sát & Phê duyệt, Quản trị hệ thống).
- Vào `Sơ đồ phòng`: chỉ băng thông báo `Chế độ Giám sát (Chỉ xem)`, bấm 1 phòng đang hát để thấy panel chi tiết **không có** nút Nhận phòng/Gọi dịch vụ/Thanh toán.

**Lời thoại**
> "Quản lý đăng nhập cổng nội bộ. Sơ đồ phòng của Quản lý ở chế độ Giám sát chỉ xem: vẫn theo dõi thời gian thực tình trạng phòng và chi tiết phiên, nhưng không có nút thao tác vận hành thay nhân viên."

#### Cảnh 12 | 11:05 – 11:35 | MH12 — Duyệt phiếu nhập hàng
**Thao tác**
- Vào `Duyệt phiếu nhập hàng`.
- Chỉ 3 thẻ: `Phiếu chờ duyệt`, `Mặt hàng tồn thấp / hết (≤ 5)`, `Phiếu đã duyệt nhập kho`.
- Bấm `Xem & Duyệt` phiếu nhân viên vừa gửi ở C9 (và có thể chỉ phiếu NH-0016 Coca-Cola đang chờ).
- Trong khung thẩm định: chỉ bảng tồn hiện tại, SL nhập, tồn sau duyệt, đơn giá, thành tiền.
- Demo ngoại lệ: chọn `NH-0016`, nhập lý do từ chối (ví dụ "Cần xác nhận lại đơn giá với nhà cung cấp") → bấm `Từ chối phiếu` → thấy yêu cầu bắt buộc lý do nếu để trống.
- Chọn lại phiếu vừa tạo ở C9 → bấm `Phê duyệt & Cộng tồn kho ngay` → thông báo thành công, phiếu sang `Đã nhập kho`, tồn kho mặt hàng tăng.
- Cuộn `Lịch sử đã xử lý` (NH-0015, NH-0014, NH-0013, NH-0012 bị từ chối…).

**Lời thoại**
> "Màn hình duyệt kho hiển thị số phiếu chờ duyệt, số mặt hàng tồn thấp hoặc hết và số phiếu đã duyệt. Quản lý mở phiếu nhân viên vừa gửi để đối chiếu tồn hiện tại, số lượng nhập và tồn sau duyệt. Nếu phát hiện sai lệch, Quản lý nhập lý do bắt buộc rồi Từ chối phiếu, tồn kho giữ nguyên. Nếu hợp lệ, chọn Phê duyệt và Cộng tồn kho ngay: tồn kho tăng, phiếu chuyển sang Đã nhập kho và toàn bộ thao tác được ghi vào nhật ký kiểm toán. Quản lý không tự lập phiếu nhập."

#### Cảnh 13 | 11:35 – 12:05 | MH10 — Xử lý khiếu nại
**Thao tác**
- Vào `Xử lý khiếu nại`.
- Chỉ 3 thẻ chỉ số (Chờ xử lý / Đã chấp nhận điều chỉnh / Đã từ chối).
- Khu `Khiếu nại đang chờ xử lý`: có `KN-0003` (VIP02) và phiếu nhân viên vừa gửi ở C10 (VIP03).
- Bấm `Xem xét & Xử lý` phiếu VIP03: trong modal chỉ thông tin khách, nội dung, bảng SL gốc → SL đề xuất → cột `QL chốt`; sửa SL chốt (ví dụ 6), nhập giờ kết thúc chốt, nhập `Ý kiến / căn cứ xử lý của Quản lý` → bấm `✓ Chấp nhận & Cập nhật dữ liệu phòng` → thông báo hoàn tồn kho phần chênh lệch và mở khóa thu tiền.
- Bấm `Xem xét & Xử lý` `KN-0003` → nhập ý kiến → bấm `✕ Từ chối khiếu nại` để demo nhánh từ chối (hoặc chấp nhận nếu muốn).
- Cuộn `Lịch sử giải quyết khiếu nại` (KN-0002 đã chấp nhận, KN-0001 đã từ chối).

**Lời thoại**
> "Quản lý thẩm định các khiếu nại do nhân viên gửi lên. Mỗi phiếu hiển thị số lượng gốc, số lượng nhân viên đề xuất và cột số lượng Quản lý chốt. Quản lý cũng có thể chốt lại giờ kết thúc hát nếu khách phản ánh thời gian. Khi Chấp nhận, hệ thống cập nhật số lượng món, hoàn phần tồn kho chênh lệch và mở khóa thu tiền cho nhân viên. Khi Từ chối, hóa đơn và tồn kho giữ nguyên, lý do được lưu lại. Quản lý không trực tiếp lập hóa đơn hay thu tiền."

#### Cảnh 14 | 12:05 – 12:35 | MH13 Quản lý phòng & MH14 Quản lý dịch vụ
**Thao tác**
- Vào `Quản lý phòng`: chỉ form `Thêm phòng hát mới` (Mã phòng, Tên phòng, Loại phòng, Sức chứa, Giá/giờ, Trạng thái), bảng danh sách; bấm `Sửa` một phòng → đổi giá/trạng thái → `Lưu cập nhật` (hoặc sửa rồi hủy). Có thể thử nhập giá 0 để thấy thông báo lỗi.
- Vào `Quản lý dịch vụ`: chỉ form thêm dịch vụ (Tên mặt hàng, Nhóm, Đơn giá bán, Tồn kho, Trạng thái), bộ lọc nhóm; bấm `Sửa` một món → đổi giá → lưu; bấm `Ngừng bán`/`Mở bán` một món (hoặc thêm món mới).

**Lời thoại**
> "Quản lý cấu hình danh mục phòng hát: mã phòng, tên, loại phòng, sức chứa, giá theo giờ và trạng thái; hệ thống chặn mã phòng trùng, thiếu dữ liệu hoặc giá không hợp lệ. Ở danh mục dịch vụ, Quản lý thêm món mới, sửa giá bán, tồn kho và chuyển Đang bán hoặc Ngừng bán; món ngừng bán sẽ không hiển thị cho khách đặt."

#### Cảnh 15 | 12:35 – 13:10 | MH15 — Tài khoản, tham số động & nhật ký kiểm toán
**Thao tác**
- Vào `Quản lý tài khoản`.
- **Tab `Tài khoản hệ thống`**: chỉ form `Tạo tài khoản nhân sự mới`, nhập thử Mã NV `NV05`, Họ tên, SĐT, Tên đăng nhập, Mật khẩu, Vai trò → `+ Tạo tài khoản` (hoặc chỉ xem form). Bấm `Khóa` tài khoản `nhanvien2` → xác nhận; sau đó chuyển nhanh sang cửa sổ ẩn danh (đang đăng nhập `nhanvien2`) và bấm làm mới/thao tác để thấy bị đẩy về trang đăng nhập ngay lập tức (thu hồi phiên PHIENDANGNHAP). Quay lại tab chính, có thể bấm `Mở khóa`. Chỉ nút `Cấp lại MK`.
- **Tab `Tham số động TS01–TS10`**: chỉ bảng 10 tham số; sửa `TS10` từ 5 lên 10 (hoặc `TS02` từ 15 lên 20) → bấm `Lưu` → thông báo thành công; có thể đổi lại giá trị cũ sau khi quay.
- **Tab `Nhật ký kiểm toán`**: chỉ các dòng vừa ghi (duyệt nhập kho, từ chối nhập, duyệt khiếu nại, khóa tài khoản, đổi tham số) với thời gian, tài khoản, hành động, đối tượng, chi tiết.

**Lời thoại**
> "Màn hình quản lý tài khoản có ba tab. Tab Tài khoản hệ thống cho phép tạo tài khoản nhân sự mới, khóa hoặc mở khóa và cấp lại mật khẩu. Khi khóa tài khoản, hệ thống xóa ngay phiên đăng nhập trong bảng phiên đăng nhập, nên tài khoản đang đăng nhập ở nơi khác bị buộc đăng xuất tức thì; các bạn thấy cửa sổ bên cạnh đã bị đẩy về trang đăng nhập. Tab Tham số động cho phép thay đổi mười tham số vận hành TS01 đến TS10 như phút làm tròn, phút giữ phòng, hệ số khung giờ, phần trăm giảm hạng thành viên, tỷ lệ tích điểm và ngưỡng cảnh báo tồn kho. Tab Nhật ký kiểm toán ghi lại đầy đủ ai làm gì, lúc nào, trên đối tượng nào."

#### Cảnh 16 | 13:10 – 13:45 | MH16 — Báo cáo thống kê & xuất file
**Thao tác**
- Vào `Báo cáo thống kê`.
- Chọn `Loại báo cáo` = `Doanh thu & Số giờ hát`, khoảng `Từ ngày` – `Đến ngày` (mặc định 30 ngày gần đây) → bấm `Xem báo cáo`.
- Chỉ thẻ KPI, biểu đồ thanh `Biểu đồ phân tích`, bảng `Bảng số liệu chi tiết`.
- Đổi sang `Dịch vụ bán ra theo mặt hàng` → `Xem báo cáo` → chỉ biểu đồ/bảng.
- Đổi sang `Tình trạng tồn kho & Nhập hàng` → `Xem báo cáo` → chỉ các dòng cảnh báo đỏ mặt hàng tồn thấp (Coca-Cola hết, Khô bò còn 3…).
- Bấm thử `Xuất Excel` (tải file .xlsx); có thể chỉ nút `Xuất PDF`, `Xuất CSV`.

**Lời thoại**
> "Màn hình báo cáo thống kê hỗ trợ ba loại báo cáo: Doanh thu và số giờ hát, Dịch vụ bán ra theo mặt hàng, Tình trạng tồn kho và Nhập hàng. Quản lý chọn khoảng ngày rồi bấm Xem báo cáo để nhận các thẻ chỉ số tổng hợp, biểu đồ phân tích và bảng số liệu chi tiết. Mặt hàng tồn thấp hoặc đã hết được tô đỏ để cảnh báo. Kết quả có thể xuất ra ba định dạng chuẩn: Excel, PDF và CSV để lưu trữ hoặc gửi báo cáo."

---

### Phần D — Kết (13:45 – 14:00)

**Thao tác**
- Quay về trang chủ khách `/` hoặc màn hình báo cáo, giữ khung hình tĩnh.

**Lời thoại**
> "Video đã đi qua đủ mười sáu màn hình, ba vai trò và sáu quy trình nghiệp vụ chính, cùng các tình huống ngoại lệ: chống trùng giờ, tạm hủy phiếu quá hạn giữ phòng, khóa thu tiền khi có khiếu nại, từ chối phiếu nhập hàng, khóa tài khoản thu hồi phiên tức thì và kiểm soát tồn kho. Cảm ơn thầy và các bạn đã theo dõi."

---

## 3. Bảng đối chiếu chức năng — cảnh quay

| Mã | Màn hình / Chức năng | Cảnh |
| :-- | :-- | :-- |
| MH01 | Trang chủ & Tra cứu thông tin (hero, phòng, bảng giá, thực đơn, tìm kiếm) | C1 |
| MH02 | Đăng nhập / Đăng ký tài khoản | C2 |
| MH03 | Đặt phòng trực tuyến (khách) | C3 |
| MH04 | Gọi dịch vụ tại phòng (khách, mã phiên, giỏ dịch vụ) | C4 (+ C4b) |
| MH05 | Phiếu của tôi (thành viên, phòng đang hát, lịch sử đặt, đơn dịch vụ, hủy phiếu) | C5 |
| MH06 | Sơ đồ phòng (Nhân viên vận hành / Quản lý chỉ xem) | C6, C11 |
| MH07 | Đặt phòng 3 tab (lập phiếu, duyệt phiếu online, lịch theo ngày giờ, nhận phòng) | C7 |
| MH08 | Gọi dịch vụ & tồn kho (duyệt đơn, từ chối, phiếu trực tiếp, lịch sử) | C8 |
| MH09 | Thanh toán & Hóa đơn (tạm tính, khiếu nại, VietQR/Tiền mặt, PDF, lịch sử) | C10 |
| MH10 | Xử lý khiếu nại (chấp nhận/từ chối, hoàn kho, chốt giờ, lịch sử) | C13 |
| MH11 | Yêu cầu nhập hàng (Nhân viên lập phiếu) | C9 |
| MH12 | Duyệt phiếu nhập hàng (Quản lý phê duyệt/từ chối, cộng tồn) | C12 |
| MH13 | Quản lý phòng (thêm/sửa, bảo trì, giá) | C14 |
| MH14 | Quản lý dịch vụ (thêm/sửa, ngừng/mở bán, tồn) | C14 |
| MH15 | Quản lý tài khoản, tham số động TS01–TS10, nhật ký kiểm toán | C15 |
| MH16 | Báo cáo thống kê & xuất Excel/PDF/CSV | C16 |

---

## 4. Bảng đối chiếu nghiệp vụ & ngoại lệ

| Nghiệp vụ / Ràng buộc | Cách thể hiện trong video |
| :-- | :-- |
| Chống trùng khung giờ, lọc phòng theo sức chứa/loại/bảo trì | C3 (kiểm tra phòng), C7 (lưới + ghi chú) |
| Khung giờ hợp lệ: thời lượng > 0 và ≤ 12 giờ; hỗ trợ ca qua nửa đêm (+1 ngày) | C3 (thử trùng giờ 19:00 → 19:00 để thấy lỗi; nêu ca qua đêm hợp lệ) |
| Giữ phòng tạm, tự hủy quá hạn TS02 | Lời thoại C3, C7 (có thể quay thêm ở Phụ lục E1) |
| Nhận phòng sớm tối đa 60 phút, sinh mã phiên 4 số | C7 (Nhận phòng) + lời thoại |
| Khóa gọi dịch vụ theo chủ phòng / mã phiên | C4, C4b (nhập sai mã bị chặn) |
| Tồn kho nguyên tử, cảnh báo tồn thấp TS10, món tồn 0 | C8, C9, C12, C16 |
| Tính tiền giờ theo khung giờ + làm tròn 15 phút + giảm hạng + cọc | C10 (hóa đơn tạm tính) |
| Thanh toán Tiền mặt / VietQR, giao dịch thất bại | C10 |
| Tích điểm TS07, nâng hạng TS08/TS09, đóng phiên, phòng → Đang dọn; phiếu đặt → Đã trả phòng; đơn chưa giao tự hủy có ghi nhật ký | C10 (thông báo sau thanh toán, lịch sử DV-0008 tự hủy) + C6, C15 |
| Khiếu nại 2 bước: khóa thu tiền → Quản lý chốt → mở khóa, hoàn kho | C10 (gửi + VIP02 bị khóa), C13 (chấp nhận/từ chối) |
| Nhập hàng 2 bước: NV lập chờ duyệt (chưa cộng kho) → QL duyệt mới cộng kho | C9, C12 |
| Phòng Bảo trì phải về Trống trước khi Đang hát | C6 |
| Khóa tài khoản thu hồi phiên đăng nhập tức thì | C15 (cửa sổ ẩn danh) |
| Tham số động TS01–TS10 | C15 (đổi TS10 và lưu) |
| Nhật ký kiểm toán | C15 (tab Nhật ký kiểm toán) |
| Phân quyền 3 vai trò (Quản lý chỉ xem sơ đồ, không lập hóa đơn, không lập phiếu nhập) | C6/C11, C10/C13, C9/C12 |

---

## 5. Phụ lục — cảnh tùy chọn & dự phòng

### E1. Quay cảnh tự động hủy phiếu quá hạn giữ phòng TS02 (tùy chọn, ~30 giây)
Làm trước khi quay chính hoặc chèn sau C15:
1. Ở C15, Quản lý đổi `TS02` xuống `1` phút và Lưu.
2. Dùng tài khoản khách tạo một phiếu đặt phòng mới (như C3) nhưng **không** cho nhân viên xác nhận/nhận phòng.
3. Chờ hơn 1 phút và làm mới trang `Phiếu của tôi`/`Đặt phòng` → phiếu tự chuyển `Đã hủy` (hoặc biến mất khỏi danh sách chờ) do scheduler quét.
4. Quay lại Quản lý đổi `TS02` về `15` phút.
- Lưu ý: bước chờ có thể làm gián đoạn mạch video; nếu ngại chờ, chỉ cần nói lời thoại như hướng dẫn và quay màn hình kết quả sau khi đã chờ sẵn (có thể cắt ghép).

### E2. Nếu quay ở thời điểm không nhận phòng được
- Bỏ thao tác `Nhận phòng` live ở C7; vẫn nói lời thoại. Có thể quay cảnh nhận phòng bằng cách tạo phiếu tại quầy có giờ bắt đầu = giờ hiện tại (Tab 1) rồi bấm `Nhận phòng` ở Tab 3.

### E3. Nếu gặp lỗi khi quay
- Lỗi mạng/API: tạm dừng, kiểm tra backend còn chạy, tải lại trang; nếu dữ liệu đã bị thay đổi nhiều (đã thanh toán P05, đã duyệt/từ chối phiếu…), có thể reset database về seed rồi quay lại cảnh bị ảnh hưởng. Trước khi quay nên sao lưu database hoặc chạy lại seed.
- Không thao tác `Đăng xuất` ở cửa sổ ẩn danh của `nhanvien2` trước C15.

### E4. Hậu kỳ gợi ý (không bắt buộc)
- Chèn thẻ tiêu đề đầu mỗi phần: "A. Cổng Khách hàng", "B. Cổng Nhân viên", "C. Cổng Quản lý" (3–5 giây).
- Phóng to nhẹ (1.1–1.2x) hoặc viền sáng vào các vùng: thẻ phòng đang hát (C5), hóa đơn tạm tính (C10), cảnh báo khóa thu tiền (C10), cảnh báo tồn kho thấp (C8, C16), cửa sổ ẩn danh bị đăng xuất (C15).
- Che thông tin không cần thiết nếu có (video demo dùng dữ liệu mẫu nên không có dữ liệu cá nhân thật).

---

## 6. Checklist nhanh trước khi bấm ghi

- [ ] Đã reset DB sạch (`docker compose down -v` → `docker compose up -d` → chạy backend) và kiểm tra trạng thái seed: P01/VIP01 Trống, P02 Đang dọn, L02 Bảo trì, hóa đơn HD-0011 → HD-0018.
- [ ] Backend + frontend đang chạy; đăng nhập thử cả 3 vai trò.
- [ ] Cửa sổ ẩn danh đang đăng nhập `nhanvien2 / 123456`.
- [ ] Đã tính giờ đặt phòng cho C3/C7 (hôm nay, giờ nhận = hiện tại + 30 phút).
- [ ] Không có tab rác; zoom 100%; tắt thông báo hệ thống (nếu có).
- [ ] Có sẵn ghi chú các mã: `P05-8421`, `VIP02-3915`, `VIP03-6204`, `DV-0008`, `DV-0007`, `KN-0003`, `NH-0015`, `NH-0016`.
- [ ] Đã thử trước ít nhất 1 lần các thao tác ngoại lệ: khóa thu tiền do khiếu nại, từ chối phiếu nhập, khóa tài khoản.
