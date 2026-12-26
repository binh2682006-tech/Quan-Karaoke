import { useCallback, useEffect, useMemo, useState } from 'react'
import { Link, useSearchParams } from 'react-router-dom'
import InternalLayout from '../../components/layout/InternalLayout.jsx'
import Time24Select from '../../components/booking/Time24Select.jsx'
import { useAuth } from '../../context/AuthContext'
import { laySoDoPhong, capNhatTrangThaiPhong } from '../../api/soDoPhongApi.js'
import {
  khoangNhanPhong,
  fmtNgayGio,
  phanGiaiGioTrongKhoang,
  mocGanNhat,
  SAI_SO_TUONG_LAI_PHUT,
  gioCongPhut,
  buildNewOrderUrl,
} from '../../utils/khungGio.js'

function fmtMoney(value) {
  return `${Math.round(Number(value || 0)).toLocaleString('vi-VN')} đ`
}

function fmtGiaGio(value) {
  return `${Math.round(Number(value || 0) / 1000)}k/h`
}

function fmtGio(t) {
  return t ? String(t).slice(0, 5) : '--:--'
}

function soPhutQuaGio(phien) {
  if (!phien?.gioRaDuKien) return 0
  const [eh, em] = String(phien.gioRaDuKien).slice(0, 5).split(':').map(Number)
  if (Number.isNaN(eh) || Number.isNaN(em)) return 0
  const baseDate = phien.ngayVao || new Date().toISOString().slice(0, 10)
  const end = new Date(`${baseDate}T${String(eh).padStart(2, '0')}:${String(em).padStart(2, '0')}:00`)
  if (phien.gioVao) {
    const [sh, sm] = String(phien.gioVao).slice(0, 5).split(':').map(Number)
    if (!Number.isNaN(sh) && !Number.isNaN(sm) && (eh * 60 + em) <= (sh * 60 + sm)) {
      end.setDate(end.getDate() + 1)
    }
  }
  return Math.floor((Date.now() - end.getTime()) / 60000)
}

function nowHhMm() {
  const d = new Date()
  return `${String(d.getHours()).padStart(2, '0')}:${String(d.getMinutes()).padStart(2, '0')}`
}

function todayYmd() {
  const d = new Date()
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
}

function dotClass(st) {
  if (st === 'Trống') return 'dot-trong'
  if (st === 'Đang hát') return 'dot-dang-hat'
  if (st === 'Đang dọn') return 'dot-dang-don'
  return 'dot-bao-tri'
}

function StatusBadge({ status }) {
  if (status === 'Trống') return <span className="badge badge-success">Trống</span>
  if (status === 'Đang hát') return <span className="badge badge-singing">Đang hát</span>
  if (status === 'Đang dọn') return <span className="badge badge-warning">Đang dọn</span>
  return <span className="badge badge-info">Bảo trì</span>
}

