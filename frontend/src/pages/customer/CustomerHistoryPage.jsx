import { useCallback, useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import CustomerLayout from '../../components/layout/CustomerLayout.jsx'
import { layHoSoGiaoDich, huyPhieuCuaKhach } from '../../api/datPhongApi.js'
import { fmtKhungGio } from '../../utils/khungGio.js'
import { AlertCircle, CheckCircle2, CalendarDays, Clock, Mic, X } from 'lucide-react'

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

function fmtNgay(value) {
  if (!value) return '—'
  const [y, m, d] = String(value).split('-')
  return d && m && y ? `${d}/${m}/${y}` : value
}

function bookingBadge(st) {
  if (st === 'Chờ xác nhận') return 'badge-warning'
  if (st === 'Đã xác nhận') return 'badge-info'
  if (st === 'Đã nhận phòng') return 'badge-singing'
  if (st === 'Đã hủy') return 'badge-danger'
  return 'badge-success'
}

function orderBadge(st) {
  if (st === 'Chờ xác nhận') return 'badge-warning'
  if (st === 'Đã giao') return 'badge-success'
  if (st === 'Đã thanh toán') return 'badge-purple'
  if (st === 'Đã hủy') return 'badge-danger'
  return 'badge-info'
}

export default function CustomerHistoryPage() {
  const [data, setData] = useState(null)
  const [loading, setLoading] = useState(true)
  const [alert, setAlert] = useState(null)
  const [cancelTarget, setCancelTarget] = useState(null)
  const [cancelling, setCancelling] = useState(false)

  const loadData = useCallback(async (silent = false) => {
    if (!silent) setLoading(true)
    try {
      const res = await layHoSoGiaoDich()
      setData(res)
    } catch (err) {
      if (!silent) {
        setAlert({
          type: 'danger',
          text: err?.response?.data?.message || 'Không tải được phiếu của bạn. Vui lòng thử lại.',
        })
      }
    } finally {
      if (!silent) setLoading(false)
    }
  }, [])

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

  async function handleConfirmCancel() {
    if (!cancelTarget) return
    setCancelling(true)
    setAlert(null)
    try {
      const res = await huyPhieuCuaKhach(cancelTarget.maPhieuDat)
      setCancelTarget(null)
      setAlert({
        type: 'success',
        text: `Đã hủy yêu cầu đặt phòng ${res.maPhieuDat} (phòng ${res.maPhong}, ${fmtGio(res.gioBatDau)} - ${fmtGio(res.gioKetThuc)}).`,
      })
      await loadData(true)
    } catch (err) {
      setCancelTarget(null)
      setAlert({
        type: 'danger',
        text: err?.response?.data?.message || 'Không hủy được phiếu. Vui lòng thử lại.',
      })
    } finally {
      setCancelling(false)
    }
  }

  const phienDangHat = data?.phienDangHatList || []
  const lichSuDatPhong = data?.lichSuDatPhong || []
  const lichSuGoiDichVu = data?.lichSuGoiDichVu || []
  const phienTheoPhong = {}
  for (const s of phienDangHat) {
    if (s.maPhong && !phienTheoPhong[s.maPhong]) phienTheoPhong[s.maPhong] = s
  }

  return (
    <CustomerLayout requireCustomer>
      {alert && (
        <div className={`alert alert-${alert.type}`}>
          {alert.type === 'success' ? <CheckCircle2 size={18} strokeWidth={1.75} style={{ flexShrink: 0, marginTop: 1 }} /> : <AlertCircle size={18} strokeWidth={1.75} style={{ flexShrink: 0, marginTop: 1 }} />}
          <div>{alert.text}</div>
        </div>
      )}

      {loading && !data ? (
        <div className="card">
          <div className="text-muted" style={{ padding: '18px 0', textAlign: 'center' }}>
            Đang tải phiếu của bạn...
          </div>
        </div>
      ) : (
        <>
          <div className="kpi-grid" style={{ marginBottom: 20 }}>
            <div className="kpi-card">
              <div className="kpi-label">Hạng thành viên</div>
              <div className="kpi-value">{data?.tenHang || 'Thường'}</div>
              <div className="kpi-meta">
                {Number(data?.phanTramUuDai || 0) > 0
                  ? `Ưu đãi giảm ${data.phanTramUuDai}%`
                  : 'Chưa có ưu đãi giảm giá'}
              </div>
            </div>
            <div className="kpi-card">
              <div className="kpi-label">Điểm tích lũy</div>
              <div className="kpi-value" style={{ color: 'var(--accent-text)' }}>
                {data?.diemTichLuy ?? 0}
              </div>
              <div className="kpi-meta">Điểm thưởng hiện có</div>
            </div>
            <div className="kpi-card">
              <div className="kpi-label">Tổng số phiếu đặt</div>
              <div className="kpi-value">{lichSuDatPhong.length}</div>
              <div className="kpi-meta">Tất cả phiếu đã tạo</div>
            </div>
          </div>

          {phienDangHat.length > 0 && (
            <section className="singing-now" aria-label="Phòng đang hát">
              <div className="singing-now-head">
                <span className="badge badge-singing">
                  <span className="singing-now-dot" aria-hidden="true" />
                  Đang hát
                </span>
                <span className="singing-now-heading">Phòng của bạn đang hát</span>
              </div>
              {phienDangHat.map((p) => (
                <div key={p.maPhienPhong || p.maPhienCode} className="singing-now-row">
                  <div className="singing-now-icon" aria-hidden="true">
                    <Mic size={24} strokeWidth={1.75} />
                  </div>
                  <div className="singing-now-body">
                    <div className="singing-now-room">
                      <span className="singing-now-code">{p.maPhong}</span>
                      <span className="singing-now-name">{p.tenPhong}</span>
                    </div>
                    <div className="singing-now-meta">
                      <span className="singing-now-time">
                        <Clock size={14} strokeWidth={1.75} aria-hidden="true" />
                        Vào lúc {fmtGio(p.gioVao)}
                      </span>
                      <span>
                        Mã phiên phòng: <code className="singing-now-session">{p.maPhienCode}</code>
                        <span className="singing-now-note"> — đưa cho bạn đi cùng để gọi món</span>
                      </span>
                    </div>
                  </div>
                  <Link to="/khach-goi-dich-vu" className="btn btn-primary singing-now-cta">
                    Gọi dịch vụ ngay
                  </Link>
                </div>
              ))}
            </section>
          )}

          <div className="card">
            <div className="card-header">
              <div>
                <div className="card-title">Lịch sử đặt phòng</div>
                <div className="card-subtitle">
                  Bạn chỉ có thể tự hủy phiếu đang ở trạng thái Chờ xác nhận
                </div>
              </div>
              <span className="badge badge-purple">{lichSuDatPhong.length} phiếu</span>
            </div>

            {lichSuDatPhong.length === 0 ? (
              <div className="text-muted" style={{ padding: '16px 0' }}>
                Bạn chưa có phiếu đặt phòng nào.{' '}
                <Link to="/khach-dat-phong">Đặt phòng ngay →</Link>
              </div>
            ) : (
              <div className="table-wrap">
                <table>
                  <thead>
                    <tr>
                      <th>Mã phiếu</th>
                      <th>Phòng</th>
                      <th>Ngày hát</th>
                      <th>Khung giờ</th>
                      <th>Số người</th>
                      <th>Tiền cọc</th>
                      <th>Trạng thái</th>
                      <th>Thao tác</th>
                    </tr>
                  </thead>
                  <tbody>
                    {lichSuDatPhong.map((p) => {
                      const phien = p.trangThai === 'Đã nhận phòng' ? phienTheoPhong[p.maPhong] : null
                      return (
                        <tr key={p.maPhieuDat}>
                          <td><strong>{p.maPhieuDat}</strong></td>
                          <td>{p.maPhong} — {p.tenPhong}</td>
                          <td>{fmtNgay(p.ngayHat)}</td>
                          <td>{fmtKhungGio(p.gioBatDau, p.gioKetThuc)}</td>
                          <td>{p.soNguoi}</td>
                          <td>{fmtMoney(p.tienCoc)}</td>
                          <td>
                            <span className={`badge ${phien ? 'badge-singing' : bookingBadge(p.trangThai)}`}>
                              {phien ? 'Đang hát' : p.trangThai}
                            </span>
                            {phien && (
                              <div className="text-muted" style={{ fontSize: 12.5, marginTop: 4 }}>
                                Mã phiên: <code>{phien.maPhienCode}</code>
                              </div>
                            )}
                          </td>
                          <td>
                            {p.trangThai === 'Chờ xác nhận' ? (
                              <button
                                type="button"
                                className="btn btn-outline btn-sm"
                                onClick={() => setCancelTarget(p)}
                              >
                                Hủy yêu cầu
                              </button>
                            ) : (
                              <span className="text-muted" style={{ fontSize: 13 }}>
                                Liên hệ quầy
                              </span>
                            )}
                          </td>
                        </tr>
                      )
                    })}
                  </tbody>
                </table>
              </div>
            )}
          </div>

          <div className="card">
            <div className="card-header">
              <div>
                <div className="card-title">Đơn dịch vụ đã gọi</div>
                <div className="card-subtitle">
                  Theo dõi trạng thái các đơn món đã gọi tại phòng đang hát
                </div>
              </div>
              <span className="badge badge-purple">{lichSuGoiDichVu.length} đơn</span>
            </div>

            {lichSuGoiDichVu.length === 0 ? (
              <div className="text-muted" style={{ padding: '16px 0' }}>
                Bạn chưa gọi dịch vụ nào.
              </div>
            ) : (
              <div className="table-wrap">
                <table>
                  <thead>
                    <tr>
                      <th>Mã đơn</th>
                      <th>Phòng</th>
                      <th>Thời gian gọi</th>
                      <th>Kênh</th>
                      <th>Món</th>
                      <th>Tổng tiền</th>
                      <th>Trạng thái</th>
                    </tr>
                  </thead>
                  <tbody>
                    {lichSuGoiDichVu.map((o) => (
                      <tr key={o.maPhieuGoi}>
                        <td><strong>{o.maPhieuGoi}</strong></td>
                        <td>{o.maPhong}</td>
                        <td>{fmtDateTime(o.thoiGianGoi)}</td>
                        <td>{o.kenhGoi}</td>
                        <td style={{ fontSize: 13.5 }}>
                          {(o.items || [])
                            .map((it) => `${it.tenDichVu} ×${it.soLuong}`)
                            .join(', ') || '—'}
                        </td>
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
        </>
      )}

      {cancelTarget && (
        <div className="modal-backdrop">
          <div className="modal">
            <div className="modal-header">
              <div className="card-title">Hủy yêu cầu đặt phòng {cancelTarget.maPhieuDat}</div>
              <button type="button" className="btn btn-outline btn-sm" onClick={() => setCancelTarget(null)}>
                <X size={14} strokeWidth={1.75} />
              </button>
            </div>
            <div className="modal-body">
              <p style={{ marginBottom: 10 }}>
                Bạn có chắc muốn hủy phiếu <strong>{cancelTarget.maPhieuDat}</strong> — phòng{' '}
                <strong>{cancelTarget.maPhong}</strong> ({fmtNgay(cancelTarget.ngayHat)},{' '}
                {fmtGio(cancelTarget.gioBatDau)} - {fmtGio(cancelTarget.gioKetThuc)})?
              </p>
              <p className="text-muted" style={{ fontSize: 14 }}>
                Sau khi hủy, khung giờ phòng sẽ được giải phóng cho khách khác.
              </p>
            </div>
            <div className="modal-footer">
              <button
                type="button"
                className="btn btn-outline"
                onClick={() => setCancelTarget(null)}
                disabled={cancelling}
              >
                Giữ lại
              </button>
              <button
                type="button"
                className="btn btn-primary"
                onClick={handleConfirmCancel}
                disabled={cancelling}
              >
                {cancelling ? 'Đang hủy...' : 'Xác nhận hủy'}
              </button>
            </div>
          </div>
        </div>
      )}
    </CustomerLayout>
  )
}
