/**
 * Skeleton tải dữ liệu theo tông Cosmic Navy.
 * Dùng: <Skeleton width={120} height={14} /> hoặc các khối dựng sẵn bên dưới.
 */

export function Skeleton({ width = '100%', height = 14, radius = 8, className = '', style }) {
  return (
    <span
      className={`skeleton ${className}`.trim()}
      style={{ width, height, borderRadius: radius, ...style }}
      aria-hidden="true"
    />
  )
}

export function SkeletonRoomCard() {
  return (
    <div className="room-tile skeleton-tile" aria-hidden="true">
      <div className="skeleton-row">
        <Skeleton width={46} height={16} />
        <Skeleton width={10} height={10} radius={999} />
      </div>
      <Skeleton width="70%" height={14} />
      <Skeleton width={72} height={22} radius={999} />
      <div className="skeleton-row">
        <Skeleton width="55%" height={11} />
        <Skeleton width={40} height={11} />
      </div>
    </div>
  )
}

export function SkeletonRoomGrid({ count = 6 }) {
  return (
    <div className="room-tile-grid room-tile-grid--3" aria-hidden="true">
      {Array.from({ length: count }, (_, i) => (
        <SkeletonRoomCard key={i} />
      ))}
    </div>
  )
}

export function SkeletonTableRows({ rows = 5, cols = 4 }) {
  return (
    <>
      {Array.from({ length: rows }, (_, r) => (
        <tr key={r} aria-hidden="true">
          {Array.from({ length: cols }, (_, c) => (
            <td key={c}>
              <Skeleton width={c === 0 ? '55%' : '80%'} height={12} />
            </td>
          ))}
        </tr>
      ))}
    </>
  )
}

export function SkeletonKpiCard() {
  return (
    <div className="card skeleton-kpi" aria-hidden="true">
      <Skeleton width="45%" height={12} />
      <Skeleton width="60%" height={26} />
      <Skeleton width="35%" height={11} />
    </div>
  )
}

export function SkeletonKpiGrid({ count = 4 }) {
  return (
    <div className="kpi-grid" aria-hidden="true">
      {Array.from({ length: count }, (_, i) => (
        <SkeletonKpiCard key={i} />
      ))}
    </div>
  )
}

export default Skeleton