export default function RoomMapPage() {
  const { user, loading } = useAuth()
  const isManager = user?.role === 'QUAN_LY'
  const [searchParams] = useSearchParams()
  const roomFromQuery = searchParams.get('room') || ''

  const [soDo, setSoDo] = useState(null)
  const [loadingData, setLoadingData] = useState(true)
  const [alert, setAlert] = useState(null)
  const [selectedRoomId, setSelectedRoomId] = useState(null)
  const [filterType, setFilterType] = useState('')
  const [filterStatus, setFilterStatus] = useState('')

  const [modalRoom, setModalRoom] = useState(null)
  const [modalForm, setModalForm] = useState({
    trangThaiMoi: 'Trống',
    maPhieuDat: '',
    tenKhach: '',
    gioVao: '19:00',
  })
  const [modalAlert, setModalAlert] = useState(null)
  const [saving, setSaving] = useState(false)
  const [cleaning, setCleaning] = useState(false)

  const loadSoDo = useCallback(async () => {
    setLoadingData(true)
    try {
      const data = await laySoDoPhong()
      setSoDo(data)
      const list = data?.danhSachPhong || []
      setSelectedRoomId((prev) => {
        if (prev && list.some((r) => r.maPhong === prev)) return prev
        if (roomFromQuery && list.some((r) => r.maPhong === roomFromQuery)) return roomFromQuery
        return (list.find((r) => r.trangThai === 'Đang hát') || list[0])?.maPhong || null
      })
    } catch (err) {
      setAlert({
        type: 'danger',
        text: err?.response?.data?.message || 'Không tải được sơ đồ phòng. Vui lòng thử lại.',
      })
    } finally {
      setLoadingData(false)
    }
  }, [roomFromQuery])

  useEffect(() => {
    if (user && (user.role === 'NHAN_VIEN' || user.role === 'QUAN_LY')) {
      loadSoDo()
    }
  }, [user, loadSoDo])

  const roomTypes = useMemo(() => {
    const set = new Set()
    for (const r of soDo?.danhSachPhong || []) {
      if (r.tenLoaiPhong) set.add(r.tenLoaiPhong)
    }
    return [...set]
  }, [soDo])

  const filteredRooms = useMemo(() => {
    const list = soDo?.danhSachPhong || []
    return list.filter(
      (r) =>
        (!filterType || r.tenLoaiPhong === filterType) &&
        (!filterStatus || r.trangThai === filterStatus),
    )
  }, [soDo, filterType, filterStatus])

  const activeRoom = useMemo(() => {
    if (filteredRooms.length === 0) return null
    return filteredRooms.find((r) => r.maPhong === selectedRoomId) || filteredRooms[0]
  }, [filteredRooms, selectedRoomId])

  function selectRoom(maPhong) {
    setSelectedRoomId(maPhong)
  }

  function openStatusModal(room) {
    if (isManager || !room) return
    setModalRoom(room)
    setModalAlert(null)
    setModalForm({
      trangThaiMoi: room.trangThai,
      maPhieuDat: '',
      tenKhach: '',
      gioVao: nowHhMm(),
    })
  }

  function closeModal() {
    setModalRoom(null)
    setModalAlert(null)
  }

  function confirmedBookingsOfModal() {
    if (!modalRoom) return []
    return (modalRoom.lichDatSapToi || []).filter((b) => b.trangThai === 'Đã xác nhận')
  }

  function handlePickBooking(maPhieuDat) {
    if (!maPhieuDat) {
      setModalForm((prev) => ({ ...prev, maPhieuDat: '', tenKhach: '', gioVao: '19:00' }))
      return
    }
    const booking = confirmedBookingsOfModal().find((b) => b.maPhieuDat === maPhieuDat)
    setModalForm((prev) => ({
      ...prev,
      maPhieuDat,
      tenKhach: booking?.tenKhach || '',
      gioVao: nowHhMm(),
    }))
  }

  async function handleSaveStatus() {
    if (isManager || !modalRoom) return
    const current = modalRoom.trangThai
    const next = modalForm.trangThaiMoi
    setModalAlert(null)

    // Kiểm tra nhanh trên giao diện (backend vẫn kiểm tra lại và trả lỗi chuẩn)
    if (current === 'Đang hát' && next !== 'Đang hát') {
      setModalAlert({
        type: 'danger',
        text: `Phòng ${modalRoom.maPhong} đang có khách và chưa thanh toán. Vui lòng hoàn tất thanh toán trước khi chuyển trạng thái.`,
      })
      return
    }
    if (current === 'Bảo trì' && next === 'Đang hát') {
      setModalAlert({
        type: 'warning',
        text: 'Phòng đang Bảo trì cần chuyển về Trống sau khi hoàn tất kiểm tra trước khi nhận khách.',
      })
      return
    }
    const isCheckin = next === 'Đang hát' && current !== 'Đang hát'
    if (isCheckin) {
      if (!modalForm.maPhieuDat && !modalForm.tenKhach.trim()) {
        setModalAlert({ type: 'danger', text: 'Vui lòng nhập tên khách vào hát hoặc chọn phiếu đặt trước.' })
        return
      }
      if (!modalForm.gioVao) {
        setModalAlert({ type: 'danger', text: 'Vui lòng nhập giờ bắt đầu hát.' })
        return
      }
      if (modalForm.maPhieuDat) {
        const booking = confirmedBookingsOfModal().find((b) => b.maPhieuDat === modalForm.maPhieuDat)
        const window = booking ? khoangNhanPhong(booking.ngayHat, booking.gioBatDau, booking.gioKetThuc) : null
        if (window) {
          const newOrderAction = (
            <Link
              className="btn btn-outline btn-sm"
              style={{ marginLeft: 8 }}
              to={buildNewOrderUrl({
                maPhong: modalRoom.maPhong,
                ngayHat: todayYmd(),
                gioBatDau: nowHhMm(),
                gioKetThuc: gioCongPhut(nowHhMm(), 120),
              })}
            >
              Tạo đơn mới
            </Link>
          )
          const mocVao = phanGiaiGioTrongKhoang(modalForm.gioVao, window.somNhat, window.muonNhat)
          if (!mocVao) {
            const ganNhat = mocGanNhat(modalForm.gioVao, window.somNhat, window.muonNhat)
            if (ganNhat && ganNhat < window.somNhat) {
              setModalAlert({
                type: 'danger',
                text: `Chỉ được nhận phòng sớm tối đa 60 phút (từ ${fmtNgayGio(window.somNhat)}). Nếu khách muốn bắt đầu sớm hơn, hãy tạo đơn mới.`,
                action: newOrderAction,
              })
            } else {
              setModalAlert({
                type: 'danger',
                text: `Đã quá giờ nhận phòng của phiếu (kết thúc ${fmtNgayGio(window.muonNhat)}). Vui lòng tạo đơn mới.`,
                action: newOrderAction,
              })
            }
            return
          }
          const bayGio = new Date()
          bayGio.setSeconds(0, 0)
          if (mocVao.getTime() > bayGio.getTime() + SAI_SO_TUONG_LAI_PHUT * 60000) {
            setModalAlert({
              type: 'danger',
              text: 'Giờ bắt đầu hát không được ở tương lai. Vui lòng chọn giờ hiện tại hoặc trong khung cho phép.',
            })
            return
          }
        }
      }
    }

    const payload = isCheckin
      ? {
          trangThaiMoi: next,
          maPhieuDat: modalForm.maPhieuDat || null,
          tenKhach: modalForm.maPhieuDat ? null : modalForm.tenKhach.trim(),
          gioVao: modalForm.gioVao,
        }
      : { trangThaiMoi: next }

    setSaving(true)
    try {
      await capNhatTrangThaiPhong(modalRoom.maPhong, payload)
      closeModal()
      await loadSoDo()
      setAlert({
        type: 'success',
        text: `Đã cập nhật phòng ${modalRoom.maPhong} sang trạng thái ${next}.`,
      })
    } catch (err) {
      setModalAlert({
        type: 'danger',
        text: err?.response?.data?.message || 'Không cập nhật được trạng thái phòng.',
      })
    } finally {
      setSaving(false)
    }
  }

  async function handleFinishCleaning(room) {
    if (isManager || !room) return
    setAlert(null)
    setCleaning(true)
    try {
      await capNhatTrangThaiPhong(room.maPhong, { trangThaiMoi: 'Trống' })
      await loadSoDo()
      setAlert({
        type: 'success',
        text: `Phòng ${room.maPhong} đã dọn xong và chuyển về Trống.`,
      })
    } catch (err) {
      setAlert({
        type: 'danger',
        text: err?.response?.data?.message || 'Không cập nhật được trạng thái phòng.',
      })
    } finally {
      setCleaning(false)
    }
  }

  const isCheckinMode =
    modalRoom && modalForm.trangThaiMoi === 'Đang hát' && modalRoom.trangThai !== 'Đang hát'

  const modalBooking = useMemo(() => {
    if (!modalRoom || !modalForm.maPhieuDat) return null
    return confirmedBookingsOfModal().find((b) => b.maPhieuDat === modalForm.maPhieuDat) || null
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [modalRoom, modalForm.maPhieuDat])

  const modalWindow = useMemo(
    () => (modalBooking ? khoangNhanPhong(modalBooking.ngayHat, modalBooking.gioBatDau, modalBooking.gioKetThuc) : null),
    [modalBooking],
  )

  const subtitle = isManager
    ? 'Chế độ Giám sát dành cho Quản lý — Theo dõi trực tiếp tình trạng 10 phòng hát (Chỉ xem)'
    : 'Theo dõi 10 phòng trực tiếp dạng lưới, nhận khách và cập nhật trạng thái phòng'

  return (
    <InternalLayout title="Sơ đồ phòng hát" subtitle={subtitle} allowedRoles={['NHAN_VIEN', 'QUAN_LY']}>
      <div
        className="grid-4"
        style={{ marginBottom: 24 }}
      >
        <div className="kpi-card">
          <div className="kpi-label">Phòng Trống</div>
          <div className="kpi-value" style={{ color: 'var(--success-text)' }}>{soDo?.soTrong ?? '–'}</div>
          <div className="kpi-meta">Sẵn sàng phục vụ</div>
        </div>
        <div className="kpi-card">
          <div className="kpi-label">Đang hát</div>
          <div className="kpi-value" style={{ color: 'var(--singing-text)' }}>{soDo?.soDangHat ?? '–'}</div>
          <div className="kpi-meta">Đang có khách</div>
        </div>
        <div className="kpi-card">
          <div className="kpi-label">Đang dọn</div>
          <div className="kpi-value" style={{ color: 'var(--warning-text)' }}>{soDo?.soDangDon ?? '–'}</div>
          <div className="kpi-meta">Đang vệ sinh phòng</div>
        </div>
        <div className="kpi-card">
          <div className="kpi-label">Bảo trì</div>
          <div className="kpi-value" style={{ color: 'var(--info-text)' }}>{soDo?.soBaoTri ?? '–'}</div>
          <div className="kpi-meta">Tạm ngưng nhận khách</div>
        </div>
      </div>

      {alert && (
        <div className={`alert alert-${alert.type}`}>
          <div>{alert.text}</div>
        </div>
      )}

      {isManager && (
        <div className="alert alert-info">
          <div>
            <strong>Chế độ Giám sát (Chỉ xem):</strong> Tài khoản Quản lý chỉ theo dõi tình trạng vận hành
            phòng. Các thao tác nhận khách, cập nhật trạng thái, gọi dịch vụ và thanh toán do Nhân viên thực hiện.
          </div>
        </div>
      )}

      <div className="room-workspace">
        <div className="card" style={{ marginBottom: 0 }}>
          <div className="card-header">
            <div>
              <div className="card-title">Danh sách phòng theo lưới</div>
              <div className="card-subtitle">Chọn vào một ô phòng bất kỳ để xem thông tin chi tiết</div>
            </div>
            <div className="btn-group">
              <select value={filterType} onChange={(e) => setFilterType(e.target.value)}>
                <option value="">Tất cả loại phòng</option>
                {roomTypes.map((t) => (
                  <option key={t} value={t}>Phòng {t}</option>
                ))}
              </select>
              <select value={filterStatus} onChange={(e) => setFilterStatus(e.target.value)}>
                <option value="">Tất cả trạng thái</option>
                <option value="Trống">Trống</option>
                <option value="Đang hát">Đang hát</option>
                <option value="Đang dọn">Đang dọn</option>
                <option value="Bảo trì">Bảo trì</option>
              </select>
              <button type="button" className="btn btn-outline btn-sm" onClick={loadSoDo} disabled={loadingData}>
                {loadingData ? 'Đang tải...' : '⟳ Làm mới'}
              </button>
            </div>
          </div>

          <div className="legend-bar">
            <span className="legend-item"><span className="status-dot dot-trong"></span> Trống</span>
            <span className="legend-item"><span className="status-dot dot-dang-hat"></span> Đang hát</span>
            <span className="legend-item"><span className="status-dot dot-dang-don"></span> Đang dọn</span>
            <span className="legend-item"><span className="status-dot dot-bao-tri"></span> Bảo trì</span>
          </div>

          {loadingData && !soDo ? (
            <div className="text-muted" style={{ padding: '24px 0', textAlign: 'center' }}>
              Đang tải sơ đồ phòng...
            </div>
          ) : filteredRooms.length === 0 ? (
            <div className="text-muted" style={{ gridColumn: '1/-1', padding: '24px 0', textAlign: 'center' }}>
              Không có phòng nào phù hợp với bộ lọc hiện tại.
            </div>
          ) : (
            <div className="room-tile-grid">
              {filteredRooms.map((r) => (
                <button
                  key={r.maPhong}
                  type="button"
                  className={`room-tile ${activeRoom?.maPhong === r.maPhong ? 'selected' : ''}`}
                  onClick={() => selectRoom(r.maPhong)}
                >
                  <div className="room-tile-top">
                    <span className="room-tile-code">{r.maPhong}</span>
                    <span className={`status-dot ${dotClass(r.trangThai)}`} title={r.trangThai}></span>
                  </div>
                  <div className="room-tile-name">{r.tenPhong}</div>
                  <div><StatusBadge status={r.trangThai} /></div>
                  <div className="room-tile-meta">
                    <span>{r.tenLoaiPhong} • {r.sucChua} ng</span>
                    <span>{fmtGiaGio(r.giaTheoGio)}</span>
                  </div>
                </button>
              ))}
            </div>
          )}
        </div>

        <div className="card room-detail-panel" style={{ marginBottom: 0 }}>
          <div className="card-header">
            <div>
              <div className="card-title">
                {activeRoom ? `${activeRoom.maPhong} — ${activeRoom.tenPhong}` : 'Chi tiết phòng'}
              </div>
              <div className="card-subtitle">
                {activeRoom
                  ? `Cập nhật lúc ${activeRoom.capNhatLuc ? String(activeRoom.capNhatLuc).replace('T', ' ').slice(0, 16) : '--'}`
                  : 'Chọn một ô phòng bên trái để xem thông tin'}
              </div>
            </div>
            {activeRoom && (
              <div><StatusBadge status={activeRoom.trangThai} /></div>
            )}
          </div>

          {!activeRoom ? (
            <div className="text-muted" style={{ padding: '18px 0' }}>Chưa chọn phòng nào.</div>
          ) : (
            <>
              <div style={{ marginBottom: 16 }}>
                <div className="detail-kv">
                  <span className="text-muted">Loại phòng</span>
                  <strong>{activeRoom.tenLoaiPhong}</strong>
                </div>
                <div className="detail-kv">
                  <span className="text-muted">Sức chứa tối đa</span>
                  <strong>{activeRoom.sucChua} người</strong>
                </div>
                <div className="detail-kv">
                  <span className="text-muted">Đơn giá giờ hát</span>
                  <strong>{fmtMoney(activeRoom.giaTheoGio)} / giờ</strong>
                </div>
              </div>

              {activeRoom.phienHienTai && (
                <div
                  style={{
                    background: 'var(--bg-input)',
                    border: '1px solid var(--border-strong)',
                    borderRadius: 10,
                    padding: '14px 16px',
                    marginBottom: 16,
                  }}
                >
                  <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 8, gap: 8 }}>
                    <div style={{ fontWeight: 700, color: '#fff' }}>Phiên hát hiện tại</div>
                    {soPhutQuaGio(activeRoom.phienHienTai) >= 30 && (
                      <span className="badge badge-danger">Quá giờ +{soPhutQuaGio(activeRoom.phienHienTai)}p</span>
                    )}
                  </div>
                  <div className="detail-kv">
                    <span className="text-muted">Mã phiên phòng</span>
                    <code>{activeRoom.phienHienTai.maPhienCode}</code>
                  </div>
                  <div className="detail-kv">
                    <span className="text-muted">Khách hàng</span>
                    <strong>{activeRoom.phienHienTai.tenKhach}</strong>
                  </div>
                  <div className="detail-kv">
                    <span className="text-muted">Hạng thành viên</span>
                    <strong>{activeRoom.phienHienTai.hangThanhVien || 'Thường'}</strong>
                  </div>
                  <div className="detail-kv">
                    <span className="text-muted">Giờ bắt đầu</span>
                    <strong>{fmtGio(activeRoom.phienHienTai.gioVao)}</strong>
                  </div>
                  {activeRoom.phienHienTai.gioRaDuKien && (
                    <div className="detail-kv">
                      <span className="text-muted">Giờ ra dự kiến</span>
                      <strong>{fmtGio(activeRoom.phienHienTai.gioRaDuKien)}</strong>
                    </div>
                  )}
                  {activeRoom.phienHienTai.gioRaToiDa && (
                    <div className="detail-kv">
                      <span className="text-muted">Giờ ra tối đa</span>
                      <strong>{fmtGio(activeRoom.phienHienTai.gioRaToiDa)}</strong>
                    </div>
                  )}
                  {activeRoom.phienHienTai.maPhieuDat && (
                    <div className="detail-kv">
                      <span className="text-muted">Phiếu đặt trước</span>
                      <strong>{activeRoom.phienHienTai.maPhieuDat}</strong>
                    </div>
                  )}
                  <div className="detail-kv">
                    <span className="text-muted">Tiền đặt cọc</span>
                    <strong>{fmtMoney(activeRoom.phienHienTai.tienCoc)}</strong>
                  </div>
                </div>
              )}

              {(activeRoom.lichDatSapToi || []).length > 0 && (
                <div
                  style={{
                    background: 'var(--bg-input)',
                    border: '1px solid var(--border)',
                    borderRadius: 10,
                    padding: '14px 16px',
                    marginBottom: 16,
                  }}
                >
                  <div style={{ fontWeight: 700, color: '#fff', marginBottom: 6 }}>
                    Lịch đặt sắp tới ({activeRoom.lichDatSapToi.length})
                  </div>
                  {activeRoom.lichDatSapToi.map((b) => (
                    <div key={b.maPhieuDat} className="meta-sub" style={{ color: 'var(--text-muted)', fontSize: 13.5 }}>
                      • {b.maPhieuDat} — {b.tenKhach} — {b.ngayHat} ({fmtGio(b.gioBatDau)} - {fmtGio(b.gioKetThuc)}) — {b.trangThai}
                    </div>
                  ))}
                </div>
              )}

              {isManager ? (
                <div className="alert alert-info" style={{ marginBottom: 0 }}>
                                  <div>
                    <strong>Chế độ Giám sát (Chỉ xem):</strong> Tài khoản Quản lý không thực hiện thao tác trên
                    sơ đồ phòng.
                  </div>
                </div>
              ) : (
                <div className="btn-group">
                  {activeRoom.trangThai === 'Đang dọn' && (
                    <button
                      type="button"
                      className="btn btn-success"
                      style={{ flex: '1 1 100%' }}
                      disabled={cleaning}
                      onClick={() => handleFinishCleaning(activeRoom)}
                    >
                      {cleaning ? 'Đang cập nhật...' : 'Đã dọn xong → Trống'}
                    </button>
                  )}
                  <button
                    type="button"
                    className="btn btn-secondary"
                    style={{ flex: 1 }}
                    onClick={() => openStatusModal(activeRoom)}
                  >
                    Cập nhật trạng thái
                  </button>
                  {activeRoom.trangThai === 'Đang hát' && (
                    <>
                      <Link to={`/goi-dich-vu?room=${activeRoom.maPhong}`} className="btn btn-primary" style={{ flex: 1 }}>
Gọi dịch vụ
                      </Link>
                      <Link to={`/thanh-toan?room=${activeRoom.maPhong}`} className="btn btn-primary" style={{ flex: 1 }}>
Thanh toán
                      </Link>
                    </>
                  )}
                </div>
              )}
            </>
          )}
        </div>
      </div>

      {modalRoom && (
        <div className="modal-backdrop">
          <div className="modal">
            <div className="modal-header">
              <div className="card-title">
                Cập nhật trạng thái: {modalRoom.maPhong} ({modalRoom.tenPhong})
              </div>
              <button type="button" className="btn btn-outline btn-sm" onClick={closeModal}>✕</button>
            </div>
            <div className="modal-body">
              {modalAlert && (
                <div className={`alert alert-${modalAlert.type}`}>
                  <div>
                    {modalAlert.text}
                    {modalAlert.action}
                  </div>
                </div>
              )}

              <div className="form-group">
                <label>Trạng thái hiện tại</label>
                <input type="text" value={modalRoom.trangThai} disabled />
              </div>
              <div className="form-group">
                <label>Chọn trạng thái mới <span className="req">*</span></label>
                <select
                  value={modalForm.trangThaiMoi}
                  onChange={(e) => setModalForm((prev) => ({ ...prev, trangThaiMoi: e.target.value }))}
                >
                  <option value="Trống">Trống</option>
                  <option value="Đang hát">Đang hát</option>
                  <option value="Đang dọn">Đang dọn</option>
                  <option value="Bảo trì">Bảo trì</option>
                </select>
              </div>

              {isCheckinMode && (
                <div style={{ borderTop: '1px solid var(--border)', paddingTop: 14, marginTop: 8 }}>
                  <div className="form-group">
                    <label>Nhận phòng từ lịch đặt trước (nếu có)</label>
                    <select value={modalForm.maPhieuDat} onChange={(e) => handlePickBooking(e.target.value)}>
                      <option value="">-- Khách vãng lai --</option>
                      {confirmedBookingsOfModal().map((b) => (
                        <option key={b.maPhieuDat} value={b.maPhieuDat}>
                          {b.maPhieuDat} - {b.tenKhach} ({fmtGio(b.gioBatDau)} - {fmtGio(b.gioKetThuc)}, cọc {fmtMoney(b.tienCoc)})
                        </option>
                      ))}
                    </select>
                    {modalWindow ? (
                      <div className="text-muted" style={{ fontSize: 12.5, marginTop: 6 }}>
                        Được nhận phòng từ {fmtNgayGio(modalWindow.somNhat)} đến {fmtNgayGio(modalWindow.muonNhat)} (sớm tối đa 60 phút).
                      </div>
                    ) : (
                      <div className="text-muted" style={{ fontSize: 12.5, marginTop: 6 }}>
                        Khách vãng lai: dự kiến 2 giờ, được trả phòng muộn tối đa 60 phút.
                      </div>
                    )}
                  </div>
                  <div className="form-grid">
                    <div className="form-group">
                      <label>Tên khách vào hát <span className="req">*</span></label>
                      <input
                        type="text"
                        placeholder="Nhập tên khách hàng"
                        value={modalForm.tenKhach}
                        disabled={!!modalForm.maPhieuDat}
                        onChange={(e) => setModalForm((prev) => ({ ...prev, tenKhach: e.target.value }))}
                      />
                    </div>
                    <div className="form-group">
                      <label>Giờ bắt đầu hát (24h) <span className="req">*</span></label>
                      <Time24Select
                        ariaLabel="Giờ bắt đầu hát"
                        value={modalForm.gioVao}
                        onChange={(value) => setModalForm((prev) => ({ ...prev, gioVao: value }))}
                      />
                    </div>
                  </div>
                </div>
              )}
            </div>
            <div className="modal-footer">
              <button type="button" className="btn btn-outline" onClick={closeModal}>Hủy</button>
              <button type="button" className="btn btn-primary" onClick={handleSaveStatus} disabled={saving}>
                {saving ? 'Đang lưu...' : 'Lưu thay đổi'}
              </button>
            </div>
          </div>
        </div>
      )}
    </InternalLayout>
  )
}
