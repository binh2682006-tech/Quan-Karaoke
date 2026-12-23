import { useEffect, useRef, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { Bell, CheckCheck } from 'lucide-react'
import useRealtimeSync from '../../hooks/useRealtimeSync'
import { useAuth } from '../../context/AuthContext'

const STAFF_ROUTE_BY_EVENT = {
  DAT_PHONG_MOI: '/dat-phong',
  GOI_MON_MOI: '/goi-dich-vu',
  KHIEU_NAI_MOI: '/quan-ly-khieu-nai',
  KQ_KHIEU_NAI: '/thanh-toan',
  YC_NHAP_KHO: '/quan-ly-duyet-kho',
  KQ_NHAP_KHO: '/nhap-hang',
  KQ_DAT_PHONG: '/dat-phong',
}

const CUSTOMER_ROUTE_BY_EVENT = {
  KQ_KHIEU_NAI: '/khach-lich-su',
  DAT_PHONG_MOI: '/khach-lich-su',
  GOI_MON_MOI: '/khach-goi-dich-vu',
  KQ_DAT_PHONG: '/khach-lich-su',
  PHONG_DANG_HAT: '/khach-goi-dich-vu',
  KET_THUC_PHONG: '/khach-lich-su',
}

const EVENT_LABELS = {
  DAT_PHONG_MOI: 'Đặt phòng mới',
  GOI_MON_MOI: 'Gọi món tại phòng',
  KHIEU_NAI_MOI: 'Khiếu nại hóa đơn',
  KQ_KHIEU_NAI: 'Kết quả khiếu nại',
  YC_NHAP_KHO: 'Phiếu yêu cầu nhập kho',
  KQ_NHAP_KHO: 'Kết quả duyệt kho',
  KQ_DAT_PHONG: 'Kết quả đặt phòng',
  PHONG_DANG_HAT: 'Phòng đã mở — Đang hát',
  KET_THUC_PHONG: 'Kết thúc phiên hát',
}

function routeFor(loaiSuKien, role) {
  if (role === 'KHACH_HANG') {
    return CUSTOMER_ROUTE_BY_EVENT[loaiSuKien] || '/khach-lich-su'
  }
  return STAFF_ROUTE_BY_EVENT[loaiSuKien] || '/so-do-phong'
}

function formatTime(value) {
  if (!value) return ''
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) return ''
  return date.toLocaleString('vi-VN', {
    day: '2-digit',
    month: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
  })
}

export default function NotificationBell({ tone = 'dark' }) {
  const { user } = useAuth()
  const navigate = useNavigate()
  const { unreadCount, notifications, markRead, markAllRead } = useRealtimeSync()
  const [open, setOpen] = useState(false)
  const wrapRef = useRef(null)

  useEffect(() => {
    if (!open) return undefined
    function handleClickOutside(e) {
      if (wrapRef.current && !wrapRef.current.contains(e.target)) {
        setOpen(false)
      }
    }
    document.addEventListener('mousedown', handleClickOutside)
    return () => document.removeEventListener('mousedown', handleClickOutside)
  }, [open])

  if (!user) return null

  async function handleSelect(tb) {
    if (!tb.daDoc) {
      await markRead(tb.maTB)
    }
    setOpen(false)
    navigate(routeFor(tb.loaiSuKien, user.role))
  }

  async function handleReadAll() {
    await markAllRead()
  }

  return (
    <div className="notif-wrap" ref={wrapRef}>
      <button
        type="button"
        className={`notif-btn ${tone === 'light' ? 'notif-btn-light' : ''}`}
        title="Thông báo"
        aria-label={`Thông báo, ${unreadCount} chưa đọc`}
        onClick={() => setOpen((v) => !v)}
      >
        <Bell size={18} />
        {unreadCount > 0 && <span className="notif-count">{unreadCount > 99 ? '99+' : unreadCount}</span>}
      </button>

      {open && (
        <div className="notif-dropdown">
          <div className="notif-head">
            <div className="notif-title">Thông báo</div>
            <button
              type="button"
              className="notif-readall"
              onClick={handleReadAll}
              disabled={unreadCount === 0}
            >
              <CheckCheck size={15} /> Đọc tất cả
            </button>
          </div>
          <div className="notif-list">
            {notifications.length === 0 ? (
              <div className="notif-empty">Chưa có thông báo nào.</div>
            ) : (
              notifications.map((tb) => (
                <button
                  type="button"
                  key={tb.maTB}
                  className={`notif-item ${tb.daDoc ? '' : 'unread'}`}
                  onClick={() => handleSelect(tb)}
                >
                  <div className="notif-item-top">
                    <span className="notif-tag">{EVENT_LABELS[tb.loaiSuKien] || tb.loaiSuKien}</span>
                    <span className="notif-time">{formatTime(tb.thoiGian)}</span>
                  </div>
                  <div className="notif-content">{tb.noiDung}</div>
                  {tb.maThamChieu && <div className="notif-ref">Mã: {tb.maThamChieu}</div>}
                </button>
              ))
            )}
          </div>
        </div>
      )}
    </div>
  )
}
