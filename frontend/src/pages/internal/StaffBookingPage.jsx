import { useCallback, useEffect, useMemo, useRef, useState } from 'react'
import InternalLayout from '../../components/layout/InternalLayout.jsx'
import InteractiveRoomSlotGrid from '../../components/booking/InteractiveRoomSlotGrid.jsx'
import {
  layLuoiTrangThaiPhong,
  traCuuKhachThanhVien,
  lapPhieuDatPhong,
  layDanhSachChoXacNhan,
  layLichDatPhong,
  xacNhanPhieuDat,
  huyPhieuDat,
} from '../../api/staffBookingApi.js'

const TABS = [
  { id: 'tao-phieu', label: '📝 Lập phiếu & Lưới trạng thái phòng' },
  { id: 'cho-xac-nhan', label: '⏳ Yêu cầu chờ xác nhận' },
  { id: 'lich-dat', label: '📅 Tất cả phiếu đặt theo Ngày & Giờ' },
]

const TRANG_THAI_OPTIONS = ['Chờ xác nhận', 'Đã xác nhận', 'Đã nhận phòng', 'Đã hủy', 'Đã trả phòng']

function dateStr(date) {
  const y = date.getFullYear()
  const m = String(date.getMonth() + 1).padStart(2, '0')
  const d = String(date.getDate()).padStart(2, '0')
  return `${y}-${m}-${d}`
}

function todayStr() {
  return dateStr(new Date())
}

function tomorrowStr() {
  const d = new Date()
  d.setDate(d.getDate() + 1)
  return dateStr(d)
}

function toMinutes(t) {
  if (!t || !t.includes(':')) return 0
  const [h, m] = t.split(':').map(Number)
  return h * 60 + m
}

function fmtMoney(value) {
  return `${Math.round(Number(value || 0)).toLocaleString('vi-VN')} đ`
}

function fmtGio(t) {
  return t ? String(t).slice(0, 5) : '--:--'
}

function badgeTrangThai(status) {
  if (status === 'Chờ xác nhận') return 'badge badge-warning'
  if (status === 'Đã xác nhận') return 'badge badge-success'
  if (status === 'Đã nhận phòng') return 'badge badge-singing'
  if (status === 'Đã hủy') return 'badge badge-danger'
  return 'badge badge-info'
}

function AlertBox({ type, children }) {
  if (!children) return null
  const icon = type === 'danger' ? '❌' : type === 'warning' ? '⚠️' : type === 'success' ? '✅' : 'ℹ️'
  return (
    <div className={`alert alert-${type}`}>
      <span>{icon}</span>
      <div>{children}</div>
    </div>
  )
}

