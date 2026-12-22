import { useCallback, useEffect, useMemo, useState } from 'react'
import { useSearchParams } from 'react-router-dom'
import InternalLayout from '../../components/layout/InternalLayout.jsx'
import {
  layTongQuanGoiDichVu,
  kiemTraTonKho,
  lapPhieuGoiDichVu,
  xacNhanDonGoiDichVu,
  tuChoiDonGoiDichVu,
} from '../../api/staffServiceApi.js'

function fmtMoney(value) {
  return `${Math.round(Number(value || 0)).toLocaleString('vi-VN')} đ`
}

function fmtGio(t) {
  return t ? String(t).slice(0, 5) : '--:--'
}

function fmtDateTime(value) {
  if (!value) return '—'
  return String(value).replace('T', ' ').slice(0, 16)
}

function orderBadge(st) {
  if (st === 'Chờ xác nhận') return 'badge-warning'
  if (st === 'Đã giao') return 'badge-success'
  if (st === 'Đã thanh toán') return 'badge-purple'
  if (st === 'Đã hủy') return 'badge-danger'
  return 'badge-info'
}

function itemsSummary(items) {
  return (items || []).map((it) => `${it.tenDichVu} ×${it.soLuong}`).join(', ') || '—'
}

export default function StaffServiceOrderPage() {
  const [searchParams] = useSearchParams()
  const roomFromQuery = searchParams.get('room') || ''

  const [overview, setOverview] = useState(null)
  const [loading, setLoading] = useState(true)
  const [alert, setAlert] = useState(null)

  const [groupFilter, setGroupFilter] = useState('')
  const [selectedRoom, setSelectedRoom] = useState('')
  const [cart, setCart] = useState({})
  const [checkResult, setCheckResult] = useState(null)
  const [checking, setChecking] = useState(false)
  const [submitting, setSubmitting] = useState(false)
  const [actingMa, setActingMa] = useState(null)

  const [rejectTarget, setRejectTarget] = useState(null)
  const [rejectLyDo, setRejectLyDo] = useState('')
  const [rejecting, setRejecting] = useState(false)

  const [historyRoomFilter, setHistoryRoomFilter] = useState('')

  const loadData = useCallback(async (silent = false) => {
    if (!silent) setLoading(true)
    try {
      const data = await layTongQuanGoiDichVu()
      setOverview(data)
      const rooms = data?.phongDangHat || []
      setSelectedRoom((prev) => {
        if (prev && rooms.some((r) => r.maPhong === prev)) return prev
        if (roomFromQuery && rooms.some((r) => r.maPhong === roomFromQuery)) return roomFromQuery
        return rooms[0]?.maPhong || ''
      })
    } catch (err) {
      if (!silent) {
        setAlert({
          type: 'danger',
          text: err?.response?.data?.message || 'Không tải được dữ liệu gọi dịch vụ. Vui lòng thử lại.',
        })
      }
    } finally {
      if (!silent) setLoading(false)
    }
  }, [roomFromQuery])

  useEffect(() => {
    loadData()
    const timer = setInterval(() => loadData(true), 4000)
    const onRealtime = () => loadData(true)
    window.addEventListener('realtime:refresh', onRealtime)
    return () => {
      clearInterval(timer)
      window.removeEventListener('realtime:refresh', onRealtime)
    }
  }, [loadData])

  const thucDon = overview?.thucDon || []
  const donChoXacNhan = overview?.donChoXacNhan || []
  const phongDangHat = overview?.phongDangHat || []
  const lichSu = overview?.lichSuPhieuGoi || []
  const nguongTonThap = overview?.nguongTonThap ?? 5

  const groups = useMemo(() => {
    const map = new Map()
    for (const m of thucDon) {
      if (m.maNhomDV && !map.has(m.maNhomDV)) {
        map.set(m.maNhomDV, m.tenNhomDV || m.maNhomDV)
      }
    }
    return [...map.entries()].map(([ma, ten]) => ({ ma, ten }))
  }, [thucDon])

  const filteredMenu = useMemo(
    () => thucDon.filter((m) => !groupFilter || m.maNhomDV === groupFilter),
    [thucDon, groupFilter],
  )

  const activeRoom = useMemo(
    () => phongDangHat.find((r) => r.maPhong === selectedRoom) || null,
    [phongDangHat, selectedRoom],
  )

  const cartLines = useMemo(
    () =>
      Object.entries(cart)
        .filter(([, qty]) => qty > 0)
        .map(([maDichVu, soLuong]) => {
          const mon = thucDon.find((m) => m.maDichVu === maDichVu)
          const donGia = Number(mon?.donGiaBan || 0)
          return {
            maDichVu,
            tenDichVu: mon?.tenDichVu || maDichVu,
            soLuong,
            donGia,
            thanhTien: donGia * soLuong,
          }
        }),
    [cart, thucDon],
  )

  const tongTien = useMemo(
    () => cartLines.reduce((sum, line) => sum + line.thanhTien, 0),
    [cartLines],
  )

  const checkLineByMa = useMemo(() => {
    const map = new Map()
    for (const line of checkResult?.chiTiet || []) {
      map.set(line.maDichVu, line)
    }
    return map
  }, [checkResult])

  const historyRooms = useMemo(() => {
    const set = new Set()
    for (const o of lichSu) {
      if (o.maPhong) set.add(o.maPhong)
    }
    return [...set]
  }, [lichSu])

  const filteredHistory = useMemo(
    () => lichSu.filter((o) => !historyRoomFilter || o.maPhong === historyRoomFilter),
    [lichSu, historyRoomFilter],
  )

  function updateQty(maDichVu, nextQty) {
    setCheckResult(null)
    setCart((prev) => {
      const value = Number(nextQty)
      if (!value || value <= 0) {
        const copy = { ...prev }
        delete copy[maDichVu]
        return copy
      }
      return { ...prev, [maDichVu]: Math.floor(value) }
    })
  }

  function addToCart(mon) {
    if (!mon || mon.trangThai !== 'Đang bán' || Number(mon.soLuongTon) <= 0) return
    setCheckResult(null)
    setCart((prev) => ({ ...prev, [mon.maDichVu]: (prev[mon.maDichVu] || 0) + 1 }))
  }

  function selectRoom(maPhong) {
    setSelectedRoom(maPhong)
    setCheckResult(null)
  }

  function buildPayload() {
    return {
      maPhong: selectedRoom,
      items: cartLines.map((line) => ({ maDichVu: line.maDichVu, soLuong: line.soLuong })),
    }
  }

  async function handleCheckStock() {
    if (!selectedRoom || cartLines.length === 0) return
    setChecking(true)
    setAlert(null)
    try {
      const res = await kiemTraTonKho(buildPayload())
      setCheckResult(res)
      if (res.hopLe) {
        setAlert({
          type: 'success',
          text: `Tồn kho đủ cho toàn bộ ${cartLines.length} món trong giỏ của phòng ${selectedRoom}.`,
        })
      } else {
        setAlert({
          type: 'danger',
          text: `Không đủ tồn kho: ${(res.loi || []).join(' ')}`,
        })
      }
    } catch (err) {
      setAlert({
        type: 'danger',
        text: err?.response?.data?.message || 'Không kiểm tra được tồn kho. Vui lòng thử lại.',
      })
    } finally {
      setChecking(false)
    }
  }

  async function handleSubmitOrder() {
    if (!selectedRoom || cartLines.length === 0) return
    setSubmitting(true)
    setAlert(null)
    try {
      const res = await lapPhieuGoiDichVu(buildPayload())
      setCart({})
      setCheckResult(null)
      setAlert({
        type: 'success',
        text: `Đã lập phiếu ${res.maPhieuGoi} cho phòng ${res.maPhong} (${res.trangThai}), tổng ${fmtMoney(res.tongTien)}. Tồn kho đã được trừ.`,
      })
      await loadData(true)
    } catch (err) {
      setAlert({
        type: 'danger',
        text: err?.response?.data?.message || 'Không lập được phiếu gọi dịch vụ. Vui lòng thử lại.',
      })
    } finally {
      setSubmitting(false)
    }
  }

  async function handleApprove(order) {
    setActingMa(order.maPhieuGoi)
    setAlert(null)
    try {
      const res = await xacNhanDonGoiDichVu(order.maPhieuGoi)
      setAlert({
        type: 'success',
        text: `Đã xác nhận & giao đơn ${res.maPhieuGoi} cho phòng ${res.maPhong} (${fmtMoney(res.tongTien)}). Tồn kho đã trừ.`,
      })
      await loadData(true)
    } catch (err) {
      setAlert({
        type: 'danger',
        text: err?.response?.data?.message || 'Không xác nhận được đơn. Vui lòng kiểm tra tồn kho.',
      })
    } finally {
      setActingMa(null)
    }
  }

  function openReject(order) {
    setRejectTarget(order)
    setRejectLyDo('')
  }

  async function handleConfirmReject() {
    if (!rejectTarget) return
    setRejecting(true)
    setAlert(null)
    try {
      const res = await tuChoiDonGoiDichVu(rejectTarget.maPhieuGoi, rejectLyDo.trim())
      setRejectTarget(null)
      setRejectLyDo('')
      setAlert({
        type: 'success',
        text: `Đã từ chối đơn ${res.maPhieuGoi} của phòng ${res.maPhong}. Khách đã được thông báo.`,
      })
      await loadData(true)
    } catch (err) {
      setRejectTarget(null)
      setAlert({
        type: 'danger',
        text: err?.response?.data?.message || 'Không từ chối được đơn. Vui lòng thử lại.',
      })
    } finally {
      setRejecting(false)
    }
  }

  return (
    <InternalLayout
      title="Gọi dịch vụ"
      subtitle="Duyệt đơn món từ phòng đang hát, kiểm tra tồn kho & ghi phiếu gọi món trực tiếp"
      allowedRoles={['NHAN_VIEN']}
    >
      {alert && (
        <div className={`alert alert-${alert.type}`}>
          <span>{alert.type === 'success' ? '✅' : '❌'}</span>
          <div>{alert.text}</div>
        </div>
      )}

      <div className="card">
        <div className="card-header">
          <div>
            <div className="card-title">⏳ Đơn chờ xác nhận ({donChoXacNhan.length})</div>
            <div className="card-subtitle">
              Đơn món khách gọi online từ phòng đang hát — duyệt sẽ trừ tồn kho ngay
            </div>
          </div>
          <button type="button" className="btn btn-outline btn-sm" onClick={() => loadData()} disabled={loading}>
            {loading ? 'Đang tải...' : '⟳ Làm mới'}
          </button>
        </div>

        {loading && !overview ? (
          <div className="text-muted" style={{ padding: '18px 0', textAlign: 'center' }}>
            Đang tải dữ liệu...
          </div>
        ) : donChoXacNhan.length === 0 ? (
          <div className="text-muted" style={{ padding: '12px 0' }}>
            Không có đơn nào đang chờ xác nhận.
          </div>
        ) : (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Mã đơn</th>
                  <th>Phòng</th>
                  <th>Thời gian</th>
                  <th>Khách</th>
                  <th>Kênh</th>
                  <th>Món</th>
                  <th>Tổng tiền</th>
                  <th>Thao tác</th>
                </tr>
              </thead>
              <tbody>
                {donChoXacNhan.map((o) => (
                  <tr key={o.maPhieuGoi}>
                    <td><strong>{o.maPhieuGoi}</strong></td>
                    <td>{o.maPhong}</td>
                    <td>{fmtDateTime(o.thoiGianGoi)}</td>
                    <td>{o.tenKhach || '—'}</td>
                    <td>{o.kenhGoi}</td>
                    <td style={{ fontSize: 13.5 }}>{itemsSummary(o.items)}</td>
                    <td><strong style={{ color: 'var(--accent-text)' }}>{fmtMoney(o.tongTien)}</strong></td>
                    <td>
                      <div className="btn-group">
                        <button
                          type="button"
                          className="btn btn-primary btn-sm"
                          disabled={actingMa === o.maPhieuGoi}
                          onClick={() => handleApprove(o)}
                        >
                          {actingMa === o.maPhieuGoi ? 'Đang giao...' : '✓ Xác nhận & Giao'}
                        </button>
                        <button
                          type="button"
                          className="btn btn-outline btn-sm"
                          disabled={actingMa === o.maPhieuGoi}
                          onClick={() => openReject(o)}
                        >
                          Từ chối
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

      <div className="room-workspace" style={{ marginBottom: 20 }}>
        <div className="card" style={{ marginBottom: 0 }}>
          <div className="card-header">
            <div>
              <div className="card-title">🍽️ Thực đơn &amp; tồn kho</div>
              <div className="card-subtitle">
                Cảnh báo sắp hết khi tồn kho ≤ {nguongTonThap} (TS10)
              </div>
            </div>
          </div>

          <div className="legend-bar">
            <button
              type="button"
              className={`btn btn-sm ${groupFilter === '' ? 'btn-primary' : 'btn-outline'}`}
              onClick={() => setGroupFilter('')}
            >
              Tất cả
            </button>
            {groups.map((g) => (
              <button
                key={g.ma}
                type="button"
                className={`btn btn-sm ${groupFilter === g.ma ? 'btn-primary' : 'btn-outline'}`}
                onClick={() => setGroupFilter(g.ma)}
              >
                {g.ten}
              </button>
            ))}
          </div>

          {thucDon.length === 0 ? (
            <div className="text-muted" style={{ padding: '18px 0', textAlign: 'center' }}>
              Chưa có món nào trong thực đơn.
            </div>
          ) : (
            <div
              style={{
                display: 'grid',
                gridTemplateColumns: 'repeat(auto-fill, minmax(210px, 1fr))',
                gap: 14,
              }}
            >
              {filteredMenu.map((m) => {
                const qty = cart[m.maDichVu] || 0
                const lineCheck = checkLineByMa.get(m.maDichVu)
                const rowError = lineCheck && !lineCheck.duTon
                const hetHang = Number(m.soLuongTon) <= 0
                const ngungBan = m.trangThai !== 'Đang bán'
                const disabled = hetHang || ngungBan
                return (
                  <div
                    key={m.maDichVu}
                    className={`room-tile ${qty > 0 ? 'selected' : ''} ${rowError ? 'row-error' : ''}`}
                    style={{ cursor: 'default' }}
                  >
                    <div className="room-tile-top">
                      <span className="room-tile-code" style={{ fontSize: 15 }}>{m.tenDichVu}</span>
                    </div>
                    <div>
                      <span className="badge badge-purple">{m.tenNhomDV}</span>{' '}
                      {ngungBan && <span className="badge badge-danger">Ngừng bán</span>}
                      {!ngungBan && m.maCanhBao === 'HET_HANG' && (
                        <span className="badge badge-danger">{m.nhanCanhBao}</span>
                      )}
                      {!ngungBan && m.maCanhBao === 'SAP_HET' && (
                        <span className="badge badge-warning">{m.nhanCanhBao}</span>
                      )}
                    </div>
                    <div className="room-tile-meta">
                      <div>
                        <strong style={{ color: 'var(--accent-text)' }}>{fmtMoney(m.donGiaBan)}</strong>
                        <div style={{ fontSize: 12.5, color: 'var(--text-dim)' }}>
                          Tồn: {m.soLuongTon}
                        </div>
                      </div>
                      {qty > 0 ? (
                        <div className="btn-group" style={{ gap: 6 }}>
                          <button
                            type="button"
                            className="btn btn-outline btn-sm"
                            onClick={() => updateQty(m.maDichVu, qty - 1)}
                          >
                            −
                          </button>
                          <span className="fw-bold" style={{ minWidth: 18, textAlign: 'center' }}>
                            {qty}
                          </span>
                          <button
                            type="button"
                            className="btn btn-outline btn-sm"
                            onClick={() => updateQty(m.maDichVu, qty + 1)}
                          >
                            +
                          </button>
                        </div>
                      ) : (
                        <button
                          type="button"
                          className="btn btn-primary btn-sm"
                          disabled={disabled}
                          onClick={() => addToCart(m)}
                        >
                          + Thêm
                        </button>
                      )}
                    </div>
                  </div>
                )
              })}
            </div>
          )}
        </div>

        <div className="room-detail-panel">
          <div className="card-title" style={{ marginBottom: 12 }}>🧾 Phiếu gọi trực tiếp</div>

          {phongDangHat.length === 0 ? (
            <div className="alert alert-warning">
              <span>⚠️</span>
              <div>Hiện không có phòng nào đang hát để gọi dịch vụ.</div>
            </div>
          ) : (
            <>
              <div className="form-group">
                <label>Phòng đang hát <span className="req">*</span></label>
                <select value={selectedRoom} onChange={(e) => selectRoom(e.target.value)}>
                  {phongDangHat.map((r) => (
                    <option key={r.maPhienCode} value={r.maPhong}>
                      {r.maPhong} — {r.tenPhong} ({r.maPhienCode})
                    </option>
                  ))}
                </select>
              </div>

              {activeRoom && (
                <div style={{ marginBottom: 12 }}>
                  <div className="detail-kv">
                    <span className="text-muted">Khách đứng tên</span>
                    <strong>{activeRoom.tenKhach || '—'}</strong>
                  </div>
                  <div className="detail-kv">
                    <span className="text-muted">Mã phiên phòng</span>
                    <code>{activeRoom.maPhienCode}</code>
                  </div>
                  <div className="detail-kv">
                    <span className="text-muted">Giờ vào</span>
                    <strong>{fmtGio(activeRoom.gioVao)}</strong>
                  </div>
                </div>
              )}

              {cartLines.length === 0 ? (
                <div className="text-muted" style={{ fontSize: 14, marginBottom: 12 }}>
                  Giỏ đang trống. Chọn món ở thực đơn bên trái để thêm vào phiếu.
                </div>
              ) : (
                <div style={{ marginBottom: 12 }}>
                  {cartLines.map((line) => {
                    const lineCheck = checkLineByMa.get(line.maDichVu)
                    const rowError = lineCheck && !lineCheck.duTon
                    return (
                      <div
                        key={line.maDichVu}
                        className={rowError ? 'row-error' : ''}
                        style={{
                          border: '1px solid var(--border)',
                          borderRadius: 10,
                          padding: '10px 12px',
                          marginBottom: 8,
                        }}
                      >
                        <div style={{ display: 'flex', justifyContent: 'space-between', gap: 8 }}>
                          <strong style={{ fontSize: 14 }}>{line.tenDichVu}</strong>
                          <button
                            type="button"
                            className="btn btn-outline btn-sm"
                            title="Xóa món"
                            onClick={() => updateQty(line.maDichVu, 0)}
                          >
                            ✕
                          </button>
                        </div>
                        <div
                          style={{
                            display: 'flex',
                            justifyContent: 'space-between',
                            alignItems: 'center',
                            gap: 8,
                            marginTop: 6,
                          }}
                        >
                          <div className="btn-group" style={{ gap: 6 }}>
                            <button
                              type="button"
                              className="btn btn-outline btn-sm"
                              onClick={() => updateQty(line.maDichVu, line.soLuong - 1)}
                            >
                              −
                            </button>
                            <input
                              type="number"
                              min="1"
                              value={line.soLuong}
                              onChange={(e) => updateQty(line.maDichVu, e.target.value)}
                              style={{ width: 58, textAlign: 'center', padding: '5px 6px' }}
                            />
                            <button
                              type="button"
                              className="btn btn-outline btn-sm"
                              onClick={() => updateQty(line.maDichVu, line.soLuong + 1)}
                            >
                              +
                            </button>
                          </div>
                          <span style={{ fontSize: 14 }}>{fmtMoney(line.thanhTien)}</span>
                        </div>
                        {rowError && (
                          <div style={{ color: 'var(--danger-text)', fontSize: 12.5, marginTop: 6 }}>
                            ⚠️ {lineCheck.thongBao}
                          </div>
                        )}
                      </div>
                    )
                  })}
                </div>
              )}

              <div className="detail-kv">
                <span className="text-muted">Tổng tạm tính</span>
                <strong style={{ color: 'var(--accent-text)' }}>{fmtMoney(tongTien)}</strong>
              </div>

              <button
                type="button"
                className="btn btn-secondary"
                style={{ width: '100%', marginTop: 10, marginBottom: 8 }}
                disabled={checking || cartLines.length === 0 || !selectedRoom}
                onClick={handleCheckStock}
              >
                {checking ? 'Đang kiểm tra...' : '🔍 Kiểm tra tồn kho'}
              </button>
              <button
                type="button"
                className="btn btn-primary"
                style={{ width: '100%' }}
                disabled={submitting || cartLines.length === 0 || !selectedRoom}
                onClick={handleSubmitOrder}
              >
                {submitting ? 'Đang lưu...' : '✅ Xác nhận giao & Cộng hóa đơn'}
              </button>
              <div className="text-muted" style={{ fontSize: 12.5, marginTop: 8 }}>
                Phiếu lưu ở trạng thái Đã giao và trừ tồn kho ngay lập tức.
              </div>
            </>
          )}
        </div>
      </div>

      <div className="card">
        <div className="card-header">
          <div>
            <div className="card-title">📜 Lịch sử phiếu gọi món</div>
            <div className="card-subtitle">Toàn bộ phiếu gọi món gần đây, lọc theo phòng</div>
          </div>
          <select value={historyRoomFilter} onChange={(e) => setHistoryRoomFilter(e.target.value)}>
            <option value="">Tất cả phòng</option>
            {historyRooms.map((ma) => (
              <option key={ma} value={ma}>{ma}</option>
            ))}
          </select>
        </div>

        {filteredHistory.length === 0 ? (
          <div className="text-muted" style={{ padding: '12px 0' }}>
            Chưa có phiếu gọi món nào.
          </div>
        ) : (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Mã đơn</th>
                  <th>Phòng</th>
                  <th>Thời gian</th>
                  <th>Kênh</th>
                  <th>Món</th>
                  <th>Tổng tiền</th>
                  <th>Trạng thái</th>
                </tr>
              </thead>
              <tbody>
                {filteredHistory.slice(0, 30).map((o) => (
                  <tr key={o.maPhieuGoi}>
                    <td><strong>{o.maPhieuGoi}</strong></td>
                    <td>{o.maPhong}</td>
                    <td>{fmtDateTime(o.thoiGianGoi)}</td>
                    <td>{o.kenhGoi}</td>
                    <td style={{ fontSize: 13.5 }}>{itemsSummary(o.items)}</td>
                    <td>{fmtMoney(o.tongTien)}</td>
                    <td>
                      <span className={`badge ${orderBadge(o.trangThai)}`}>{o.trangThai}</span>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      {rejectTarget && (
        <div className="modal-backdrop">
          <div className="modal">
            <div className="modal-header">
              <div className="card-title">Từ chối đơn {rejectTarget.maPhieuGoi} — Phòng {rejectTarget.maPhong}</div>
              <button
                type="button"
                className="btn btn-outline btn-sm"
                onClick={() => setRejectTarget(null)}
                disabled={rejecting}
              >
                ✕
              </button>
            </div>
            <div className="modal-body">
              <div className="detail-kv">
                <span className="text-muted">Món</span>
                <strong>{itemsSummary(rejectTarget.items)}</strong>
              </div>
              <div className="detail-kv">
                <span className="text-muted">Tổng tiền</span>
                <strong>{fmtMoney(rejectTarget.tongTien)}</strong>
              </div>
              <div className="form-group" style={{ marginTop: 12 }}>
                <label>Lý do từ chối</label>
                <textarea
                  rows="3"
                  placeholder="VD: Món đã hết tồn kho, mời khách chọn món khác..."
                  value={rejectLyDo}
                  onChange={(e) => setRejectLyDo(e.target.value)}
                  style={{ width: '100%' }}
                />
              </div>
              <div className="text-muted" style={{ fontSize: 13 }}>
                Đơn bị từ chối chuyển sang Đã hủy và không trừ tồn kho. Khách sẽ nhận được thông báo.
              </div>
            </div>
            <div className="modal-footer">
              <button
                type="button"
                className="btn btn-outline"
                onClick={() => setRejectTarget(null)}
                disabled={rejecting}
              >
                Giữ lại
              </button>
              <button
                type="button"
                className="btn btn-primary"
                onClick={handleConfirmReject}
                disabled={rejecting}
              >
                {rejecting ? 'Đang xử lý...' : 'Xác nhận từ chối'}
              </button>
            </div>
          </div>
        </div>
      )}
    </InternalLayout>
  )
}
