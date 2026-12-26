import { useCallback, useEffect, useMemo, useRef, useState } from 'react'
import { Link, useSearchParams } from 'react-router-dom'
import InternalLayout from '../../components/layout/InternalLayout.jsx'
import Time24Select from '../../components/booking/Time24Select.jsx'
import { buildNewOrderUrl, ngayCong, gioCongPhut } from '../../utils/khungGio.js'
import {
  layPhongDangHatThanhToan,
  tinhTienTamTinh,
  hoanTatThanhToan,
  layLichSuHoaDon,
  taiHoaDonPdf,
} from '../../api/thanhToanApi.js'
import { guiYeuCauKhieuNai } from '../../api/khieuNaiApi.js'

function fmtMoney(value) {
  return `${Math.round(Number(value || 0)).toLocaleString('vi-VN')} đ`
}

function fmtHours(value) {
  return Number(value || 0).toLocaleString('vi-VN', { maximumFractionDigits: 2 })
}

function toTimeInput(value, fallback) {
  if (!value) return fallback
  return String(value).slice(0, 5)
}

function soPhutQuaGio(room) {
  if (!room?.gioRaDuKien) return 0
  const [eh, em] = String(room.gioRaDuKien).slice(0, 5).split(':').map(Number)
  if (Number.isNaN(eh) || Number.isNaN(em)) return 0
  const baseDate = room.ngayHatDat || room.ngayVao || new Date().toISOString().slice(0, 10)
  const end = new Date(`${baseDate}T${String(eh).padStart(2, '0')}:${String(em).padStart(2, '0')}:00`)
  if (room.gioVao) {
    const [sh, sm] = String(room.gioVao).slice(0, 5).split(':').map(Number)
    if (!Number.isNaN(sh) && !Number.isNaN(sm) && (eh * 60 + em) <= (sh * 60 + sm)) {
      end.setDate(end.getDate() + 1)
    }
  }
  return Math.floor((Date.now() - end.getTime()) / 60000)
}

function todayCompact() {
  const d = new Date()
  const mm = String(d.getMonth() + 1).padStart(2, '0')
  const dd = String(d.getDate()).padStart(2, '0')
  return `${d.getFullYear()}${mm}${dd}`
}

function todayYmd() {
  const d = new Date()
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
}