export default function StaffBookingPage() {
  const [tab, setTab] = useState('tao-phieu')

  // Tiêu chí đánh giá lưới phòng
  const [tieuChi, setTieuChi] = useState({
    ngayHat: todayStr(),
    gioBatDau: '19:30',
    gioKetThuc: '22:00',
    soNguoi: 6,
    loaiPhong: '',
  })

  const [rooms, setRooms] = useState([])
  const [loadingGrid, setLoadingGrid] = useState(false)
  const [roomTypes, setRoomTypes] = useState([])
  const [gridError, setGridError] = useState(null)

  const [selectedMaPhong, setSelectedMaPhong] = useState('')
  const [selectedAlert, setSelectedAlert] = useState(null)

  // Form lập phiếu
  const [soDienThoai, setSoDienThoai] = useState('')
  const [hoTenKhach, setHoTenKhach] = useState('')
  const [tienCoc, setTienCoc] = useState(0)
  const [xacNhanQua, setXacNhanQua] = useState('SMS')
  const [ghiChu, setGhiChu] = useState('')
  const [member, setMember] = useState(null)
  const [lookingUp, setLookingUp] = useState(false)
  const [submitting, setSubmitting] = useState(false)
  const [formAlert, setFormAlert] = useState(null)

  // Tab 2: phiếu chờ xác nhận
  const [pending, setPending] = useState([])
  const [loadingPending, setLoadingPending] = useState(false)
  const [pendingAlert, setPendingAlert] = useState(null)
  const [actingMaPhieu, setActingMaPhieu] = useState('')

  // Tab 3: lịch đặt
  const [scheduleFilter, setScheduleFilter] = useState({
    ngayHat: todayStr(),
    loaiPhong: '',
    trangThai: '',
  })
  const [schedule, setSchedule] = useState([])
  const [loadingSchedule, setLoadingSchedule] = useState(false)
  const [scheduleAlert, setScheduleAlert] = useState(null)

  // Hộp hủy phiếu
  const [cancelTarget, setCancelTarget] = useState(null)
  const [cancelLyDo, setCancelLyDo] = useState('')
  const [cancelling, setCancelling] = useState(false)

  const aliveRef = useRef(true)
  useEffect(() => {
    aliveRef.current = true
    return () => {
      aliveRef.current = false
    }
  }, [])

  function updateTieuChi(field, value) {
    setTieuChi((prev) => ({ ...prev, [field]: value }))
  }

  const criteriaValid =
    tieuChi.ngayHat &&
    tieuChi.gioBatDau &&
    tieuChi.gioKetThuc &&
    toMinutes(tieuChi.gioKetThuc) > toMinutes(tieuChi.gioBatDau) &&
    Number(tieuChi.soNguoi) > 0

  const loadGrid = useCallback(async (tc) => {
    if (
      !tc.ngayHat ||
      !tc.gioBatDau ||
      !tc.gioKetThuc ||
      toMinutes(tc.gioKetThuc) <= toMinutes(tc.gioBatDau) ||
      !(Number(tc.soNguoi) > 0)
    ) {
      setGridError('Khung giờ hoặc số người chưa hợp lệ. Giờ kết thúc phải sau giờ bắt đầu.')
      return
    }
    setGridError(null)
    setLoadingGrid(true)
    try {
      const params = {
        ngayHat: tc.ngayHat,
        gioBatDau: tc.gioBatDau,
        gioKetThuc: tc.gioKetThuc,
        soNguoi: Number(tc.soNguoi),
      }
      if (tc.loaiPhong) params.loaiPhong = tc.loaiPhong
      const data = await layLuoiTrangThaiPhong(params)
      if (!aliveRef.current) return
      const list = Array.isArray(data) ? data : []
      setRooms(list)
      setRoomTypes((prev) => {
        const set = new Set(prev)
        for (const r of list) if (r.loaiPhong) set.add(r.loaiPhong)
        return [...set]
      })
    } catch (err) {
      if (!aliveRef.current) return
      setGridError(err?.response?.data?.message || 'Không tải được lưới trạng thái phòng.')
    } finally {
      if (aliveRef.current) setLoadingGrid(false)
    }
  }, [])

  // Tự động đánh giá lại lưới khi đổi tiêu chí (debounce nhẹ)
  useEffect(() => {
    if (tab !== 'tao-phieu') return
    const timer = setTimeout(() => {
      loadGrid(tieuChi)
    }, 250)
    return () => clearTimeout(timer)
  }, [tieuChi, tab, loadGrid])

  const loadPending = useCallback(async () => {
    setLoadingPending(true)
    try {
      const data = await layDanhSachChoXacNhan()
      if (!aliveRef.current) return
      setPending(Array.isArray(data) ? data : [])
    } catch (err) {
      if (!aliveRef.current) return
      setPendingAlert({
        type: 'danger',
        text: err?.response?.data?.message || 'Không tải được danh sách phiếu chờ xác nhận.',
      })
    } finally {
      if (aliveRef.current) setLoadingPending(false)
    }
  }, [])

  const loadSchedule = useCallback(async (filter) => {
    setLoadingSchedule(true)
    try {
      const params = {}
      if (filter.ngayHat) params.ngayHat = filter.ngayHat
      if (filter.loaiPhong) params.loaiPhong = filter.loaiPhong
      if (filter.trangThai) params.trangThai = filter.trangThai
      const data = await layLichDatPhong(params)
      if (!aliveRef.current) return
      setSchedule(Array.isArray(data) ? data : [])
    } catch (err) {
      if (!aliveRef.current) return
      setScheduleAlert({
        type: 'danger',
        text: err?.response?.data?.message || 'Không tải được lịch đặt phòng.',
      })
    } finally {
      if (aliveRef.current) setLoadingSchedule(false)
    }
  }, [])

  useEffect(() => {
    if (tab === 'cho-xac-nhan') {
      setPendingAlert(null)
      loadPending()
    }
  }, [tab, loadPending])

  useEffect(() => {
    if (tab === 'lich-dat') {
      setScheduleAlert(null)
      loadSchedule(scheduleFilter)
    }
  }, [tab, scheduleFilter, loadSchedule])

  // Tự động tra cứu khách thành viên khi nhập đủ 10 số điện thoại
  useEffect(() => {
    const sdt = soDienThoai.replace(/\s+/g, '').trim()
    if (!/^0[0-9]{9}$/.test(sdt)) {
      setMember(null)
      return
    }
    let cancel = false
    const timer = setTimeout(async () => {
      setLookingUp(true)
      try {
        const data = await traCuuKhachThanhVien(sdt)
        if (cancel) return
        setMember(data)
        if (data?.hoTen) setHoTenKhach(data.hoTen)
      } catch {
        if (!cancel) setMember(null)
      } finally {
        if (!cancel) setLookingUp(false)
      }
    }, 350)
    return () => {
      cancel = true
      clearTimeout(timer)
    }
  }, [soDienThoai])

  const selectedRoom = useMemo(
    () => rooms.find((r) => r.maPhong === selectedMaPhong) || null,
    [rooms, selectedMaPhong],
  )

  function handleSelectRoom(room) {
    if (!room) return
    if (!room.khaDung) {
      setSelectedAlert({
        type: 'warning',
        text: `Phòng ${room.maPhong} (${room.tenPhong}) không có sẵn cho khung giờ này: ${room.lyDoChiTiet || room.nhanTrangThai}.`,
      })
      return
    }
    setSelectedAlert(null)
    setSelectedMaPhong(room.maPhong)
    setFormAlert(null)
  }

  function resetForm() {
    setSelectedMaPhong('')
    setSoDienThoai('')
    setHoTenKhach('')
    setTienCoc(0)
    setXacNhanQua('SMS')
    setGhiChu('')
    setMember(null)
  }

  async function handleSubmit(e) {
    e.preventDefault()
    setFormAlert(null)
    if (!selectedRoom) {
      setFormAlert({ type: 'warning', text: 'Vui lòng chọn một ô phòng màu xanh lá trên lưới.' })
      return
    }
    const sdt = soDienThoai.replace(/\s+/g, '').trim()
    if (!sdt) {
      setFormAlert({ type: 'danger', text: 'Vui lòng nhập số điện thoại khách hàng.' })
      return
    }
    if (!hoTenKhach.trim()) {
      setFormAlert({ type: 'danger', text: 'Vui lòng nhập họ tên khách hàng.' })
      return
    }
    const coc = Number(tienCoc)
    if (Number.isNaN(coc) || coc < 0) {
      setFormAlert({ type: 'danger', text: 'Tiền đặt cọc không được âm.' })
      return
    }
    if (!criteriaValid) {
      setFormAlert({ type: 'danger', text: 'Khung giờ đặt phòng chưa hợp lệ.' })
      return
    }

    setSubmitting(true)
    try {
      const data = await lapPhieuDatPhong({
        maPhong: selectedRoom.maPhong,
        ngayHat: tieuChi.ngayHat,
        gioBatDau: tieuChi.gioBatDau,
        gioKetThuc: tieuChi.gioKetThuc,
        soNguoi: Number(tieuChi.soNguoi),
        soDienThoai: sdt,
        hoTenKhach: hoTenKhach.trim(),
        tienCoc: coc,
        xacNhanQua,
        ghiChu: ghiChu.trim() || null,
      })
      if (!aliveRef.current) return
      setFormAlert({
        type: 'success',
        text: `Đã lập phiếu ${data.maPhieuDat} cho phòng ${data.maPhong} (${data.tenPhong}) — ${data.ngayHat} ${fmtGio(data.gioBatDau)} - ${fmtGio(data.gioKetThuc)}, trạng thái ${data.trangThai}.`,
      })
      resetForm()
      await loadGrid(tieuChi)
    } catch (err) {
      if (!aliveRef.current) return
      setFormAlert({
        type: 'danger',
        text: err?.response?.data?.message || 'Không lập được phiếu đặt phòng. Vui lòng thử lại.',
      })
    } finally {
      if (aliveRef.current) setSubmitting(false)
    }
  }

  async function handleConfirmPending(phieu) {
    setPendingAlert(null)
    setActingMaPhieu(phieu.maPhieuDat)
    try {
      const data = await xacNhanPhieuDat(phieu.maPhieuDat)
      if (!aliveRef.current) return
      setPendingAlert({
        type: 'success',
        text: `Đã xác nhận phiếu ${data.maPhieuDat} (phòng ${data.maPhong}) — nhân viên ${data.maNhanVienXacNhan}. Đã gửi thông báo cho khách.`,
      })
      await loadPending()
    } catch (err) {
      if (!aliveRef.current) return
      setPendingAlert({
        type: 'danger',
        text: err?.response?.data?.message || 'Không xác nhận được phiếu.',
      })
    } finally {
      if (aliveRef.current) setActingMaPhieu('')
    }
  }

  function openCancel(phieu) {
    setCancelTarget(phieu)
    setCancelLyDo('')
  }

  function closeCancel() {
    if (cancelling) return
    setCancelTarget(null)
    setCancelLyDo('')
  }

  async function handleCancelConfirm() {
    if (!cancelTarget) return
    setCancelling(true)
    try {
      const data = await huyPhieuDat(cancelTarget.maPhieuDat, cancelLyDo.trim() || null)
      if (!aliveRef.current) return
      setCancelTarget(null)
      setCancelLyDo('')
      const text = `Đã hủy phiếu ${data.maPhieuDat} (phòng ${data.maPhong}) và giải phóng khung giờ.`
      if (tab === 'cho-xac-nhan') {
        setPendingAlert({ type: 'success', text })
        await loadPending()
      } else {
        setScheduleAlert({ type: 'success', text })
        await loadSchedule(scheduleFilter)
      }
    } catch (err) {
      if (!aliveRef.current) return
      const alert = {
        type: 'danger',
        text: err?.response?.data?.message || 'Không hủy được phiếu.',
      }
      if (tab === 'cho-xac-nhan') setPendingAlert(alert)
      else setScheduleAlert(alert)
      setCancelTarget(null)
    } finally {
      if (aliveRef.current) setCancelling(false)
    }
  }

  const cancelable = (p) => p.trangThai === 'Chờ xác nhận' || p.trangThai === 'Đã xác nhận'

  return (
    <InternalLayout
      title="Quản lý Đặt phòng"
      subtitle="Lập phiếu, duyệt phiếu online & theo dõi lịch đặt theo ngày/khung giờ"
      allowedRoles={['NHAN_VIEN']}
    >
      <div className="tab-bar" style={{ marginBottom: 18 }}>
        {TABS.map((t) => (
          <button
            key={t.id}
            type="button"
            className={`tab-btn ${tab === t.id ? 'active' : ''}`}
            onClick={() => setTab(t.id)}
          >
            {t.label}
          </button>
        ))}
      </div>

      {tab === 'tao-phieu' && (
        <>
          <div className="card">
            <div className="card-header">
              <div>
                <div className="card-title">Khung giờ &amp; nhu cầu đặt phòng</div>
                <div className="card-subtitle">
                  Thay đổi ngày hát, giờ hát, loại phòng hoặc số người — lưới 10 phòng bên dưới tự đánh giá lại
                </div>
              </div>
              <button
                type="button"
                className="btn btn-outline btn-sm"
                onClick={() => loadGrid(tieuChi)}
                disabled={loadingGrid}
              >
                {loadingGrid ? 'Đang tải...' : '⟳ Làm mới lưới'}
              </button>
            </div>

            <div className="form-grid-3">
              <div className="form-group">
                <label>Ngày hát <span className="req">*</span></label>
                <input
                  type="date"
                  value={tieuChi.ngayHat}
                  onChange={(e) => updateTieuChi('ngayHat', e.target.value)}
                />
              </div>
              <div className="form-group">
                <label>Giờ bắt đầu <span className="req">*</span></label>
                <input
                  type="time"
                  value={tieuChi.gioBatDau}
                  onChange={(e) => updateTieuChi('gioBatDau', e.target.value)}
                />
              </div>
              <div className="form-group">
                <label>Giờ kết thúc <span className="req">*</span></label>
                <input
                  type="time"
                  value={tieuChi.gioKetThuc}
                  onChange={(e) => updateTieuChi('gioKetThuc', e.target.value)}
                />
              </div>
              <div className="form-group">
                <label>Số người <span className="req">*</span></label>
                <input
                  type="number"
                  min="1"
                  value={tieuChi.soNguoi}
                  onChange={(e) => updateTieuChi('soNguoi', e.target.value)}
                />
              </div>
              <div className="form-group">
                <label>Loại phòng</label>
                <select
                  value={tieuChi.loaiPhong}
                  onChange={(e) => updateTieuChi('loaiPhong', e.target.value)}
                >
                  <option value="">Tất cả loại phòng</option>
                  {roomTypes.map((t) => (
                    <option key={t} value={t}>Phòng {t}</option>
                  ))}
                </select>
              </div>
            </div>

            <AlertBox type="danger">{gridError}</AlertBox>
          </div>

          <div className="room-workspace">
            <div>
              <InteractiveRoomSlotGrid
                rooms={rooms}
                loading={loadingGrid}
                selectedMaPhong={selectedMaPhong}
                onSelect={handleSelectRoom}
              />
              <AlertBox type={selectedAlert?.type}>{selectedAlert?.text}</AlertBox>
            </div>

            <div className="card" style={{ marginBottom: 0 }}>
              <div className="card-header">
                <div>
                  <div className="card-title">Lập phiếu đặt phòng</div>
                  <div className="card-subtitle">Phiếu tạo trực tiếp ở trạng thái Đã xác nhận</div>
                </div>
              </div>

              <AlertBox type={formAlert?.type}>{formAlert?.text}</AlertBox>

              <div
                style={{
                  background: 'var(--bg-input)',
                  border: '1px solid var(--border-strong)',
                  borderRadius: 10,
                  padding: '12px 14px',
                  marginBottom: 16,
                }}
              >
                <div className="detail-kv">
                  <span className="text-muted">Phòng đã chọn</span>
                  <strong>
                    {selectedRoom
                      ? `${selectedRoom.maPhong} — ${selectedRoom.tenPhong}`
                      : 'Chưa chọn (bấm ô phòng xanh lá)'}
                  </strong>
                </div>
                {selectedRoom && (
                  <>
                    <div className="detail-kv">
                      <span className="text-muted">Loại phòng / sức chứa</span>
                      <strong>{selectedRoom.loaiPhong} • {selectedRoom.sucChua} người</strong>
                    </div>
                    <div className="detail-kv">
                      <span className="text-muted">Giá giờ</span>
                      <strong>{fmtMoney(selectedRoom.giaTheoGio)} / giờ</strong>
                    </div>
                  </>
                )}
                <div className="detail-kv">
                  <span className="text-muted">Khung giờ</span>
                  <strong>{tieuChi.ngayHat} ({tieuChi.gioBatDau} - {tieuChi.gioKetThuc})</strong>
                </div>
              </div>

              <form onSubmit={handleSubmit} noValidate>
                <div className="form-grid">
                  <div className="form-group">
                    <label>Số điện thoại khách <span className="req">*</span></label>
                    <input
                      type="text"
                      placeholder="VD: 0988123456"
                      value={soDienThoai}
                      onChange={(e) => setSoDienThoai(e.target.value)}
                    />
                  </div>
                  <div className="form-group">
                    <label>Họ tên khách <span className="req">*</span></label>
                    <input
                      type="text"
                      placeholder="Nhập họ tên khách hàng"
                      value={hoTenKhach}
                      onChange={(e) => setHoTenKhach(e.target.value)}
                    />
                  </div>
                </div>

                {lookingUp && (
                  <div className="text-muted" style={{ fontSize: 13.5, marginBottom: 10 }}>
                    Đang tra cứu thành viên...
                  </div>
                )}
                {member && (
                  <div className="alert alert-info" style={{ marginBottom: 14 }}>
                    <span>⭐</span>
                    <div>
                      Khách thành viên <strong>{member.maKH}</strong> • Hạng <strong>{member.tenHang}</strong>
                      {Number(member.phanTramUuDai) > 0 && ` (Giảm ${member.phanTramUuDai}%)`}
                      {`, ${member.diemTichLuy} điểm`}
                    </div>
                  </div>
                )}

                <div className="form-grid">
                  <div className="form-group">
                    <label>Tiền đặt cọc (đ)</label>
                    <input
                      type="number"
                      min="0"
                      step="1000"
                      value={tienCoc}
                      onChange={(e) => setTienCoc(e.target.value)}
                    />
                  </div>
                  <div className="form-group">
                    <label>Gửi xác nhận qua</label>
                    <select value={xacNhanQua} onChange={(e) => setXacNhanQua(e.target.value)}>
                      <option value="SMS">Tin nhắn SMS</option>
                      <option value="Email">Email</option>
                    </select>
                  </div>
                </div>

                <div className="form-group">
                  <label>Ghi chú</label>
                  <input
                    type="text"
                    placeholder="VD: Chuẩn bị thêm micro, trang trí sinh nhật..."
                    value={ghiChu}
                    onChange={(e) => setGhiChu(e.target.value)}
                  />
                </div>

                <button
                  type="submit"
                  className="btn btn-primary"
                  style={{ width: '100%' }}
                  disabled={submitting || !selectedRoom}
                >
                  {submitting ? 'Đang lập phiếu...' : '✅ Lập phiếu & Xác nhận ngay'}
                </button>
              </form>
            </div>
          </div>
        </>
      )}

      {tab === 'cho-xac-nhan' && (
        <div className="card">
          <div className="card-header">
            <div>
              <div className="card-title">Yêu cầu đặt phòng chờ xác nhận ({pending.length})</div>
              <div className="card-subtitle">
                Phiếu khách gửi trực tuyến — hệ thống kiểm tra phòng tự động cho đúng khung giờ
              </div>
            </div>
            <button
              type="button"
              className="btn btn-outline btn-sm"
              onClick={loadPending}
              disabled={loadingPending}
            >
              {loadingPending ? 'Đang tải...' : '⟳ Làm mới'}
            </button>
          </div>

          <AlertBox type={pendingAlert?.type}>{pendingAlert?.text}</AlertBox>

          {loadingPending && pending.length === 0 ? (
            <div className="text-muted" style={{ padding: '24px 0', textAlign: 'center' }}>
              Đang tải danh sách chờ xác nhận...
            </div>
          ) : pending.length === 0 ? (
            <div className="text-muted" style={{ padding: '24px 0', textAlign: 'center' }}>
              Không có yêu cầu đặt phòng nào đang chờ xác nhận.
            </div>
          ) : (
            <div className="table-wrap">
              <table>
                <thead>
                  <tr>
                    <th>Mã phiếu</th>
                    <th>Khách hàng</th>
                    <th>Phòng</th>
                    <th>Ngày hát</th>
                    <th>⏰ Khung giờ</th>
                    <th>Số người</th>
                    <th>Kiểm tra phòng</th>
                    <th>Thao tác</th>
                  </tr>
                </thead>
                <tbody>
                  {pending.map((p) => (
                    <tr key={p.maPhieuDat}>
                      <td className="fw-bold">{p.maPhieuDat}</td>
                      <td>
                        <div className="fw-bold">{p.tenKhachHang}</div>
                        <div className="text-muted" style={{ fontSize: 13 }}>{p.soDienThoai}</div>
                      </td>
                      <td>{p.maPhong} — {p.tenPhong}</td>
                      <td>{p.ngayHat}</td>
                      <td>{fmtGio(p.gioBatDau)} - {fmtGio(p.gioKetThuc)}</td>
                      <td className="text-right">{p.soNguoi}</td>
                      <td>
                        {p.phongKhaDung ? (
                          <span className="badge badge-success">✓ Phòng {p.maPhong} trống ca này</span>
                        ) : (
                          <span className="badge badge-danger">⚠ {p.canhBao}</span>
                        )}
                      </td>
                      <td>
                        <div className="btn-group">
                          <button
                            type="button"
                            className="btn btn-primary btn-sm"
                            disabled={!p.phongKhaDung || actingMaPhieu === p.maPhieuDat}
                            onClick={() => handleConfirmPending(p)}
                          >
                            {actingMaPhieu === p.maPhieuDat ? 'Đang xử lý...' : '✓ Xác nhận'}
                          </button>
                          <button
                            type="button"
                            className="btn btn-outline btn-sm"
                            disabled={!cancelable(p)}
                            onClick={() => openCancel(p)}
                          >
                            Hủy
                          </button>
                        </div>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>
      )}

      {tab === 'lich-dat' && (
        <div className="card">
          <div className="card-header">
            <div>
              <div className="card-title">Tất cả phiếu đặt theo Ngày &amp; Giờ ({schedule.length})</div>
              <div className="card-subtitle">
                Sắp xếp theo Ngày hát tăng dần → Giờ bắt đầu tăng dần
              </div>
            </div>
            <button
              type="button"
              className="btn btn-outline btn-sm"
              onClick={() => loadSchedule(scheduleFilter)}
              disabled={loadingSchedule}
            >
              {loadingSchedule ? 'Đang tải...' : '⟳ Làm mới'}
            </button>
          </div>

          <div className="form-grid-3" style={{ marginBottom: 8 }}>
            <div className="form-group">
              <label>Ngày hát</label>
              <input
                type="date"
                value={scheduleFilter.ngayHat}
                onChange={(e) =>
                  setScheduleFilter((prev) => ({ ...prev, ngayHat: e.target.value }))
                }
              />
            </div>
            <div className="form-group">
              <label>Loại phòng</label>
              <select
                value={scheduleFilter.loaiPhong}
                onChange={(e) =>
                  setScheduleFilter((prev) => ({ ...prev, loaiPhong: e.target.value }))
                }
              >
                <option value="">Tất cả loại phòng</option>
                {roomTypes.map((t) => (
                  <option key={t} value={t}>Phòng {t}</option>
                ))}
              </select>
            </div>
            <div className="form-group">
              <label>Trạng thái phiếu</label>
              <select
                value={scheduleFilter.trangThai}
                onChange={(e) =>
                  setScheduleFilter((prev) => ({ ...prev, trangThai: e.target.value }))
                }
              >
                <option value="">Tất cả trạng thái</option>
                {TRANG_THAI_OPTIONS.map((st) => (
                  <option key={st} value={st}>{st}</option>
                ))}
              </select>
            </div>
          </div>

          <div className="btn-group" style={{ marginBottom: 14 }}>
            <button
              type="button"
              className={`btn btn-sm ${scheduleFilter.ngayHat === todayStr() ? 'btn-primary' : 'btn-outline'}`}
              onClick={() =>
                setScheduleFilter((prev) => ({ ...prev, ngayHat: todayStr() }))
              }
            >
              Hôm nay
            </button>
            <button
              type="button"
              className={`btn btn-sm ${scheduleFilter.ngayHat === tomorrowStr() ? 'btn-primary' : 'btn-outline'}`}
              onClick={() =>
                setScheduleFilter((prev) => ({ ...prev, ngayHat: tomorrowStr() }))
              }
            >
              Ngày mai
            </button>
            <button
              type="button"
              className={`btn btn-sm ${scheduleFilter.ngayHat === '' ? 'btn-primary' : 'btn-outline'}`}
              onClick={() => setScheduleFilter((prev) => ({ ...prev, ngayHat: '' }))}
            >
              Tất cả các ngày
            </button>
          </div>

          <AlertBox type={scheduleAlert?.type}>{scheduleAlert?.text}</AlertBox>

          {loadingSchedule && schedule.length === 0 ? (
            <div className="text-muted" style={{ padding: '24px 0', textAlign: 'center' }}>
              Đang tải lịch đặt phòng...
            </div>
          ) : schedule.length === 0 ? (
            <div className="text-muted" style={{ padding: '24px 0', textAlign: 'center' }}>
              Không có phiếu đặt phòng nào phù hợp với bộ lọc.
            </div>
          ) : (
            <div className="table-wrap">
              <table>
                <thead>
                  <tr>
                    <th>⏰ Khung giờ</th>
                    <th>Ngày hát</th>
                    <th>Phòng</th>
                    <th>Khách hàng</th>
                    <th>Số người</th>
                    <th>Tiền cọc</th>
                    <th>Kênh đặt</th>
                    <th>Người xác nhận</th>
                    <th>Trạng thái</th>
                    <th>Thao tác</th>
                  </tr>
                </thead>
                <tbody>
                  {schedule.map((p) => (
                    <tr key={p.maPhieuDat}>
                      <td className="fw-bold">{fmtGio(p.gioBatDau)} - {fmtGio(p.gioKetThuc)}</td>
                      <td>{p.ngayHat}</td>
                      <td>
                        <div className="fw-bold">{p.maPhong}</div>
                        <div className="text-muted" style={{ fontSize: 13 }}>{p.tenPhong}</div>
                      </td>
                      <td>
                        <div className="fw-bold">{p.tenKhachHang}</div>
                        <div className="text-muted" style={{ fontSize: 13 }}>{p.soDienThoai}</div>
                        <div className="text-muted" style={{ fontSize: 13 }}>{p.maPhieuDat}</div>
                      </td>
                      <td className="text-right">{p.soNguoi}</td>
                      <td className="text-right">{fmtMoney(p.tienCoc)}</td>
                      <td>{p.kenhDat}</td>
                      <td>{p.maNhanVienXacNhan || '—'}</td>
                      <td><span className={badgeTrangThai(p.trangThai)}>{p.trangThai}</span></td>
                      <td>
                        <button
                          type="button"
                          className="btn btn-outline btn-sm"
                          disabled={!cancelable(p)}
                          onClick={() => openCancel(p)}
                        >
                          Hủy phiếu
                        </button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>
      )}

      {cancelTarget && (
        <div className="modal-backdrop">
          <div className="modal">
            <div className="modal-header">
              <div className="card-title">Hủy phiếu {cancelTarget.maPhieuDat}</div>
              <button type="button" className="btn btn-outline btn-sm" onClick={closeCancel}>
                ✕
              </button>
            </div>
            <div className="modal-body">
              <div className="detail-kv">
                <span className="text-muted">Phòng</span>
                <strong>{cancelTarget.maPhong} — {cancelTarget.tenPhong}</strong>
              </div>
              <div className="detail-kv">
                <span className="text-muted">Khung giờ</span>
                <strong>
                  {cancelTarget.ngayHat} ({fmtGio(cancelTarget.gioBatDau)} - {fmtGio(cancelTarget.gioKetThuc)})
                </strong>
              </div>
              <div className="detail-kv">
                <span className="text-muted">Khách hàng</span>
                <strong>{cancelTarget.tenKhachHang} • {cancelTarget.soDienThoai}</strong>
              </div>
              <div className="form-group" style={{ marginTop: 12 }}>
                <label>Lý do hủy phiếu</label>
                <input
                  type="text"
                  placeholder="VD: Khách gọi báo bận, đổi giờ..."
                  value={cancelLyDo}
                  onChange={(e) => setCancelLyDo(e.target.value)}
                />
              </div>
              <p className="text-muted" style={{ fontSize: 13.5 }}>
                Phiếu sẽ chuyển sang trạng thái Đã hủy, khung giờ được giải phóng ngay và khách sẽ nhận thông báo.
              </p>
            </div>
            <div className="modal-footer">
              <button type="button" className="btn btn-outline" onClick={closeCancel} disabled={cancelling}>
                Giữ lại
              </button>
              <button
                type="button"
                className="btn btn-primary"
                onClick={handleCancelConfirm}
                disabled={cancelling}
              >
                {cancelling ? 'Đang hủy...' : 'Xác nhận hủy phiếu'}
              </button>
            </div>
          </div>
        </div>
      )}
    </InternalLayout>
  )
}
