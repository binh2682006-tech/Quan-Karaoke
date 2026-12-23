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

const SHORT_LABEL = {
  AVAIL: 'Khả dụng',
  SINGING: 'Đang hát',
  CONFLICT: 'Trùng lịch',
}

function nhanNgan(room) {
  if (SHORT_LABEL[room.maMau]) return SHORT_LABEL[room.maMau]
  const label = String(room.nhanTrangThai || '')
  const lower = label.toLowerCase()
  if (lower.includes('bảo trì')) return 'Bảo trì'
  if (lower.includes('thiếu chỗ')) return 'Thiếu chỗ'
  if (lower.includes('khác loại')) return 'Khác loại'
  return label || 'Bảo trì'
}

function badgeClass(room, nhan) {
  if (room.maMau === 'AVAIL') return 'badge badge-success'
  if (room.maMau === 'SINGING') return 'badge badge-singing'
  if (room.maMau === 'CONFLICT') return 'badge badge-warning'
  if (String(nhan).toLowerCase().includes('bảo trì')) return 'badge badge-info'
  return 'badge badge-danger'
}

function fmtGiaGio(value) {
  return `${Math.round(Number(value || 0) / 1000)}k/h`
}

/**
 * Lưới 10 ô phòng tô màu theo trạng thái khả dụng của khung giờ đang chọn.
 * Mỗi thẻ chỉ gồm 3 tầng: mã phòng + chấm trạng thái / tên phòng + nhãn / loại + giá.
 * Lý do chi tiết hiển thị qua tooltip và dòng trạng thái khi chọn phòng.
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
        <div className="grid-slot-rooms">
          {rooms.map((r) => {
            const tileClass = TILE_CLASS[r.maMau] || 'tile-maint'
            const dotClass = DOT_CLASS[r.maMau] || 'dot-bao-tri'
            const selected = r.maPhong === selectedMaPhong
            const nhan = nhanNgan(r)
            const tooltip = r.lyDoChiTiet ? `${nhan} — ${r.lyDoChiTiet}` : nhan
            return (
              <button
                key={r.maPhong}
                type="button"
                className={`room-tile ${tileClass} ${selected ? 'selected' : ''}`}
                onClick={() => onSelect && onSelect(r)}
                title={tooltip}
              >
                <div className="room-tile-top">
                  <span className="room-tile-code">{r.maPhong}</span>
                  <span className={`status-dot ${dotClass}`}></span>
                </div>
                <div className="room-tile-row">
                  <span className="room-tile-name">{r.tenPhong}</span>
                  <span className={badgeClass(r, nhan)}>{nhan}</span>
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
