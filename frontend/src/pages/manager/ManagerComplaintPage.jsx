import { useCallback, useEffect, useState } from 'react'
import InternalLayout from '../../components/layout/InternalLayout.jsx'
import { layTongQuanKhieuNai, xuLyKhieuNai } from '../../api/khieuNaiApi.js'

function fmtMoney(value) {
  return `${Math.round(Number(value || 0)).toLocaleString('vi-VN')} đ`
}

function fmtGio(t) {
  return t ? String(t).slice(0, 5) : '—'
}

function fmtDateTime(value) {
  if (!value) return '—'
  return String(value).replace('T', ' ').slice(0, 16)
}

function complaintBadge(st) {
  if (st === 'Chờ xử lý') return 'badge-warning'
  if (st === 'Đã chấp nhận') return 'badge-success'
  if (st === 'Đã từ chối') return 'badge-danger'
  return 'badge-info'
}

export default function ManagerComplaintPage() {
  const [overview, setOverview] = useState(null)
  const [loading, setLoading] = useState(true)
  const [alert, setAlert] = useState(null)

  const [target, setTarget] = useState(null)
  const [gioRaDuyet, setGioRaDuyet] = useState('')
  const [phanHoi, setPhanHoi] = useState('')
  const [slDuyetMap, setSlDuyetMap] = useState({})
  const [modalError, setModalError] = useState('')
  const [submitting, setSubmitting] = useState(false)

  const loadData = useCallback(async (silent = false) => {
    if (!silent) setLoading(true)
    try {
      const data = await layTongQuanKhieuNai()
      setOverview(data)
    } catch (err) {
      if (!silent) {
        setAlert({
          type: 'danger',
          text: err?.response?.data?.message || 'Không tải được dữ liệu khiếu nại. Vui lòng thử lại.',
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

  const choXuLy = overview?.choXuLy || []
  const lichSu = overview?.lichSu || []

  function openResolve(kn) {
    setTarget(kn)
    setGioRaDuyet(fmtGio(kn.deXuatGioRa || kn.gioRaHienTai))
    setPhanHoi('')
    setModalError('')
    const qty = {}
    for (const it of kn.items || []) {
      qty[it.maCTKN] = it.slDuyet ?? it.slDeXuat
    }
    setSlDuyetMap(qty)
  }

  async function submitResolve(chapNhan) {
    if (!target) return
    const phanHoiText = phanHoi.trim()
    if (!phanHoiText) {
      setModalError('Vui lòng nhập ý kiến / căn cứ xử lý của Quản lý.')
      return
    }
    if (chapNhan) {
      for (const it of target.items || []) {
        const value = Number(slDuyetMap[it.maCTKN])
        if (!Number.isInteger(value) || value < 0 || value > it.slCu) {
          setModalError(`Số lượng duyệt cho ${it.tenDichVu} phải là số nguyên từ 0 đến ${it.slCu}.`)
          return
        }
      }
    }
    setSubmitting(true)
    setModalError('')
    try {
      const payload = {
        chapNhan,
        gioRaDuyet: chapNhan ? gioRaDuyet : null,
        phanHoiQuanLy: phanHoiText,
        duyetItems: (target.items || []).map((it) => ({
          maCTKN: it.maCTKN,
          slDuyet: chapNhan ? Number(slDuyetMap[it.maCTKN]) : it.slCu,
        })),
      }
      const res = await xuLyKhieuNai(target.maKN, payload)
      setTarget(null)
      setAlert({
        type: 'success',
        text: chapNhan
          ? `Đã chấp nhận điều chỉnh khiếu nại ${res.maKN} của phòng ${res.maPhong}. Dữ liệu phòng & tồn kho đã cập nhật.`
          : `Đã từ chối khiếu nại ${res.maKN} của phòng ${res.maPhong}. Hóa đơn gốc được giữ nguyên.`,
      })
      await loadData(true)
    } catch (err) {
      setModalError(err?.response?.data?.message || 'Không xử lý được khiếu nại. Vui lòng thử lại.')
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <InternalLayout
      title="Xử lý khiếu nại"
      subtitle="Thẩm định & điều chỉnh hóa đơn theo khiếu nại của khách — Quản lý không trực tiếp thu tiền hay lập hóa đơn"
      allowedRoles={['QUAN_LY']}
    >
      {alert && (
        <div className={`alert alert-${alert.type}`}>
          <span>{alert.type === 'success' ? '✅' : '❌'}</span>
          <div>{alert.text}</div>
        </div>
      )}

      <div className="grid-4" style={{ marginBottom: 20 }}>
        <div className="kpi-card">
          <div className="kpi-label">Chờ Quản lý xử lý</div>
          <div className="kpi-value" style={{ color: '#FCD34D' }}>{overview?.soChoXuLy ?? 0}</div>
          <div className="kpi-meta">Phiếu đang tạm khóa thu tiền</div>
        </div>
        <div className="kpi-card">
          <div className="kpi-label">Đã chấp nhận điều chỉnh</div>
          <div className="kpi-value" style={{ color: '#6EE7B7' }}>{overview?.soDaChapNhan ?? 0}</div>
          <div className="kpi-meta">Đã sửa phiếu & hoàn tồn kho</div>
        </div>
        <div className="kpi-card">
          <div className="kpi-label">Đã từ chối</div>
          <div className="kpi-value" style={{ color: '#FCA5A5' }}>{overview?.soDaTuChoi ?? 0}</div>
          <div className="kpi-meta">Giữ nguyên hóa đơn gốc</div>
        </div>
      </div>

      <div className="card">
        <div className="card-header">
          <div>
            <div className="card-title">⏳ Khiếu nại đang chờ xử lý ({choXuLy.length})</div>
            <div className="card-subtitle">
              Đề xuất từ Nhân viên: SL gốc → SL đề xuất; Quản lý chốt số lượng cuối cùng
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
        ) : choXuLy.length === 0 ? (
          <div className="text-muted" style={{ padding: '12px 0' }}>
            Không có khiếu nại nào đang chờ xử lý.
          </div>
        ) : (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Mã KN</th>
                  <th>Phòng</th>
                  <th>Khách</th>
                  <th>Người gửi</th>
                  <th>Thời gian gửi</th>
                  <th>Nội dung phản ánh</th>
                  <th>Đề xuất</th>
                  <th>Thao tác</th>
                </tr>
              </thead>
              <tbody>
                {choXuLy.map((kn) => (
                  <tr key={kn.maKN}>
                    <td><strong>{kn.maKN}</strong></td>
                    <td>
                      <span className="badge badge-purple">{kn.maPhong}</span>
                    </td>
                    <td>{kn.tenKhach || '—'}</td>
                    <td>{kn.nguoiGui || '—'}</td>
                    <td>{fmtDateTime(kn.thoiGianGui)}</td>
                    <td style={{ fontSize: 13.5, maxWidth: 280 }}>{kn.noiDung}</td>
                    <td style={{ fontSize: 13.5 }}>
                      {(kn.items || []).length === 0 && !kn.deXuatGioRa ? (
                        <span className="text-muted">Không có</span>
                      ) : (
                        <>
                          {(kn.items || []).map((it) => (
                            <div key={it.maCTKN}>
                              {it.tenDichVu}: <strong>{it.slCu} → {it.slDeXuat}</strong>
                            </div>
                          ))}
                          {kn.deXuatGioRa && (
                            <div>
                              Giờ ra: <strong>{fmtGio(kn.deXuatGioRa)}</strong>
                            </div>
                          )}
                        </>
                      )}
                    </td>
                    <td>
                      <button type="button" className="btn btn-primary btn-sm" onClick={() => openResolve(kn)}>
                        ⚖️ Xem xét &amp; Xử lý
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      <div className="card">
        <div className="card-header">
          <div>
            <div className="card-title">📜 Lịch sử giải quyết khiếu nại</div>
            <div className="card-subtitle">Các phiếu đã chấp nhận điều chỉnh hoặc từ chối</div>
          </div>
        </div>

        {lichSu.length === 0 ? (
          <div className="text-muted" style={{ padding: '12px 0' }}>
            Chưa có lịch sử giải quyết.
          </div>
        ) : (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Mã KN</th>
                  <th>Phòng</th>
                  <th>Khách</th>
                  <th>Người gửi</th>
                  <th>Người xử lý</th>
                  <th>Thời gian xử lý</th>
                  <th>Phản hồi Quản lý</th>
                  <th>Trạng thái</th>
                </tr>
              </thead>
              <tbody>
                {lichSu.map((kn) => (
                  <tr key={kn.maKN}>
                    <td><strong>{kn.maKN}</strong></td>
                    <td>
                      <span className="badge badge-purple">{kn.maPhong}</span>
                    </td>
                    <td>{kn.tenKhach || '—'}</td>
                    <td>{kn.nguoiGui || '—'}</td>
                    <td>{kn.nguoiXuLy || '—'}</td>
                    <td>{fmtDateTime(kn.thoiGianXuLy)}</td>
                    <td style={{ fontSize: 13.5, maxWidth: 320 }}>{kn.phanHoiQuanLy || '—'}</td>
                    <td>
                      <span className={`badge ${complaintBadge(kn.trangThai)}`}>{kn.trangThai}</span>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      {target && (
        <div className="modal-backdrop">
          <div className="modal" style={{ maxWidth: 760 }}>
            <div className="modal-header">
              <div className="card-title">⚖️ Thẩm định khiếu nại {target.maKN} — Phòng {target.maPhong}</div>
              <button
                type="button"
                className="btn btn-outline btn-sm"
                onClick={() => setTarget(null)}
                disabled={submitting}
              >
                ✕
              </button>
            </div>
            <div className="modal-body">
              <div className="alert alert-info" style={{ marginBottom: 14 }}>
                <span>ℹ️</span>
                <div>
                  Khách: <strong>{target.tenKhach || '—'}</strong> • Người gửi:{' '}
                  <strong>{target.nguoiGui || '—'}</strong> • Nội dung: {target.noiDung}
                </div>
              </div>

              {modalError && (
                <div className="alert alert-danger">
                  <span>❌</span>
                  <div>{modalError}</div>
                </div>
              )}

              {(target.items || []).length > 0 && (
                <div className="table-wrap" style={{ marginBottom: 14 }}>
                  <table>
                    <thead>
                      <tr>
                        <th>Mặt hàng</th>
                        <th className="text-center">SL gốc</th>
                        <th className="text-center">NV đề xuất</th>
                        <th className="text-center">QL chốt</th>
                        <th className="text-right">Đơn giá</th>
                      </tr>
                    </thead>
                    <tbody>
                      {target.items.map((it) => (
                        <tr key={it.maCTKN}>
                          <td>
                            <strong>{it.tenDichVu}</strong>{' '}
                            {it.maPhieuGoi && <span className="text-muted">({it.maPhieuGoi})</span>}
                          </td>
                          <td className="text-center">{it.slCu}</td>
                          <td className="text-center">{it.slDeXuat}</td>
                          <td className="text-center">
                            <input
                              type="number"
                              min="0"
                              max={it.slCu}
                              value={slDuyetMap[it.maCTKN] ?? it.slDeXuat}
                              onChange={(e) =>
                                setSlDuyetMap((prev) => ({ ...prev, [it.maCTKN]: e.target.value }))
                              }
                              style={{ width: 80, textAlign: 'center' }}
                            />
                          </td>
                          <td className="text-right">{fmtMoney(it.donGia)}</td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              )}

              <div className="form-grid">
                <div className="form-group">
                  <label>Giờ kết thúc chốt (nếu chấp nhận điều chỉnh giờ hát)</label>
                  <input
                    type="time"
                    value={gioRaDuyet}
                    onChange={(e) => setGioRaDuyet(e.target.value)}
                  />
                </div>
                <div className="form-group full">
                  <label>
                    Ý kiến / căn cứ xử lý của Quản lý <span className="req">*</span>
                  </label>
                  <textarea
                    rows="3"
                    placeholder="VD: Đã đối chiếu phiếu giao món, đồng ý giảm còn 4 lon Bia Tiger và hoàn 2 lon về kho..."
                    value={phanHoi}
                    onChange={(e) => setPhanHoi(e.target.value)}
                    style={{ width: '100%' }}
                  />
                </div>
              </div>

              <div className="text-muted" style={{ fontSize: 13 }}>
                Chấp nhận: cập nhật số lượng món, hoàn tồn kho chênh lệch & cập nhật giờ ra dự kiến; Từ chối: giữ nguyên
                phiếu và tồn kho. Sau khi xử lý, Nhân viên sẽ thấy kết quả và mở khóa thu tiền.
              </div>
            </div>
            <div className="modal-footer">
              <button
                type="button"
                className="btn btn-outline"
                onClick={() => setTarget(null)}
                disabled={submitting}
              >
                Hủy
              </button>
              <button
                type="button"
                className="btn btn-danger"
                onClick={() => submitResolve(false)}
                disabled={submitting}
              >
                ✕ Từ chối khiếu nại
              </button>
              <button
                type="button"
                className="btn btn-primary"
                onClick={() => submitResolve(true)}
                disabled={submitting}
              >
                {submitting ? 'Đang xử lý...' : '✓ Chấp nhận & Cập nhật dữ liệu phòng'}
              </button>
            </div>
          </div>
        </div>
      )}
    </InternalLayout>
  )
}
