import { Link, NavLink, useLocation } from 'react-router-dom'
import { useAuth, ROLE_LABELS } from '../../context/AuthContext'
import NotificationBell from '../common/NotificationBell.jsx'
import { User, LogOut, Mic, Phone, Clock, MapPin } from 'lucide-react'

const CUSTOMER_NAV = [
  { to: '/', label: 'Trang chủ', end: true },
  { to: '/khach-dat-phong', label: 'Đặt phòng' },
  { to: '/khach-goi-dich-vu', label: 'Gọi dịch vụ' },
  { to: '/khach-lich-su', label: 'Phiếu của tôi' },
]

export default function CustomerLayout({ children, requireCustomer = false, fullBleed = false }) {
  const { user, isCustomer, isInternal, dangXuat } = useAuth()
  const location = useLocation()

  async function handleLogout() {
    await dangXuat()
    window.location.href = '/'
  }

  let authActions
  if (isCustomer) {
    authActions = (
      <div className="customer-auth-slot">
        <NotificationBell tone="light" />
        <Link to="/khach-lich-su" className="badge badge-purple" style={{ padding: '6px 12px', gap: 6 }}>
          <User size={14} strokeWidth={1.75} />
          <span>{user.hoTen}</span>
        </Link>
        <button type="button" className="btn btn-outline btn-sm btn-pill" onClick={handleLogout} title="Đăng xuất">
          <LogOut size={14} strokeWidth={1.75} />
          <span>Đăng xuất</span>
        </button>
      </div>
    )
  } else if (isInternal) {
    authActions = (
      <div className="customer-auth-slot">
        <Link to={user.defaultHome || '/so-do-phong'} className="btn btn-primary btn-sm btn-pill">
          Trang {ROLE_LABELS[user.role]}
        </Link>
        <button type="button" className="btn btn-outline btn-sm btn-pill" onClick={handleLogout}>
          Đăng xuất
        </button>
      </div>
    )
  } else {
    authActions = (
      <div className="customer-auth-slot">
        <Link to="/dang-nhap?tab=staff" className="c-nav-link" style={{ fontSize: 13 }}>
          Nội bộ
        </Link>
        <Link to="/dang-nhap" className="btn btn-primary btn-sm btn-pill">
          <User size={14} strokeWidth={1.75} />
          <span>Đăng nhập</span>
        </Link>
      </div>
    )
  }

  const blocked = requireCustomer && !isCustomer

  return (
    <div className="customer-shell">
      <header className="customer-header">
        <div className="customer-header-inner">
          <Link to="/" className="customer-brand">
            <div className="brand-logo" style={{ width: 34, height: 34, fontSize: 13, borderRadius: 9 }}>XH</div>
            <div className="brand-title" style={{ fontSize: 15.5, letterSpacing: '-0.01em' }}>
              Xuân<span style={{ color: 'var(--accent)' }}>Huy</span>
            </div>
          </Link>
          <nav className="customer-nav" aria-label="Điều hướng khách hàng">
            {CUSTOMER_NAV.map((item) => (
              <NavLink
                key={item.to}
                to={item.to}
                end={item.end}
                className={({ isActive }) => `c-nav-link ${isActive ? 'active' : ''}`}
              >
                {item.label}
              </NavLink>
            ))}
          </nav>
          {authActions}
        </div>
      </header>
      <main className={fullBleed && !blocked ? 'customer-main--bleed' : 'customer-main'}>
        {blocked ? (
          <div className="card access-denied" style={{ maxWidth: 560, margin: '48px auto' }}>
            <div style={{ marginBottom: 12, color: 'var(--accent)' }}>
              <Mic size={40} strokeWidth={1.5} />
            </div>
            <h2 style={{ marginBottom: 8 }}>Đăng nhập tài khoản khách hàng để tiếp tục</h2>
            <p className="text-muted" style={{ marginBottom: 22 }}>
              Đăng nhập hoặc đăng ký nhanh bằng số điện thoại để đặt phòng, gọi dịch vụ và tích điểm thành viên.
            </p>
            <div className="btn-group" style={{ justifyContent: 'center' }}>
              <Link
                to={`/dang-nhap?next=${encodeURIComponent(location.pathname + location.search)}`}
                className="btn btn-primary btn-pill"
              >
                Đăng nhập / Đăng ký
              </Link>
              <Link to="/" className="btn btn-outline btn-pill">Quay lại trang chủ</Link>
            </div>
          </div>
        ) : (
          children
        )}
      </main>

      <footer className="footer-shell no-print">
        <div className="footer-shell-inner">
          <div className="footer-brand-block">
            <Link to="/" className="footer-brand-row">
              <div className="brand-logo" style={{ width: 34, height: 34, fontSize: 13, borderRadius: 9 }}>XH</div>
              <span className="brand-title" style={{ fontSize: 15.5, letterSpacing: '-0.01em' }}>
                Xuân<span style={{ color: 'var(--accent)' }}>Huy</span>
              </span>
            </Link>
            <p className="footer-tagline">
              Karaoke Xuân Huy — 10 phòng hát từ ấm cúng đến VIP, âm thanh chuẩn sân khấu,
              phục vụ tận phòng và tích điểm thành viên minh bạch.
            </p>
          </div>

          <div className="footer-col">
            <h3>Liên hệ</h3>
            <ul className="footer-list">
              <li>
                <Phone size={14} strokeWidth={1.75} />
                <span>Hotline: <strong>1900 6868</strong></span>
              </li>
              <li>
                <Clock size={14} strokeWidth={1.75} />
                <span>Mở cửa 24/7 (00:00 – 24:00)</span>
              </li>
              <li>
                <MapPin size={14} strokeWidth={1.75} />
                <span>Karaoke Xuân Huy</span>
              </li>
            </ul>
          </div>

          <div className="footer-col">
            <h3>Liên kết nhanh</h3>
            <ul className="footer-list">
              {CUSTOMER_NAV.map((item) => (
                <li key={item.to}>
                  <Link to={item.to}>{item.label}</Link>
                </li>
              ))}
            </ul>
          </div>
        </div>

        <div className="footer-bottom">
          <span>© 2026 Karaoke Xuân Huy. Tất cả quyền được bảo lưu.</span>
          <span>Hotline 1900 6868 • Mở cửa 24/7</span>
        </div>
      </footer>
    </div>
  )
}
