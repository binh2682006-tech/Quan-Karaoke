import { useEffect, useState } from 'react'
import { Link, useSearchParams } from 'react-router-dom'
import CustomerLayout from '../../components/layout/CustomerLayout.jsx'
import Time24Select from '../../components/booking/Time24Select.jsx'
import { getTraCuu } from '../../api/publicApi.js'
import { kiemTraPhongTrong, guiYeuCauDatPhong } from '../../api/datPhongApi.js'
import { khungGioHopLe, laQuaDem, fmtKhungGio } from '../../utils/khungGio.js'
import { Search, CheckCircle2, AlertCircle, XCircle } from 'lucide-react'

function todayStr() {
  const d = new Date()
  const y = d.getFullYear()
  const m = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  return `${y}-${m}-${day}`
}

function fmtMoney(value) {
  return `${Math.round(Number(value || 0)).toLocaleString('vi-VN')} đ`
}

function fmtGiaGio(value) {
  return `${Math.round(Number(value || 0) / 1000)}k/h`
}

export default function CustomerBookingPage() {
  const [searchParams] = useSearchParams()
  const preType = searchParams.get('type') || ''

  const [roomTypes, setRoomTypes] = useState([])
  const [form, setForm] = useState({
    loaiPhong: '',
    soNguoi: 6,
    ngayHat: todayStr(),
    gioBatDau: '19:00',
    gioKetThuc: '21:30',
  })
  const [searching, setSearching] = useState(false)
  const [result, setResult] = useState(null)
  const [pickedRoom, setPickedRoom] = useState(null)
  const [xacNhanQua, setXacNhanQua] = useState('SMS')
  const [ghiChu, setGhiChu] = useState('')
  const [submitting, setSubmitting] = useState(false)
  const [alert, setAlert] = useState(null)

  useEffect(() => {
    let alive = true
    async function loadTypes() {
      try {
        const data = await getTraCuu()
        if (!alive) return
        const types = data?.bangGiaKhungGio || []
        setRoomTypes(types)
        if (preType) {
          const matched = types.find(
            (t) => (t.tenLoaiPhong || '').toLowerCase() === preType.toLowerCase(),
          )
          if (matched) {
            setForm((prev) => ({ ...prev, loaiPhong: matched.tenLoaiPhong }))
          }
        }
      } catch {
        // Không chặn màn hình đặt phòng nếu lỗi tải loại phòng
      }
    }
    loadTypes()
    return () => {
      alive = false
    }
  }, [preType])

  function updateField(field, value) {
    setForm((prev) => ({ ...prev, [field]: value }))
  }

  async function handleSearch() {
    setAlert(null)
    setResult(null)
    setPickedRoom(null)

    if (!form.loaiPhong || !form.ngayHat || !form.gioBatDau || !form.gioKetThuc) {
      setAlert({ type: 'warning', text: 'Vui lòng chọn đầy đủ loại phòng, ngày hát và khung giờ.' })
      return
    }
    const soNguoi = Number(form.soNguoi)
    if (!soNguoi || soNguoi <= 0) {
      setAlert({ type: 'danger', text: 'Số người phải lớn hơn 0.' })
      return
    }
    if (!khungGioHopLe(form.gioBatDau, form.gioKetThuc)) {
      setAlert({
        type: 'danger',
        text: 'Khung giờ không hợp lệ: giờ kết thúc phải sau giờ nhận phòng (ca qua đêm tối đa 12 giờ).',
      })
      return
    }
    const startDt = new Date(`${form.ngayHat}T${form.gioBatDau}:00`)
    if (startDt.getTime() < Date.now() - 5 * 60 * 1000) {
      setAlert({
        type: 'danger',
        text: 'Không thể đặt phòng trong quá khứ. Vui lòng chọn ngày và giờ nhận phòng từ hiện tại trở đi.',
      })
      return
    }

    setSearching(true)
    try {
      const data = await kiemTraPhongTrong({
        loaiPhong: form.loaiPhong,
        soNguoi,
        ngayHat: form.ngayHat,
        gioBatDau: form.gioBatDau,
        gioKetThuc: form.gioKetThuc,
      })
      if (!data.danhSachPhongTrong || data.danhSachPhongTrong.length === 0) {
        setAlert({
          type: 'danger',
          text: `Hiện không còn phòng loại ${form.loaiPhong} phù hợp cho ${soNguoi} người trong khung giờ ${fmtKhungGio(form.gioBatDau, form.gioKetThuc)}. Bạn vui lòng chọn loại phòng hoặc khung giờ khác.`,
        })
        return
      }
      setResult(data)
      setPickedRoom(data.danhSachPhongTrong[0])
    } catch (err) {
      setAlert({
        type: 'danger',
        text: err?.response?.data?.message || 'Không kiểm tra được phòng trống. Vui lòng thử lại.',
      })
    } finally {
      setSearching(false)
    }
  }

  async function handleSubmit() {
    if (!pickedRoom) return
    setSubmitting(true)
    setAlert(null)
    try {
      const data = await guiYeuCauDatPhong({
        maPhong: pickedRoom.maPhong,
        soNguoi: Number(form.soNguoi),
        ngayHat: form.ngayHat,
        gioBatDau: form.gioBatDau,
        gioKetThuc: form.gioKetThuc,
        xacNhanQua,
        ghiChu: ghiChu.trim(),
      })
      setResult(null)
      setPickedRoom(null)
      setGhiChu('')
      setAlert({
        type: 'success',
        text: `Đã gửi yêu cầu đặt phòng ${data.maPhieuDat} (${data.maPhong}, ${fmtKhungGio(form.gioBatDau, form.gioKetThuc)}). Phiếu đang ở trạng thái ${data.trangThai} — nhân viên sẽ xác nhận sớm nhất!`,
        link: true,
      })
    } catch (err) {
      setAlert({
        type: 'danger',
        text: err?.response?.data?.message || 'Không gửi được yêu cầu đặt phòng. Vui lòng thử lại.',
      })
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <CustomerLayout requireCustomer>
      <div className="card">
        <div className="card-header">
          <div>
            <div className="card-title">Đặt phòng hát</div>
            <div className="card-subtitle">
              Chọn loại phòng, số lượng khách và khung giờ mong muốn để tìm phòng trống ngay
            </div>
          </div>
        </div>

        {alert && (
          <div className={`alert alert-${alert.type}`}>
            {alert.type === 'success' ? <CheckCircle2 size={18} strokeWidth={1.75} style={{ flexShrink: 0, marginTop: 1 }} /> : <AlertCircle size={18} strokeWidth={1.75} style={{ flexShrink: 0, marginTop: 1 }} />}
            <div>
              {alert.text}
              {alert.link && (
                <Link to="/khach-lich-su">Xem phiếu của tôi →</Link>
              )}
            </div>
          </div>
        )}

        <div className="form-grid-3">
          <div className="form-group">
            <label>Loại phòng <span className="req">*</span></label>
            <select value={form.loaiPhong} onChange={(e) => updateField('loaiPhong', e.target.value)}>
              <option value="">-- Chọn loại phòng --</option>
              {roomTypes.map((t) => (
                <option key={t.maLoaiPhong} value={t.tenLoaiPhong}>
                  Phòng {t.tenLoaiPhong} ({t.moTaSucChua || `${t.giaGioChuan}đ/h`})
                </option>
              ))}
            </select>
          </div>
          <div className="form-group">
            <label>Số người <span className="req">*</span></label>
            <input
              type="number"
              min="1"
              value={form.soNguoi}
              onChange={(e) => updateField('soNguoi', e.target.value)}
            />
          </div>
          <div className="form-group">
            <label>Ngày hát <span className="req">*</span></label>
            <input
              type="date"
              min={todayStr()}
              value={form.ngayHat}
              onChange={(e) => updateField('ngayHat', e.target.value)}
            />
          </div>
          <div className="form-group">
            <label>Giờ nhận phòng (24h) <span className="req">*</span></label>
            <Time24Select
              ariaLabel="Giờ nhận phòng"
              value={form.gioBatDau}
              onChange={(value) => updateField('gioBatDau', value)}
            />
          </div>
          <div className="form-group">
            <label>Giờ kết thúc dự kiến (24h) <span className="req">*</span></label>
            <Time24Select
              ariaLabel="Giờ kết thúc dự kiến"
              value={form.gioKetThuc}
              onChange={(value) => updateField('gioKetThuc', value)}
            />
          </div>
          <div className="form-group" style={{ justifyContent: 'flex-end' }}>
            <button type="button" className="btn btn-primary" onClick={handleSearch} disabled={searching}>
              {searching ? 'Đang tìm...' : 'Tìm phòng trống'}
            </button>
          </div>
        </div>
        {laQuaDem(form.gioBatDau, form.gioKetThuc) && khungGioHopLe(form.gioBatDau, form.gioKetThuc) && (
          <div className="text-muted" style={{ fontSize: 13, marginTop: 10 }}>
            Khung giờ qua nửa đêm (+1 ngày) • tối đa 12 giờ/phiên
          </div>
        )}
      </div>

      {result && (
        <div className="card">
          <div className="card-header">
            <div>
              <div className="card-title">Chọn phòng trống phù hợp</div>
              <div className="card-subtitle">Bấm vào ô phòng bạn muốn đặt rồi xác nhận yêu cầu</div>
            </div>
            <span className="badge badge-success">{result.tongPhongTrong} phòng trống</span>
          </div>

          <div className="room-workspace">
            <div className="room-tile-grid">
              {result.danhSachPhongTrong.map((r) => (
                <button
                  key={r.maPhong}
                  type="button"
                  className={`room-tile ${pickedRoom?.maPhong === r.maPhong ? 'selected' : ''}`}
                  onClick={() => setPickedRoom(r)}
                >
                  <div className="room-tile-top">
                    <span className="room-tile-code">{r.maPhong}</span>
                    <span className="status-dot dot-trong"></span>
                  </div>
                  <div className="room-tile-name">{r.tenPhong}</div>
                  <div><span className="badge badge-success">Còn trống</span></div>
                  <div className="room-tile-meta">
                    <span>{r.sucChua} người</span>
                    <span>{fmtGiaGio(r.giaTheoGio)}</span>
                  </div>
                </button>
              ))}
            </div>

            <div className="room-detail-panel">
              <div className="card-title" style={{ marginBottom: 12 }}>
                Xác nhận thông tin đặt phòng
              </div>
              <div style={{ marginBottom: 14 }}>
                <div className="detail-kv">
                  <span className="text-muted">Phòng chọn</span>
                  <strong>{pickedRoom ? `${pickedRoom.maPhong} — ${pickedRoom.tenPhong}` : '—'}</strong>
                </div>
                <div className="detail-kv">
                  <span className="text-muted">Khung giờ</span>
                  <strong>{form.ngayHat} ({fmtKhungGio(form.gioBatDau, form.gioKetThuc)})</strong>
                </div>
                <div className="detail-kv">
                  <span className="text-muted">Thời lượng</span>
                  <strong>{result.thoiLuongGio} giờ</strong>
                </div>
                <div className="detail-kv">
                  <span className="text-muted">Tiền giờ dự kiến</span>
                  <strong style={{ color: 'var(--accent-text)' }}>
                    {fmtMoney(pickedRoom?.tienGioDuKien || 0)}
                  </strong>
                </div>
              </div>

              <div className="form-group">
                <label>Nhận thông báo xác nhận qua</label>
                <select value={xacNhanQua} onChange={(e) => setXacNhanQua(e.target.value)}>
                  <option value="SMS">Tin nhắn SMS</option>
                  <option value="Email">Email</option>
                </select>
              </div>
              <div className="form-group">
                <label>Yêu cầu thêm (nếu có)</label>
                <input
                  type="text"
                  placeholder="VD: Chuẩn bị thêm 1 micro, trang trí sinh nhật..."
                  value={ghiChu}
                  onChange={(e) => setGhiChu(e.target.value)}
                />
              </div>
              <button
                type="button"
                className="btn btn-primary"
                style={{ width: '100%' }}
                onClick={handleSubmit}
                disabled={submitting || !pickedRoom}
              >
                {submitting ? 'Đang gửi...' : 'Gửi yêu cầu đặt phòng'}
              </button>
            </div>
          </div>
        </div>
      )}
    </CustomerLayout>
  )
}
