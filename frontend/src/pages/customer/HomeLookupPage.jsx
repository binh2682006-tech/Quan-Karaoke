import { useCallback, useEffect, useMemo, useState } from 'react'
import { Link } from 'react-router-dom'
import CustomerLayout from '../../components/layout/CustomerLayout.jsx'
import { getTraCuu } from '../../api/publicApi.js'
import { Search, X, CalendarDays, GlassWater, DoorOpen, AlertCircle } from 'lucide-react'

const TABS = [
  { key: 'rooms', label: 'Danh sách phòng' },
  { key: 'prices', label: 'Bảng giá khung giờ' },
  { key: 'menu', label: 'Thực đơn dịch vụ' },
]

const STATUS_META = {
  'Trống': { dot: 'dot-trong', badge: 'badge-success' },
  'Đang hát': { dot: 'dot-dang-hat', badge: 'badge-singing' },
  'Đang dọn': { dot: 'dot-dang-don', badge: 'badge-warning' },
  'Bảo trì': { dot: 'dot-bao-tri', badge: 'badge-info' },
}

const DOT_BY_STATUS = {
  'Trống': 'dot-trong',
  'Đang hát': 'dot-dang-hat',
  'Đang dọn': 'dot-dang-don',
}

function fmtMoney(value) {
  if (value == null) return '—'
  return `${Number(value).toLocaleString('vi-VN')} đ`
}

function fmtGiaGio(value) {
  if (value == null) return '—'
  return `${Math.round(Number(value) / 1000)}k/h`
}

function includesText(value, kw) {
  return (value || '').toLowerCase().includes(kw)
}

function StatusBadge({ status }) {
  const meta = STATUS_META[status] || { badge: 'badge-info' }
  return <span className={`badge ${meta.badge}`}>{status}</span>
}