export default function StaffBillingPage() {
  const [searchParams] = useSearchParams()
  const roomFromQuery = searchParams.get('room') || ''

  const [overview, setOverview] = useState(null)
  const [history, setHistory] = useState([])
  const [loading, setLoading] = useState(true)
  const [alert, setAlert] = useState(null)

  const [selectedRoom, setSelectedRoom] = useState('')
  const [gioVao, setGioVao] = useState('')
  const [gioRa, setGioRa] = useState('')
  const [maKhungGio, setMaKhungGio] = useState('GIO_THUONG')
  const [maUuDai, setMaUuDai] = useState('KM00')

  const [bill, setBill] = useState(null)
  const [calculating, setCalculating] = useState(false)
  const [calcError, setCalcError] = useState(null)
  const requestSeq = useRef(0)

  const [phuongThuc, setPhuongThuc] = useState('Tiền mặt')
  const [maGiaoDich, setMaGiaoDich] = useState('')
  const [qrFail, setQrFail] = useState(false)
  const [submitting, setSubmitting] = useState(false)
  const [lastCheckout, setLastCheckout] = useState(null)
  const [downloading, setDownloading] = useState('')
  const [billingTab, setBillingTab] = useState('thu-tien')

  // Modal gửi yêu cầu khiếu nại
  const [complaintOpen, setComplaintOpen] = useState(false)
  const [complaintReason, setComplaintReason] = useState('')
  const [complaintGioRa, setComplaintGioRa] = useState('')
  const [complaintQty, setComplaintQty] = useState({})
  const [complaintSubmitting, setComplaintSubmitting] = useState(false)
  const [complaintError, setComplaintError] = useState('')

  const loadHistory = useCallback(async () => {
    try {
      const data = await layLichSuHoaDon()
      setHistory(data || [])
    } catch {
      // bỏ qua lỗi tải lịch sử
    }
  }, [])

  const loadOverview = useCallback(async (keepRoom = true) => {
    setLoading(true)
    try {
      const data = await layPhongDangHatThanhToan()
      setOverview(data)
      const rooms = data?.phongDangHat || []
      let next = ''
      setSelectedRoom((prev) => {
        const current = keepRoom ? prev : ''
        if (current && rooms.some((r) => r.maPhong === current)) {
          next = current
        } else if (roomFromQuery && rooms.some((r) => r.maPhong === roomFromQuery)) {
          next = roomFromQuery
        } else {
          next = rooms[0]?.maPhong || ''
        }
        const room = rooms.find((r) => r.maPhong === next)
        if (room) {
          setGioVao(toTimeInput(room.gioVao, '18:30'))
          setGioRa(toTimeInput(room.gioRaDuKien, '21:00'))
        } else {
          setGioVao('')
          setGioRa('')
        }
        return next
      })
    } catch (err) {
      setAlert({
        type: 'danger',
        text: err?.response?.data?.message || 'Không tải được danh sách phòng đang hát. Vui lòng thử lại.',
      })
    } finally {
      setLoading(false)
    }
  }, [roomFromQuery])

  useEffect(() => {
    loadOverview(false)
    loadHistory()
    const onRealtime = () => {
      loadHistory()
    }
    window.addEventListener('realtime:refresh', onRealtime)
    return () => window.removeEventListener('realtime:refresh', onRealtime)
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [])

  const phongDangHat = overview?.phongDangHat || []
  const khungGioList = overview?.khungGio || []
  const uuDaiList = overview?.uuDai || []

  const activeRoom = useMemo(
    () => phongDangHat.find((r) => r.maPhong === selectedRoom) || null,
    [phongDangHat, selectedRoom],
  )

  function handleSelectRoom(maPhong) {
    setSelectedRoom(maPhong)
    setAlert(null)
    setLastCheckout(null)
    setQrFail(false)
    const room = phongDangHat.find((r) => r.maPhong === maPhong)
    if (room) {
      setGioVao(toTimeInput(room.gioVao, '18:30'))
      setGioRa(toTimeInput(room.gioRaDuKien, '21:00'))
    }
  }

  useEffect(() => {
    if (!selectedRoom || !gioVao || !gioRa) {
      setBill(null)
      return undefined
    }
    const seq = ++requestSeq.current
    const timer = setTimeout(async () => {
      setCalculating(true)
      setCalcError(null)
      try {
        const data = await tinhTienTamTinh({
          maPhong: selectedRoom,
          gioVao,
          gioRa,
          maKhungGio,
          maUuDai,
        })
        if (seq === requestSeq.current) {
          setBill(data)
        }
      } catch (err) {
        if (seq === requestSeq.current) {
          setBill(null)
          setCalcError(err?.response?.data?.message || 'Không tính được hóa đơn tạm tính.')
        }
      } finally {
        if (seq === requestSeq.current) {
          setCalculating(false)
        }
      }
    }, 180)
    return () => clearTimeout(timer)
  }, [selectedRoom, gioVao, gioRa, maKhungGio, maUuDai])

  const hasPendingComplaint = Boolean(bill?.coKhieuNaiChoXuLy)
  const payLocked = hasPendingComplaint || !bill || submitting

  const newOrderUrl = useMemo(() => {
    if (!activeRoom) return null
    const batDau = gioRa || activeRoom.gioRaToiDa || activeRoom.gioRaDuKien || ''
    const gioVaoPhong = String(activeRoom.gioVao || '').slice(0, 5)
    const base = activeRoom.ngayHatDat || activeRoom.ngayVao || todayYmd()
    const ngayHat = batDau && gioVaoPhong && batDau <= gioVaoPhong ? ngayCong(base, 1) : base
    const gioKetThuc = batDau ? gioCongPhut(batDau, 120) : ''
    return buildNewOrderUrl({
      maPhong: activeRoom.maPhong,
      ngayHat,
      gioBatDau: batDau,
      gioKetThuc,
    })
  }, [activeRoom, gioRa])

  async function handleCheckout(method) {
    if (!bill || payLocked) return
    setSubmitting(true)
    setAlert(null)
    try {
      const res = await hoanTatThanhToan({
        maPhong: bill.maPhong,
        gioVao: bill.gioVao,
        gioRa: bill.gioRa,
        maKhungGio: bill.maKhungGio,
        maUuDai: bill.maUuDai,
        phuongThuc: method,
        maGiaoDich: method === 'Chuyển khoản/QR' ? maGiaoDich.trim() : '',
      })
      setLastCheckout(res)
      setPhuongThuc('Tiền mặt')
      setMaGiaoDich('')
      setQrFail(false)
      setComplaintOpen(false)
      setAlert({
        type: 'success',
        text: `Thanh toán thành công hóa đơn ${res.maHoaDon} (${fmtMoney(res.tongThanhToan)} • ${res.phuongThuc}). Đã tích +${res.diemCong} điểm${res.nangHang ? `, nâng hạng ${res.hangThanhVienMoi}` : ''} và chuyển phòng ${res.maPhong} sang trạng thái Đang dọn (dọn xong tại Sơ đồ phòng để mở lại).`,
      })
      await Promise.all([loadOverview(true), loadHistory()])
    } catch (err) {
      setAlert({
        type: 'danger',
        text: err?.response?.data?.message || 'Không chốt được thanh toán. Vui lòng thử lại.',
      })
    } finally {
      setSubmitting(false)
    }
  }

  async function handleDownloadPdf(maHD) {
    if (!maHD) return
    setDownloading(maHD)
    try {
      const blob = await taiHoaDonPdf(maHD)
      const url = URL.createObjectURL(blob)
      const a = document.createElement('a')
      a.href = url
      a.download = `HoaDon-${maHD}.pdf`
      document.body.appendChild(a)
      a.click()
      a.remove()
      URL.revokeObjectURL(url)
    } catch (err) {
      setAlert({
        type: 'danger',
        text: err?.response?.data?.message || 'Không tải được file PDF hóa đơn.',
      })
    } finally {
      setDownloading('')
    }
  }

  function openComplaintModal() {
    if (!bill) return
    setComplaintReason('')
    setComplaintGioRa(bill.gioRa || '')
    const qty = {}
    for (const it of bill.dichVuChiTiet || []) {
      qty[it.maChiTietGoi] = it.soLuong
    }
    setComplaintQty(qty)
    setComplaintError('')
    setComplaintOpen(true)
  }

  async function handleSubmitComplaint() {
    if (!bill) return
    const reason = complaintReason.trim()
    if (!reason) {
      setComplaintError('Vui lòng nhập nội dung phản ánh của khách hàng để Quản lý có căn cứ kiểm tra.')
      return
    }
    setComplaintSubmitting(true)
    setComplaintError('')
    try {
      const deXuatItems = (bill.dichVuChiTiet || []).map((it) => {
        const raw = complaintQty[it.maChiTietGoi]
        const value = Math.max(0, Math.min(it.soLuong, Number(raw) || 0))
        return { maChiTietGoi: it.maChiTietGoi, slDeXuat: value }
      })
      const res = await guiYeuCauKhieuNai({
        maPhong: bill.maPhong,
        noiDung: reason,
        deXuatGioRa: complaintGioRa || bill.gioRa,
        deXuatItems,
      })
      setComplaintOpen(false)
      setAlert({
        type: 'info',
        text: `Đã gửi phiếu khiếu nại ${res.maKN} của phòng ${bill.maPhong} lên Quản lý. Nút thu tiền tạm khóa cho đến khi Quản lý xử lý.`,
      })
      await loadOverview(true)
    } catch (err) {
      setComplaintError(err?.response?.data?.message || 'Không gửi được yêu cầu khiếu nại. Vui lòng thử lại.')
    } finally {
      setComplaintSubmitting(false)
    }
  }

  const qrRef = `KXH-${bill?.maPhong || 'PXX'}-${todayCompact()}`

  return (
    <InternalLayout
      title="Thanh toán & Hóa đơn"
      subtitle="Tính tiền giờ hát làm tròn 15 phút, xử lý khiếu nại, thu tiền & xuất hóa đơn PDF"
      allowedRoles={['NHAN_VIEN']}
    >
      {alert && (
        <div className={`alert alert-${alert.type}`}>
          <div>{alert.text}</div>
        </div>
      )}

      <div className="tab-bar" style={{ marginBottom: 18 }}>
        <button type="button" className={`tab-btn ${billingTab === 'thu-tien' ? 'active' : ''}`} onClick={() => setBillingTab('thu-tien')}>
          Thu tiền &amp; Hóa đơn
        </button>
        <button type="button" className={`tab-btn ${billingTab === 'lich-su' ? 'active' : ''}`} onClick={() => setBillingTab('lich-su')}>
          Lịch sử hóa đơn ({history.length})
        </button>
      </div>

      {billingTab === 'thu-tien' && (
      <div className="split-layout">
        <div className="card no-print" style={{ marginBottom: 0 }}>
          <div className="card-header">
            <div>
              <div className="card-title">Tính tiền &amp; Đối chiếu hóa đơn</div>
              <div className="card-subtitle">
                Chọn phòng đang hát, điều chỉnh giờ ra / khung giờ / khuyến mãi để xem hóa đơn cập nhật tức thời
              </div>
            </div>
            <button
              type="button"
              className="btn btn-outline btn-sm"
              onClick={() => {
                loadOverview(true)
                loadHistory()
              }}
              disabled={loading}
            >
              {loading ? 'Đang tải...' : '⟳ Làm mới'}
            </button>
          </div>

          {loading && !overview ? (
            <div className="text-muted" style={{ padding: '18px 0', textAlign: 'center' }}>
              Đang tải dữ liệu...
            </div>
          ) : phongDangHat.length === 0 ? (
            <div className="alert alert-warning">
              <div>Hiện không có phòng nào đang hát cần thanh toán.</div>
            </div>
          ) : (
            <>
              <div className="form-grid">
                <div className="form-group full">
                  <label>
                    Chọn phòng đang hát cần thanh toán <span className="req">*</span>
                  </label>
                  <select value={selectedRoom} onChange={(e) => handleSelectRoom(e.target.value)}>
                    {phongDangHat.map((r) => {
                      const qua = soPhutQuaGio(r)
                      return (
                        <option key={r.maPhienCode || r.maPhong} value={r.maPhong}>
                          {r.maPhong} — {r.tenPhong} ({r.tenKhach || 'Khách vãng lai'})
                          {qua >= 30 ? ` [Quá giờ +${qua}p]` : ''}
                          {r.coKhieuNaiChoXuLy ? ' [Chờ Quản lý duyệt KN]' : ''}
                        </option>
                      )
                    })}
                  </select>
                  {activeRoom && soPhutQuaGio(activeRoom) >= 30 && (
                    <div className="alert alert-danger" style={{ marginTop: 10, marginBottom: 0 }}>
                      <div>
                        Phòng <strong>{activeRoom.maPhong}</strong> đã quá giờ kết thúc dự kiến{' '}
                        <strong>+{soPhutQuaGio(activeRoom)} phút</strong>. Vui lòng kiểm tra và thu tiền thanh toán.
                      </div>
                    </div>
                  )}
                </div>
                <div className="form-group">
                  <label>Giờ vào (hệ thống ghi nhận)</label>
                  <input type="text" value={gioVao} disabled readOnly />
                  <div className="text-muted" style={{ fontSize: 12.5 }}>
                    Không được chỉnh sửa giờ vào.
                  </div>
                </div>
                <div className="form-group">
                  <label>Giờ ra (kết thúc) <span className="req">*</span></label>
                  <Time24Select ariaLabel="Giờ ra" value={gioRa} onChange={setGioRa} />
                  {activeRoom && (
                    <div className="text-muted" style={{ fontSize: 12.5 }}>
                      Tối đa {activeRoom.gioRaToiDaText || activeRoom.gioRaToiDa || '--:--'} (muộn tối đa 60 phút).
                    </div>
                  )}
                </div>
                <div className="form-group">
                  <label>Khung giờ / Loại ngày</label>
                  <select value={maKhungGio} onChange={(e) => setMaKhungGio(e.target.value)}>
                    {khungGioList.map((k) => (
                      <option key={k.maKhungGio} value={k.maKhungGio}>
                        {k.tenKhungGio} (x{Number(k.heSoNhan).toFixed(2)})
                      </option>
                    ))}
                  </select>
                </div>
                <div className="form-group">
                  <label>Khuyến mãi áp dụng</label>
                  <select value={maUuDai} onChange={(e) => setMaUuDai(e.target.value)}>
                    {uuDaiList.map((u) => (
                      <option key={u.maUuDai} value={u.maUuDai}>
                        {u.tenUuDai}
                      </option>
                    ))}
                  </select>
                </div>
              </div>

              {calcError && (
                <div className="alert alert-danger">
                  <div>
                    {calcError}
                    {newOrderUrl && (
                      <Link className="btn btn-outline btn-sm" style={{ marginLeft: 8 }} to={newOrderUrl}>
                        Tạo đơn mới
                      </Link>
                    )}
                  </div>
                </div>
              )}

              {activeRoom && (
                <div style={{ marginBottom: 14 }}>
                  <div className="detail-kv">
                    <span className="text-muted">Khách đứng tên</span>
                    <strong>
                      {activeRoom.tenKhach || 'Khách vãng lai'}
                      {activeRoom.maKH ? ` (${activeRoom.maKH})` : ''}
                    </strong>
                  </div>
                  <div className="detail-kv">
                    <span className="text-muted">Hạng thành viên</span>
                    <span className="badge badge-purple">{activeRoom.hangThanhVien || 'Thường'}</span>
                  </div>
                  <div className="detail-kv">
                    <span className="text-muted">Giá giờ chuẩn</span>
                    <strong>{fmtMoney(activeRoom.giaTheoGio)}/giờ</strong>
                  </div>
                  <div className="detail-kv">
                    <span className="text-muted">Tiền đặt cọc</span>
                    <strong>{fmtMoney(activeRoom.tienCoc)}</strong>
                  </div>
                </div>
              )}

              {hasPendingComplaint && (
                <div className="alert alert-warning">
                  <div>
                    <strong>Đang chờ Quản lý giải quyết khiếu nại của phòng {bill?.maPhong}.</strong>
                    <br />
                    Tạm khóa nút xác nhận thu tiền cho đến khi Quản lý phê duyệt hoặc phản hồi.
                  </div>
                </div>
              )}

              {!hasPendingComplaint && bill?.trangThaiKhieuNai && (
                <div className={`alert ${bill.trangThaiKhieuNai === 'Đã chấp nhận' ? 'alert-success' : 'alert-info'}`}>
                  <div>
                    <strong>Quản lý đã {bill.trangThaiKhieuNai.toLowerCase()} khiếu nại:</strong>
                    <br />
                    {bill.phanHoiQuanLyKhieuNai || 'Đã hoàn tất xử lý.'}
                  </div>
                </div>
              )}

              <div
                style={{
                  display: 'flex',
                  justifyContent: 'space-between',
                  alignItems: 'center',
                  margin: '10px 0 8px',
                  gap: 10,
                  flexWrap: 'wrap',
                }}
              >
                <div className="fw-bold">Chi tiết dịch vụ đã giao của phòng</div>
                <button
                  type="button"
                  className="btn btn-warning btn-sm"
                  onClick={openComplaintModal}
                  disabled={!bill || hasPendingComplaint}
                >
Gửi yêu cầu khiếu nại lên Quản lý
                </button>
              </div>
              <div className="table-wrap" style={{ marginBottom: 16 }}>
                <table>
                  <thead>
                    <tr>
                      <th>Phiếu</th>
                      <th>Mặt hàng</th>
                      <th className="text-center">SL</th>
                      <th className="text-right">Đơn giá</th>
                      <th className="text-right">Thành tiền</th>
                    </tr>
                  </thead>
                  <tbody>
                    {!bill || bill.dichVuChiTiet.length === 0 ? (
                      <tr>
                        <td colSpan={5} className="text-center text-muted">
                          {calcError || 'Phòng chưa gọi dịch vụ nào đã giao.'}
                        </td>
                      </tr>
                    ) : (
                      bill.dichVuChiTiet.map((it, idx) => (
                        <tr key={`${it.maPhieuGoi}-${it.maDichVu}-${idx}`}>
                          <td>{it.maPhieuGoi}</td>
                          <td className="fw-bold">{it.tenDichVu}</td>
                          <td className="text-center">{it.soLuong}</td>
                          <td className="text-right">{fmtMoney(it.donGia)}</td>
                          <td className="text-right fw-bold">{fmtMoney(it.thanhTien)}</td>
                        </tr>
                      ))
                    )}
                  </tbody>
                </table>
              </div>

              {bill && (
                <div style={{ borderTop: '1px solid var(--border)', paddingTop: 14 }}>
                  <div className="form-group">
                    <label>
                      Phương thức thanh toán <span className="req">*</span>
                    </label>
                    <select
                      value={phuongThuc}
                      onChange={(e) => {
                        setPhuongThuc(e.target.value)
                        setQrFail(false)
                      }}
                      disabled={payLocked}
                    >
                      <option value="Tiền mặt">Tiền mặt</option>
                      <option value="Chuyển khoản/QR">Chuyển khoản / Quét mã QR</option>
                    </select>
                  </div>

                  {phuongThuc === 'Chuyển khoản/QR' && (
                    <>
                      <div className="qr-box">
                        <div style={{ fontWeight: 700, fontSize: 14, marginBottom: 6 }}>
                          KARAOKE XUÂN HUY • VIETQR
                        </div>
                        <svg width="140" height="140" viewBox="0 0 140 140" style={{ display: 'block', margin: '0 auto' }}>
                          <rect width="140" height="140" fill="#fff" />
                          <rect x="10" y="10" width="36" height="36" fill="#0E1628" />
                          <rect x="16" y="16" width="24" height="24" fill="#fff" />
                          <rect x="22" y="22" width="12" height="12" fill="#2563EB" />
                          <rect x="94" y="10" width="36" height="36" fill="#0E1628" />
                          <rect x="100" y="16" width="24" height="24" fill="#fff" />
                          <rect x="106" y="22" width="12" height="12" fill="#38BDF8" />
                          <rect x="10" y="94" width="36" height="36" fill="#0E1628" />
                          <rect x="16" y="100" width="24" height="24" fill="#fff" />
                          <rect x="22" y="106" width="12" height="12" fill="#2563EB" />
                          <rect x="56" y="14" width="10" height="10" fill="#0E1628" />
                          <rect x="72" y="24" width="12" height="12" fill="#0E1628" />
                          <rect x="54" y="54" width="32" height="32" fill="#15213A" />
                          <rect x="62" y="62" width="16" height="16" fill="#38BDF8" />
                          <rect x="14" y="58" width="14" height="14" fill="#0E1628" />
                          <rect x="34" y="68" width="12" height="12" fill="#0E1628" />
                          <rect x="96" y="60" width="14" height="14" fill="#0E1628" />
                          <rect x="114" y="74" width="12" height="16" fill="#0E1628" />
                          <rect x="58" y="98" width="14" height="14" fill="#0E1628" />
                          <rect x="82" y="108" width="18" height="16" fill="#0E1628" />
                          <rect x="108" y="102" width="16" height="16" fill="#2563EB" />
                        </svg>
                        <div style={{ fontSize: 14, marginTop: 8 }}>
                          Số tiền: <strong>{fmtMoney(bill.tongThanhToan)}</strong>
                        </div>
                        <div style={{ fontSize: 13, color: 'var(--text-muted)' }}>
                          Nội dung: <span>{qrRef}</span>
                        </div>
                      </div>
                      <div className="form-group">
                        <label>Mã giao dịch ngân hàng (Nhân viên ghi nhận)</label>
                        <input
                          type="text"
                          placeholder="VD: FT26121499881"
                          value={maGiaoDich}
                          onChange={(e) => setMaGiaoDich(e.target.value)}
                          disabled={payLocked}
                        />
                      </div>
                      {qrFail && (
                        <div className="alert alert-danger">
                                                      <div>
                            Giao dịch chuyển khoản/QR chưa được xác nhận thành công. Vui lòng thử lại hoặc{' '}
                            <strong>chọn phương thức thanh toán khác</strong> (Tiền mặt).
                          </div>
                        </div>
                      )}
                      <div className="btn-group">
                        <button
                          type="button"
                          className="btn btn-success"
                          style={{ flex: 1 }}
                          disabled={payLocked}
                          onClick={() => handleCheckout('Chuyển khoản/QR')}
                        >
{submitting ? 'Đang xử lý...' : 'Xác nhận đã nhận tiền'}
                        </button>
                        <button
                          type="button"
                          className="btn btn-danger"
                          disabled={submitting}
                          onClick={() => setQrFail(true)}
                        >
Giao dịch chưa thành công
                        </button>
                      </div>
                    </>
                  )}

                  {phuongThuc === 'Tiền mặt' && (
                    <button
                      type="button"
                      className="btn btn-primary"
                      style={{ width: '100%' }}
                      disabled={payLocked}
                      onClick={() => handleCheckout('Tiền mặt')}
                    >
                      {submitting ? 'Đang xử lý...' : 'Xác nhận đã nhận tiền mặt & In hóa đơn'}
                    </button>
                  )}
                </div>
              )}

              {lastCheckout && (
                <div style={{ marginTop: 12 }} className="btn-group">
                  <button
                    type="button"
                    className="btn btn-outline btn-sm"
                    onClick={() => handleDownloadPdf(lastCheckout.maHoaDon)}
                    disabled={downloading === lastCheckout.maHoaDon}
                  >
                    {downloading === lastCheckout.maHoaDon
                      ? 'Đang tải PDF...'
                      : `Tải PDF / In hóa đơn ${lastCheckout.maHoaDon}`}
                  </button>
                </div>
              )}

              <div className="text-muted" style={{ fontSize: 12.5, marginTop: 10 }}>
                {calculating
                  ? 'Đang tính lại hóa đơn...'
                  : 'Hóa đơn tạm tính tự động cập nhật khi đổi phòng, giờ ra, khung giờ hoặc khuyến mãi.'}
              </div>
            </>
          )}
        </div>

        <div className="card" style={{ marginBottom: 0 }}>
          <div className="card-header no-print">
            <div className="card-title">Xem trước hóa đơn thanh toán</div>
            <button
              type="button"
              className="btn btn-outline btn-sm"
              onClick={() => window.print()}
              disabled={!bill}
            >
In hóa đơn
            </button>
          </div>

          <div className="invoice-paper">
            <div style={{ textAlign: 'center', marginBottom: 16 }}>
              <div style={{ fontSize: 19, fontWeight: 700, color: '#fff' }}>KARAOKE XUÂN HUY</div>
              <div style={{ fontSize: 14, color: 'var(--text-muted)', marginTop: 2 }}>
                HÓA ĐƠN THANH TOÁN DỊCH VỤ
              </div>
            </div>

            {!bill ? (
              <div className="text-muted">
                {calcError || 'Chọn một phòng đang hát để xem hóa đơn.'}
              </div>
            ) : (
              <>
                <div
                  style={{
                    fontSize: 14.5,
                    lineHeight: 1.65,
                    marginBottom: 14,
                    borderBottom: '1px solid var(--border)',
                    paddingBottom: 12,
                  }}
                >
                  <div>
                    <strong>Phòng:</strong> {bill.maPhong} ({bill.tenPhong}
                    {bill.tenLoaiPhong ? ` • ${bill.tenLoaiPhong}` : ''})
                    {bill.maPhienCode ? (
                      <>
                        {' '}| <strong>Mã phiên:</strong> <code>{bill.maPhienCode}</code>
                      </>
                    ) : null}
                  </div>
                  <div>
                    <strong>Nhân viên lập HĐ:</strong> {bill.nhanVienLap || '—'}
                  </div>
                  <div>
                    <strong>Khách hàng:</strong> {bill.tenKhach}
                    {bill.maKH ? ` (${bill.maKH}` : ''}
                    {bill.maKH ? `, Hạng ${bill.hangThanhVien})` : ''}
                  </div>
                  <div>
                    <strong>Thời gian:</strong> {bill.gioVao} → {bill.gioRa} (
                    <strong>{fmtHours(bill.soGioLamTron)} giờ</strong> — làm tròn 15 phút)
                  </div>
                </div>

                <div className="summary-row">
                  <span>
                    Tiền giờ hát ({fmtHours(bill.soGioLamTron)}h × {fmtMoney(bill.donGiaGioApDung)})
                  </span>
                  <span>{fmtMoney(bill.tienGioHat)}</span>
                </div>
                <div className="summary-row">
                  <span>Tiền dịch vụ ({bill.dichVuChiTiet.length} dòng món)</span>
                  <span>{fmtMoney(bill.tienDichVu)}</span>
                </div>
                <div className="summary-row" style={{ borderTop: '1px solid var(--border)', paddingTop: 8 }}>
                  <strong>Tạm tính</strong>
                  <strong>{fmtMoney(bill.tamTinh)}</strong>
                </div>
                <div className="summary-row" style={{ color: '#34D399' }}>
                  <span>
                    Giảm giá thành viên ({bill.hangThanhVien} {bill.phanTramGiamHang || 0}%)
                  </span>
                  <span>- {fmtMoney(bill.giamThanhVien)}</span>
                </div>
                <div className="summary-row" style={{ color: '#34D399' }}>
                  <span>Khuyến mãi ({bill.tenUuDai})</span>
                  <span>- {fmtMoney(bill.giamKhuyenMai)}</span>
                </div>
                <div className="summary-row" style={{ color: '#7DD3FC' }}>
                  <span>Trừ tiền đặt cọc</span>
                  <span>- {fmtMoney(bill.tienCoc)}</span>
                </div>
                <div className="summary-row total">
                  <span>TỔNG THANH TOÁN</span>
                  <span>{fmtMoney(bill.tongThanhToan)}</span>
                </div>
                <div style={{ fontSize: 14, color: 'var(--accent-text)', marginTop: 8 }}>
Điểm tích lũy cộng thêm dự kiến: <strong>+{bill.diemCongDuKien} điểm</strong>
                </div>
              </>
            )}
          </div>

        </div>
      </div>
      )}

      {billingTab === 'lich-su' && (
        <div className="card">
          <div className="card-header">
            <div>
              <div className="card-title">Lịch sử hóa đơn đã hoàn tất</div>
              <div className="card-subtitle">Toàn bộ hóa đơn gần đây, tải PDF hoặc in lại</div>
            </div>
            <button type="button" className="btn btn-outline btn-sm" onClick={loadHistory} disabled={loading}>
              Làm mới
            </button>
          </div>
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Mã HĐ</th>
                  <th>Ngày</th>
                  <th>Phòng</th>
                  <th>Khách hàng</th>
                  <th className="text-right">Tổng TT</th>
                  <th>PT</th>
                  <th></th>
                </tr>
              </thead>
              <tbody>
                {history.length === 0 ? (
                  <tr>
                    <td colSpan={7} className="text-center text-muted">
                      Chưa có hóa đơn nào.
                    </td>
                  </tr>
                ) : (
                  history.map((inv) => (
                    <tr key={inv.maHoaDon}>
                      <td className="fw-bold">{inv.maHoaDon}</td>
                      <td>{inv.ngayLap}</td>
                      <td>
                        <span className="badge badge-purple">{inv.maPhong}</span>
                      </td>
                      <td>{inv.tenKhach}</td>
                      <td className="text-right fw-bold">{fmtMoney(inv.tongThanhToan)}</td>
                      <td>{inv.phuongThuc}</td>
                      <td>
                        <button
                          type="button"
                          className="btn btn-outline btn-sm"
                          onClick={() => handleDownloadPdf(inv.maHoaDon)}
                          disabled={downloading === inv.maHoaDon}
                        >
                          {downloading === inv.maHoaDon ? '...' : 'PDF'}
                        </button>
                      </td>
                    </tr>
                  ))
                )}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {complaintOpen && bill && (
        <div className="modal-backdrop">
          <div className="modal">
            <div className="modal-header">
              <div className="card-title">Gửi yêu cầu xử lý khiếu nại lên Quản lý</div>
              <button
                type="button"
                className="btn btn-outline btn-sm"
                onClick={() => setComplaintOpen(false)}
                disabled={complaintSubmitting}
              >
                ✕
              </button>
            </div>
            <div className="modal-body">
              <div className="alert alert-info" style={{ marginBottom: 14 }}>
                <div>
                  Nhân viên ghi nhận nội dung khách phản ánh và số liệu đề xuất điều chỉnh.{' '}
                  <strong>Quản lý</strong> sẽ là người phê duyệt điều chỉnh trước khi xuất hóa đơn.
                </div>
              </div>
              {complaintError && (
                <div className="alert alert-danger">
                  <div>{complaintError}</div>
                </div>
              )}
              <div className="form-group">
                <label>
                  Nội dung khách hàng phản ánh <span className="req">*</span>
                </label>
                <textarea
                  rows="2"
                  placeholder="VD: Khách báo chỉ dùng 4 lon Bia Tiger thay vì 6 lon trên phiếu..."
                  value={complaintReason}
                  onChange={(e) => setComplaintReason(e.target.value)}
                  style={{ width: '100%' }}
                />
              </div>
              <div className="form-group">
                <label>Giờ kết thúc đề xuất điều chỉnh (nếu khách phản ánh giờ hát)</label>
                <input
                  type="time"
                  value={complaintGioRa}
                  onChange={(e) => setComplaintGioRa(e.target.value)}
                />
              </div>
              <div>
                <label style={{ display: 'block', marginBottom: 6 }}>
                  Số lượng dịch vụ đề xuất sau điều chỉnh (nhập 0 nếu đề xuất hủy món):
                </label>
                <div className="table-wrap">
                  <table>
                    <thead>
                      <tr>
                        <th>Mặt hàng &amp; Mã phiếu</th>
                        <th className="text-center">SL hiện tại</th>
                        <th className="text-center">SL đề xuất</th>
                      </tr>
                    </thead>
                    <tbody>
                      {(bill.dichVuChiTiet || []).length === 0 ? (
                        <tr>
                          <td colSpan={3} className="text-center text-muted">
                            Phòng chưa có dịch vụ đã giao.
                          </td>
                        </tr>
                      ) : (
                        bill.dichVuChiTiet.map((it) => (
                          <tr key={it.maChiTietGoi}>
                            <td>
                              <strong>{it.tenDichVu}</strong>{' '}
                              <span className="text-muted">({it.maPhieuGoi})</span>
                            </td>
                            <td className="text-center">{it.soLuong}</td>
                            <td className="text-center">
                              <input
                                type="number"
                                min="0"
                                max={it.soLuong}
                                value={complaintQty[it.maChiTietGoi] ?? it.soLuong}
                                onChange={(e) =>
                                  setComplaintQty((prev) => ({
                                    ...prev,
                                    [it.maChiTietGoi]: e.target.value,
                                  }))
                                }
                                style={{ width: 80, textAlign: 'center' }}
                              />
                            </td>
                          </tr>
                        ))
                      )}
                    </tbody>
                  </table>
                </div>
              </div>
            </div>
            <div className="modal-footer">
              <button
                type="button"
                className="btn btn-outline"
                onClick={() => setComplaintOpen(false)}
                disabled={complaintSubmitting}
              >
                Hủy
              </button>
              <button
                type="button"
                className="btn btn-primary"
                onClick={handleSubmitComplaint}
                disabled={complaintSubmitting}
              >
{complaintSubmitting ? 'Đang gửi...' : 'Gửi lên Quản lý xử lý'}
              </button>
            </div>
          </div>
        </div>
      )}
    </InternalLayout>
  )
}
