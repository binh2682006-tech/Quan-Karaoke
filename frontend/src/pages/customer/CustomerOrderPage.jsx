import { useCallback, useEffect, useMemo, useState } from 'react'
import { Link } from 'react-router-dom'
import CustomerLayout from '../../components/layout/CustomerLayout.jsx'
import { getTraCuu } from '../../api/publicApi.js'
import { layPhienHienTai, thamGiaPhien, goiDichVu } from '../../api/customerOrderApi.js'
import { Lock, Unlock, GlassWater, AlertCircle, CheckCircle2, X } from 'lucide-react'

function fmtMoney(value) {
  return `${Math.round(Number(value || 0)).toLocaleString('vi-VN')} đ`
}

function fmtGio(t) {
  return t ? String(t).slice(0, 5) : '--:--'
}

export default function CustomerOrderPage() {
  const [loadingSessions, setLoadingSessions] = useState(true)
  const [phienCuaToi, setPhienCuaToi] = useState([])
  const [activeSession, setActiveSession] = useState(null)
  const [sessionAlert, setSessionAlert] = useState(null)

  const [gateCode, setGateCode] = useState('')
  const [gateError, setGateError] = useState('')
  const [joining, setJoining] = useState(false)

  const [menu, setMenu] = useState([])
  const [loadingMenu, setLoadingMenu] = useState(true)
  const [groupFilter, setGroupFilter] = useState('')
  const [cart, setCart] = useState({})

  const [submitting, setSubmitting] = useState(false)
  const [alert, setAlert] = useState(null)

  const loadSessions = useCallback(async () => {
    setLoadingSessions(true)
    setSessionAlert(null)
    try {
      const data = await layPhienHienTai()
      const cuaToi = data?.phienCuaToi || []
      setPhienCuaToi(cuaToi)
      setActiveSession(cuaToi[0] || data?.phienTheoMa || null)
    } catch (err) {
      setSessionAlert({
        type: 'danger',
        text: err?.response?.data?.message || 'Không kiểm tra được phòng đang hát. Vui lòng thử lại.',
      })
    } finally {
      setLoadingSessions(false)
    }
  }, [])

  useEffect(() => {
    loadSessions()
    let alive = true
    async function loadMenu() {
      setLoadingMenu(true)
      try {
        const data = await getTraCuu()
        if (!alive) return
        setMenu(data?.thucDonDichVu || [])
      } catch {
        // Không chặn màn hình nếu lỗi tải thực đơn
      } finally {
        if (alive) setLoadingMenu(false)
      }
    }
    loadMenu()
    return () => {
      alive = false
    }
  }, [loadSessions])

  const groups = useMemo(() => {
    const map = new Map()
    for (const m of menu) {
      if (m.maNhomDV && !map.has(m.maNhomDV)) {
        map.set(m.maNhomDV, m.tenNhomDV || m.maNhomDV)
      }
    }
    return [...map.entries()].map(([ma, ten]) => ({ ma, ten }))
  }, [menu])

  const filteredMenu = useMemo(
    () => menu.filter((m) => !groupFilter || m.maNhomDV === groupFilter),
    [menu, groupFilter],
  )

  const cartLines = useMemo(
    () =>
      Object.entries(cart)
        .filter(([, qty]) => qty > 0)
        .map(([maDichVu, soLuong]) => {
          const mon = menu.find((m) => m.maDichVu === maDichVu)
          const donGia = Number(mon?.donGiaBan || 0)
          return {
            maDichVu,
            tenDichVu: mon?.tenDichVu || maDichVu,
            soLuong,
            donGia,
            thanhTien: donGia * soLuong,
          }
        }),
    [cart, menu],
  )

  const tongTien = useMemo(
    () => cartLines.reduce((sum, line) => sum + line.thanhTien, 0),
    [cartLines],
  )

  function updateQty(maDichVu, nextQty) {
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

  function addToCart(maDichVu) {
    setCart((prev) => ({ ...prev, [maDichVu]: (prev[maDichVu] || 0) + 1 }))
  }

  async function handleJoin(e) {
    e.preventDefault()
    setGateError('')
    const code = gateCode.trim()
    if (!code) {
      setGateError('Vui lòng nhập mã phiên phòng (VD: P05-8421).')
      return
    }
    setJoining(true)
    try {
      const session = await thamGiaPhien(code)
      setActiveSession(session)
      setGateCode('')
      setCart({})
      setAlert(null)
    } catch (err) {
      setGateError(err?.response?.data?.message || 'Mã phiên phòng không đúng hoặc phòng đã thanh toán.')
    } finally {
      setJoining(false)
    }
  }

  function resetSession() {
    setActiveSession(null)
    setCart({})
    setGateCode('')
    setGateError('')
    setAlert(null)
  }

  async function handleSendOrder() {
    if (!activeSession || cartLines.length === 0) return
    setSubmitting(true)
    setAlert(null)
    try {
      const data = await goiDichVu({
        maPhong: activeSession.maPhong,
        maPhienCode: activeSession.maPhienCode,
        items: cartLines.map((line) => ({ maDichVu: line.maDichVu, soLuong: line.soLuong })),
      })
      setCart({})
      setAlert({
        type: 'success',
        text: `Đã gửi yêu cầu phục vụ — phiếu ${data.maPhieuGoi} (${data.trangThai}) cho phòng ${data.maPhong} (mã phiên ${data.maPhienCode}), tổng ${fmtMoney(data.tongTien)}. Nhân viên sẽ chuẩn bị và phục vụ tại phòng.`,
      })
    } catch (err) {
      setAlert({
        type: 'danger',
        text: err?.response?.data?.message || 'Không gửi được yêu cầu phục vụ. Vui lòng thử lại.',
      })
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <CustomerLayout requireCustomer>
      {alert && (
        <div className={`alert alert-${alert.type}`}>
          {alert.type === 'success' ? <CheckCircle2 size={18} strokeWidth={1.75} style={{ flexShrink: 0, marginTop: 1 }} /> : <AlertCircle size={18} strokeWidth={1.75} style={{ flexShrink: 0, marginTop: 1 }} />}
          <div>{alert.text}</div>
        </div>
      )}

      {sessionAlert && (
        <div className={`alert alert-${sessionAlert.type}`}>
          <AlertCircle size={18} strokeWidth={1.75} style={{ flexShrink: 0, marginTop: 1 }} />
          <div>{sessionAlert.text}</div>
        </div>
      )}

      {loadingSessions ? (
        <div className="card">
          <div className="text-muted" style={{ padding: '18px 0', textAlign: 'center' }}>
            Đang kiểm tra phòng đang hát của bạn...
          </div>
        </div>
      ) : !activeSession ? (
        <div className="card" style={{ maxWidth: 560, margin: '24px auto' }}>
          <div style={{ textAlign: 'center', marginBottom: 18 }}>
            <div style={{ marginBottom: 6, color: 'var(--text-dim)' }}>
              <Lock size={40} strokeWidth={1.5} />
            </div>
            <h2 className="card-title" style={{ fontSize: 22, marginBottom: 8 }}>
              Xác thực phòng đang hát để gọi dịch vụ
            </h2>
            <p className="text-muted" style={{ fontSize: 14.5 }}>
              Chỉ chủ phòng đang hát hoặc khách đi cùng có mã phiên phòng mới gọi được dịch vụ.
              Hãy nhập mã phiên phòng in trên bàn hoặc xem ở máy chủ phòng.
            </p>
          </div>

          {gateError && (
            <div className="alert alert-danger">
              <AlertCircle size={18} strokeWidth={1.75} style={{ flexShrink: 0, marginTop: 1 }} />
              <div>{gateError}</div>
            </div>
          )}

          <form onSubmit={handleJoin}>
            <div className="form-group">
              <label>Mã phiên phòng <span className="req">*</span></label>
              <input
                type="text"
                placeholder="VD: P05-8421"
                value={gateCode}
                onChange={(e) => setGateCode(e.target.value)}
                autoFocus
              />
            </div>
            <button
              type="submit"
              className="btn btn-primary"
              style={{ width: '100%', marginBottom: 10 }}
              disabled={joining}
            >
              {joining ? 'Đang kiểm tra...' : 'Mở khóa phòng'}
            </button>
          </form>

          <div style={{ textAlign: 'center', marginTop: 12 }}>
            <span className="text-muted" style={{ fontSize: 14 }}>Chưa có phòng hát? </span>
            <Link to="/khach-dat-phong">Đặt phòng ngay</Link>
          </div>
        </div>
      ) : (
        <>
          <div className="card">
            <div className="card-header">
              <div>
                <div className="card-title">
                  Gọi dịch vụ — Phòng {activeSession.maPhong} ({activeSession.tenPhong})
                </div>
                <div className="card-subtitle" style={{ display: 'flex', alignItems: 'center', gap: 8, flexWrap: 'wrap' }}>
                  <span
                    style={{
                      display: 'inline-flex',
                      alignItems: 'center',
                      gap: 6,
                      padding: '4px 10px',
                      borderRadius: 8,
                      background: 'var(--accent-soft)',
                      border: '1px solid var(--primary)',
                      color: 'var(--accent-text)',
                      fontWeight: 700,
                      letterSpacing: '0.04em',
                    }}
                  >
                    Mã phiên: {activeSession.maPhienCode}
                  </span>
                  <span>Giờ vào {fmtGio(activeSession.gioVao)}{activeSession.gioRaDuKien ? ` → ${fmtGio(activeSession.gioRaDuKien)}` : ''}</span>
                </div>
              </div>
              <div className="btn-group">
                <span className={`badge ${activeSession.laChuPhong ? 'badge-success' : 'badge-info'}`}>
                  {activeSession.laChuPhong ? 'Chủ phòng đang hát' : 'Đã xác thực mã phiên'}
                </span>
                {!activeSession.laChuPhong && (
                  <button type="button" className="btn btn-outline btn-sm" onClick={resetSession}>
                    Đổi mã phiên phòng
                  </button>
                )}
              </div>
            </div>

            {phienCuaToi.length > 1 && (
              <div className="form-group" style={{ maxWidth: 360 }}>
                <label>Chọn phòng đang hát của bạn</label>
                <select
                  value={activeSession.maPhienCode}
                  onChange={(e) => {
                    const next = phienCuaToi.find((p) => p.maPhienCode === e.target.value)
                    if (next) {
                      setActiveSession(next)
                      setCart({})
                    }
                  }}
                >
                  {phienCuaToi.map((p) => (
                    <option key={p.maPhienCode} value={p.maPhienCode}>
                      {p.maPhong} — {p.tenPhong} ({p.maPhienCode})
                    </option>
                  ))}
                </select>
              </div>
            )}
          </div>

          <div className="room-workspace">
            <div className="card" style={{ marginBottom: 0 }}>
              <div className="card-header">
                <div>
                  <div className="card-title">Thực đơn dịch vụ</div>
                  <div className="card-subtitle">Chỉ hiển thị món đang bán — chọn món để thêm vào giỏ</div>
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

              {loadingMenu ? (
                <div className="text-muted" style={{ padding: '20px 0', textAlign: 'center' }}>
                  Đang tải thực đơn...
                </div>
              ) : filteredMenu.length === 0 ? (
                <div className="text-muted" style={{ padding: '20px 0', textAlign: 'center' }}>
                  Không có món nào trong nhóm này.
                </div>
              ) : (
                <div
                  style={{
                    display: 'grid',
                    gridTemplateColumns: 'repeat(auto-fill, minmax(210px, 1fr))',
                    gap: 14,
                  }}
                >
                  {filteredMenu.map((m) => (
                    <div
                      key={m.maDichVu}
                      className={`room-tile ${cart[m.maDichVu] ? 'selected' : ''}`}
                      style={{ cursor: 'default' }}
                    >
                      <div className="room-tile-top">
                        <span className="room-tile-code" style={{ fontSize: 15 }}>{m.tenDichVu}</span>
                      </div>
                      <div>
                        <span className="badge badge-purple">{m.tenNhomDV}</span>{' '}
                        {!m.conHang && <span className="badge badge-danger">Tạm hết</span>}
                      </div>
                      <div className="room-tile-meta">
                        <strong style={{ color: 'var(--accent-text)' }}>{fmtMoney(m.donGiaBan)}</strong>
                        {cart[m.maDichVu] ? (
                          <div className="btn-group" style={{ gap: 6 }}>
                            <button
                              type="button"
                              className="btn btn-outline btn-sm"
                              onClick={() => updateQty(m.maDichVu, cart[m.maDichVu] - 1)}
                            >
                              −
                            </button>
                            <span className="fw-bold" style={{ minWidth: 18, textAlign: 'center' }}>
                              {cart[m.maDichVu]}
                            </span>
                            <button
                              type="button"
                              className="btn btn-outline btn-sm"
                              onClick={() => updateQty(m.maDichVu, cart[m.maDichVu] + 1)}
                            >
                              +
                            </button>
                          </div>
                        ) : (
                          <button
                            type="button"
                            className="btn btn-primary btn-sm"
                            disabled={!m.conHang}
                            onClick={() => addToCart(m.maDichVu)}
                          >
                            + Thêm
                          </button>
                        )}
                      </div>
                    </div>
                  ))}
                </div>
              )}
            </div>

            <div className="room-detail-panel">
              <div className="card-title" style={{ marginBottom: 12 }}>Giỏ dịch vụ</div>

              {cartLines.length === 0 ? (
                <div className="text-muted" style={{ fontSize: 14, marginBottom: 12 }}>
                  Giỏ đang trống. Chọn món ở danh sách bên trái để thêm vào giỏ.
                </div>
              ) : (
                <div style={{ marginBottom: 12 }}>
                  {cartLines.map((line) => (
                    <div
                      key={line.maDichVu}
                      style={{
                        borderBottom: '1px solid var(--border)',
                        padding: '10px 0',
                      }}
                    >
                      <div style={{ display: 'flex', justifyContent: 'space-between', gap: 8 }}>
                        <strong style={{ fontSize: 14 }}>{line.tenDichVu}</strong>
                        <button
                          type="button"
                          className="btn btn-outline btn-sm"
                          title="Xóa món"
                          aria-label={`Xóa ${line.tenDichVu}`}
                          onClick={() => updateQty(line.maDichVu, 0)}
                        >
                          <X size={14} strokeWidth={1.75} />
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
                    </div>
                  ))}
                </div>
              )}

              <div className="detail-kv">
                <span className="text-muted">Phòng phục vụ</span>
                <strong>{activeSession.maPhong} — {activeSession.maPhienCode}</strong>
              </div>
              <div className="detail-kv">
                <span className="text-muted">Tổng tạm tính</span>
                <strong style={{ color: 'var(--accent-text)' }}>{fmtMoney(tongTien)}</strong>
              </div>

              <button
                type="button"
                className="btn btn-primary"
                style={{ width: '100%', marginTop: 14 }}
                disabled={submitting || cartLines.length === 0}
                onClick={handleSendOrder}
              >
                {submitting ? 'Đang gửi...' : 'Gửi yêu cầu phục vụ'}
              </button>
              <div className="text-muted" style={{ fontSize: 12.5, marginTop: 8 }}>
                Đơn gửi ở trạng thái Chờ xác nhận. Nhân viên sẽ xác nhận và phục vụ tại phòng.
              </div>
            </div>
          </div>
        </>
      )}
    </CustomerLayout>
  )
}