export default function HomeLookupPage() {
  const [catalog, setCatalog] = useState(null)
  const [loading, setLoading] = useState(true)
  const [refreshing, setRefreshing] = useState(false)
  const [error, setError] = useState('')
  const [keyword, setKeyword] = useState('')
  const [activeTab, setActiveTab] = useState('rooms')
  const [selectedRoom, setSelectedRoom] = useState('P01')

  const loadCatalog = useCallback(async (silent = false) => {
    if (!silent) setLoading(true)
    else setRefreshing(true)
    try {
      const data = await getTraCuu()
      setCatalog(data)
      setError('')
    } catch (err) {
      if (!silent) {
        setError(err?.response?.data?.message || 'Không tải được dữ liệu tra cứu. Vui lòng thử lại.')
      }
    } finally {
      if (!silent) setLoading(false)
      else setRefreshing(false)
    }
  }, [])

  // Tự làm mới trạng thái phòng gần như ngay lập tức: polling 8 giây + sự kiện realtime
  useEffect(() => {
    loadCatalog()
    const timer = setInterval(() => loadCatalog(true), 8000)
    const onRealtime = () => loadCatalog(true)
    window.addEventListener('realtime:refresh', onRealtime)
    return () => {
      clearInterval(timer)
      window.removeEventListener('realtime:refresh', onRealtime)
    }
  }, [loadCatalog])

  const kw = keyword.trim().toLowerCase()
  const rooms = catalog?.danhSachPhong || []
  const priceTable = catalog?.bangGiaKhungGio || []
  const services = catalog?.thucDonDichVu || []
  const stats = catalog?.thongKeNhanh || { soPhongTrong: 0, soPhongDangHat: 0, tongSoPhong: 0, soMonDangBan: 0 }

  const filteredRooms = useMemo(
    () =>
      rooms.filter(
        (r) =>
          !kw ||
          includesText(r.maPhong, kw) ||
          includesText(r.tenPhong, kw) ||
          includesText(r.tenLoaiPhong, kw) ||
          includesText(r.trangThai, kw),
      ),
    [rooms, kw],
  )

  const filteredPrices = useMemo(
    () => priceTable.filter((p) => !kw || includesText(p.tenLoaiPhong, kw)),
    [priceTable, kw],
  )

  const filteredServices = useMemo(
    () => services.filter((s) => !kw || includesText(s.tenDichVu, kw) || includesText(s.tenNhomDV, kw)),
    [services, kw],
  )

  const activeRoom = filteredRooms.find((r) => r.maPhong === selectedRoom) || filteredRooms[0]

  return (
    <CustomerLayout>
      <section className="hero-banner">
        <div>
          <h1>Không gian âm nhạc đẳng cấp tại Karaoke Xuân Huy</h1>
          <p>
            Hệ thống 10 phòng hát từ phòng Nhỏ ấm cúng đến phòng VIP âm thanh chuẩn sân khấu. Tra cứu phòng
            trống, đặt phòng và gọi dịch vụ tận phòng chỉ trong vài giây.
          </p>
          <div className="btn-group">
            <Link to="/khach-dat-phong" className="btn btn-primary">
              <CalendarDays size={16} strokeWidth={1.75} />
              Đặt phòng ngay
            </Link>
            <Link to="/khach-goi-dich-vu" className="btn btn-secondary">
              <GlassWater size={16} strokeWidth={1.75} />
              Gọi dịch vụ tại phòng
            </Link>
          </div>
        </div>
        <div className="hero-stats">
          <div className="kpi-card">
            <div className="kpi-label">Phòng đang trống</div>
            <div className="kpi-value" style={{ color: 'var(--success-text)' }}>
              {stats.soPhongTrong}/{stats.tongSoPhong}
            </div>
            <div className="kpi-meta">Sẵn sàng đón khách</div>
          </div>
          <div className="kpi-card">
            <div className="kpi-label">Đang phục vụ</div>
            <div className="kpi-value" style={{ color: 'var(--singing-text)' }}>{stats.soPhongDangHat}</div>
            <div className="kpi-meta">{stats.soMonDangBan} món trong thực đơn</div>
          </div>
        </div>
      </section>

      <section className="card">
        <div className="card-header">
          <div>
            <div className="card-title">Tra cứu phòng hát, bảng giá &amp; thực đơn</div>
            <div className="card-subtitle">
              Thông tin trạng thái phòng và đơn giá được cập nhật liên tục theo thời gian thực
            </div>
          </div>
          <div className="btn-group">
            <input
              type="text"
              placeholder="Tìm theo tên phòng, loại phòng hoặc món..."
              style={{ width: 280 }}
              value={keyword}
              onChange={(e) => setKeyword(e.target.value)}
            />
            <button
              type="button"
              className="btn btn-outline btn-sm"
              onClick={() => loadCatalog(true)}
              disabled={refreshing}
            >
              {refreshing ? 'Đang làm mới...' : '⟳ Làm mới'}
            </button>
            <button
              type="button"
              className="btn btn-outline btn-sm"
              onClick={() => setKeyword('')}
            >
              <X size={14} strokeWidth={1.75} />
              Xóa lọc
            </button>
          </div>
        </div>

        <div className="tab-bar">
          {TABS.map((t) => (
            <button
              key={t.key}
              type="button"
              className={`tab-btn ${activeTab === t.key ? 'active' : ''}`}
              onClick={() => setActiveTab(t.key)}
            >
              {t.key === 'rooms' ? `Danh sách phòng (${stats.tongSoPhong})` : t.label}
            </button>
          ))}
        </div>

        {error && (
          <div className="alert alert-danger">
            <AlertCircle size={18} strokeWidth={1.75} style={{ flexShrink: 0, marginTop: 1 }} />
            <div>{error}</div>
          </div>
        )}

        {loading ? (
          <p className="text-muted">Đang tải dữ liệu tra cứu...</p>
        ) : !error && activeTab === 'rooms' && (
          filteredRooms.length === 0 ? (
            <div className="alert alert-warning">
              <Search size={18} strokeWidth={1.75} style={{ flexShrink: 0, marginTop: 1 }} />
              <div>
                Không tìm thấy phòng phù hợp với từ khóa <strong>"{kw}"</strong>. Vui lòng thử từ khóa khác.
              </div>
            </div>
          ) : (
            <>
              <div className="legend-bar">
                <span className="legend-item"><span className="status-dot dot-trong"></span> Trống</span>
                <span className="legend-item"><span className="status-dot dot-dang-hat"></span> Đang hát</span>
                <span className="legend-item"><span className="status-dot dot-dang-don"></span> Đang dọn</span>
                <span className="legend-item"><span className="status-dot dot-bao-tri"></span> Bảo trì</span>
              </div>
              <div className="room-workspace">
                <div className="room-tile-grid room-tile-grid--3">
                  {filteredRooms.map((r) => (
                    <button
                      key={r.maPhong}
                      type="button"
                      className={`room-tile ${r.maPhong === activeRoom?.maPhong ? 'selected' : ''}`}
                      onClick={() => setSelectedRoom(r.maPhong)}
                    >
                      <div className="room-tile-top">
                        <span className="room-tile-code">{r.maPhong}</span>
                        <span className={`status-dot ${DOT_BY_STATUS[r.trangThai] || 'dot-bao-tri'}`}></span>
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
                {activeRoom && (
                  <div className="room-detail-panel">
                    <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 14 }}>
                      <div className="card-title">{activeRoom.maPhong} — {activeRoom.tenPhong}</div>
                      <StatusBadge status={activeRoom.trangThai} />
                    </div>
                    <div className="detail-kv">
                      <span className="text-muted">Loại phòng</span><strong>{activeRoom.tenLoaiPhong}</strong>
                    </div>
                    <div className="detail-kv">
                      <span className="text-muted">Sức chứa tối đa</span><strong>{activeRoom.sucChua} người</strong>
                    </div>
                    <div className="detail-kv">
                      <span className="text-muted">Giá giờ tiêu chuẩn</span><strong>{fmtMoney(activeRoom.giaTheoGio)} / giờ</strong>
                    </div>
                    <div className="detail-kv">
                      <span className="text-muted">Chính sách tính giờ</span><strong>Làm tròn theo mốc 15 phút</strong>
                    </div>
                    <div style={{ marginTop: 18 }}>
                      {activeRoom.trangThai === 'Bảo trì' ? (
                        <button type="button" className="btn btn-outline" style={{ width: '100%' }} disabled>
                          Phòng đang bảo trì
                        </button>
                      ) : (
                        <Link
                          to={`/khach-dat-phong?type=${encodeURIComponent(activeRoom.tenLoaiPhong || '')}`}
                          className="btn btn-primary"
                          style={{ width: '100%' }}
                        >
                          <CalendarDays size={16} strokeWidth={1.75} />
                          Đặt phòng loại {activeRoom.tenLoaiPhong}
                        </Link>
                      )}
                    </div>
                  </div>
                )}
              </div>
            </>
          )
        )}

        {!loading && !error && activeTab === 'prices' && (
          filteredPrices.length === 0 ? (
            <div className="alert alert-warning">
              <Search size={18} strokeWidth={1.75} style={{ flexShrink: 0, marginTop: 1 }} />
              <div>Không tìm thấy bảng giá phù hợp với từ khóa <strong>"{kw}"</strong>.</div>
            </div>
          ) : (
            <>
              <div className="table-wrap">
                <table>
                  <thead>
                    <tr>
                      <th>Loại phòng</th>
                      <th>Sức chứa</th>
                      <th className="text-right">Giờ thường (00h-17h)</th>
                      <th className="text-right">Giờ cao điểm (17h-24h)</th>
                      <th className="text-right">Cuối tuần / Lễ</th>
                    </tr>
                  </thead>
                  <tbody>
                    {filteredPrices.map((p) => (
                      <tr key={p.maLoaiPhong}>
                        <td className="fw-bold">{p.tenLoaiPhong}</td>
                        <td>{p.moTaSucChua}</td>
                        <td className="text-right">{fmtMoney(p.gioThuong)}</td>
                        <td className="text-right fw-bold" style={{ color: 'var(--accent-text)' }}>{fmtMoney(p.gioCaoDiem)}</td>
                        <td className="text-right fw-bold">{fmtMoney(p.cuoiTuan)}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
              <p className="text-muted" style={{ marginTop: 14, fontSize: 14 }}>
                * Thành viên hạng Bạc được giảm 5%, hạng Vàng giảm 10% trên tổng hóa đơn và cộng điểm tích lũy sau mỗi lần thanh toán.
              </p>
            </>
          )
        )}

        {!loading && !error && activeTab === 'menu' && (
          filteredServices.length === 0 ? (
            <div className="alert alert-warning">
              <Search size={18} strokeWidth={1.75} style={{ flexShrink: 0, marginTop: 1 }} />
              <div>Không tìm thấy món phù hợp với từ khóa <strong>"{kw}"</strong>.</div>
            </div>
          ) : (
            <div className="table-wrap">
              <table>
                <thead>
                  <tr>
                    <th>Mã</th>
                    <th>Tên món / thức uống</th>
                    <th>Nhóm</th>
                    <th className="text-right">Đơn giá</th>
                    <th>Tình trạng</th>
                  </tr>
                </thead>
                <tbody>
                  {filteredServices.map((s) => (
                    <tr key={s.maDichVu}>
                      <td className="fw-bold">{s.maDichVu}</td>
                      <td className="fw-bold">{s.tenDichVu}</td>
                      <td><span className="badge badge-purple">{s.tenNhomDV}</span></td>
                      <td className="text-right fw-bold">{fmtMoney(s.donGiaBan)}</td>
                      <td>
                        {s.conHang ? (
                          <span className="badge badge-success">Sẵn sàng phục vụ</span>
                        ) : (
                          <span className="badge badge-danger">Tạm hết hàng</span>
                        )}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )
        )}
      </section>
    </CustomerLayout>
  )
}
