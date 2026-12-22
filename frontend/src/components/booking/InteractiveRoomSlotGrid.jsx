const TILE_CLASS = {
  AVAIL: 'tile-avail',
  SINGING: 'tile-singing',
  CONFLICT: 'tile-conflict',
  MAINT: 'tile-maint',
}

const DOT_CLASS = {
  AVAIL: 'dot-trong',
  SINGING: 'dot-dang-hat',
  CONFLICT: 'dot-dang-don',
  MAINT: 'dot-bao-tri',
}

function badgeClass(room) {
  if (room.maMau === 'AVAIL') return 'badge badge-success'
  if (room.maMau === 'SINGING') return 'badge badge-singing'
  if (room.maMau === 'CONFLICT') return 'badge badge-warning'
  const label = String(room.nhanTrangThai || '')
  if (label.includes('bảo trì')) return 'badge badge-info'
  return 'badge badge-danger'
}

function fmtGiaGio(value) {
  return `${Math.round(Number(value || 0) / 1000)}k/h`
}

/**
 * Lưới 10 ô phòng tô màu theo trạng thái khả dụng của khung giờ đang chọn.
 * Click vào ô phòng để chọn; phòng không khả dụng sẽ báo lý do qua onSelect.
 */
export default function InteractiveRoomSlotGrid({
  rooms = [],
  loading = false,
  selectedMaPhong = '',
  onSelect,
}) {
  const availCount = rooms.filter((r) => r.khaDung).length

  return (
    <div className="card" style={{ marginBottom: 0 }}>
      <div className="card-header">
        <div>
          <div className="card-title">Lưới trạng thái 10 phòng theo khung giờ chọn</div>
          <div className="card-subtitle">
            Nhấn trực tiếp vào một ô phòng màu xanh lá để chọn phòng lập phiếu
          </div>
        </div>
        <span className="badge badge-success">{availCount} / {rooms.length} phòng khả dụng</span>
      </div>

      <div className="legend-bar">
        <span className="legend-item"><span className="status-dot dot-trong"></span> Khả dụng (nhấn để chọn)</span>
        <span className="legend-item"><span className="status-dot dot-dang-hat"></span> Đang có khách hát</span>
        <span className="legend-item"><span className="status-dot dot-dang-don"></span> Trùng lịch đặt</span>
        <span className="legend-item"><span className="status-dot dot-bao-tri"></span> Bảo trì / Thiếu sức chứa</span>
      </div>

      {loading && rooms.length === 0 ? (
        <div className="text-muted" style={{ padding: '24px 0', textAlign: 'center' }}>
          Đang đánh giá trạng thái 10 phòng...
        </div>
      ) : rooms.length === 0 ? (
        <div className="text-muted" style={{ padding: '24px 0', textAlign: 'center' }}>
          Chưa có dữ liệu lưới phòng.
        </div>
      ) : (
        <div className="room-tile-grid">
          {rooms.map((r) => {
            const tileClass = TILE_CLASS[r.maMau] || 'tile-maint'
            const dotClass = DOT_CLASS[r.maMau] || 'dot-bao-tri'
            const selected = r.maPhong === selectedMaPhong
            return (
              <button
                key={r.maPhong}
                type="button"
                className={`room-tile ${tileClass} ${selected ? 'selected' : ''}`}
                onClick={() => onSelect && onSelect(r)}
                title={r.lyDoChiTiet || r.nhanTrangThai}
              >
                <div className="room-tile-top">
                  <span className="room-tile-code">{r.maPhong}</span>
                  <span className={`status-dot ${dotClass}`}></span>
                </div>
                <div className="room-tile-name">{r.tenPhong}</div>
                <div><span className={badgeClass(r)}>{r.nhanTrangThai}</span></div>
                <div className="meta-sub" style={{ color: 'var(--text-muted)', fontSize: 12.5 }}>
                  {r.lyDoChiTiet}
                </div>
                <div className="room-tile-meta">
                  <span>{r.loaiPhong} • {r.sucChua} ng</span>
                  <span>{fmtGiaGio(r.giaTheoGio)}</span>
                </div>
              </button>
            )
          })}
        </div>
      )}
    </div>
  )
}
