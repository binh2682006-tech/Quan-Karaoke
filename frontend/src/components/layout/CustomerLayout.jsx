import { Link, NavLink, useLocation } from 'react-router-dom'
import { useAuth, ROLE_LABELS } from '../../context/AuthContext'
import NotificationBell from '../common/NotificationBell.jsx'
import { User, LogOut, Mic } from 'lucide-react'

const CUSTOMER_NAV = [
  { to: '/', label: 'Tra cứu & Bảng giá', end: true },
  { to: '/khach-dat-phong', label: 'Đặt phòng' },
  { to: '/khach-goi-dich-vu', label: 'Gọi dịch vụ' },
  { to: '/khach-lich-su', label: 'Phiếu của tôi' },
]

export default function CustomerLayout({ children, requireCustomer = false }) {
  const { user, isCustomer, isInternal, dangXuat } = useAuth()
  const location = useLocation()

  async function handleLogout() {
    await dangXuat()
    window.location.href = '/'
  }

  let authActions
  if (isCustomer) {
    authActions = (
      <div className="btn-group">
        <NotificationBell tone="light" />
        <Link to="/khach-lich-su" className="badge badge-purple" style={{ padding: '6px 10px', gap: 6 }}>
          <User size={14} strokeWidth={1.75} />
          {user.hoTen} • Hạng {user.hangThanhVien || 'Thường'}
        </Link>
        <button type="button" className="btn btn-outline btn-sm" onClick={handleLogout}>
          <LogOut size={14} strokeWidth={1.75} />
          Đăng xuất
        </button>
      </div>
    )
  } else if (isInternal) {
    authActions = (
      <div className="btn-group">
        <Link to={user.defaultHome || '/so-do-phong'} className="btn btn-primary btn-sm">
          Vào trang {ROLE_LABELS[user.role]}
        </Link>
        <button type="button" className="btn btn-outline btn-sm" onClick={handleLogout}>
          Đăng xuất
        </button>
      </div>
    )
  } else {
    authActions = (
      <div className="btn-group">
        <Link to="/dang-nhap" className="btn btn-primary btn-sm">Đăng nhập / Đăng ký</Link>
        <Link to="/dang-nhap?tab=staff" className="btn btn-outline btn-sm">Nội bộ</Link>
      </div>
    )
  }

  const blocked = requireCustomer && !isCustomer

  return (
    <>
      <header className="customer-header">
        <div className="customer-header-inner">
          <Link to="/" className="customer-brand">
            <div className="brand-logo">XH</div>
            <div>
              <div className="brand-title">Karaoke Xuân Huy</div>
              <div className="brand-sub">Đặt phòng &amp; Phục vụ tận phòng</div>
            </div>
          </Link>
          <nav className="customer-nav">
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
      <main className="customer-main">
        {blocked ? (
          <div className="card access-denied" style={{ maxWidth: 600, margin: '40px auto' }}>
            <div style={{ marginBottom: 10, color: 'var(--text-dim)' }}>
              <Mic size={40} strokeWidth={1.5} />
            </div>
            <h2 style={{ marginBottom: 8 }}>Đăng nhập tài khoản khách hàng để tiếp tục</h2>
            <p className="text-muted" style={{ marginBottom: 20 }}>
              Vui lòng đăng nhập hoặc đăng ký nhanh bằng số điện thoại để đặt phòng, gọi dịch vụ và tích điểm thành viên.
            </p>
            <div className="btn-group" style={{ justifyContent: 'center' }}>
              <Link
                to={`/dang-nhap?next=${encodeURIComponent(location.pathname + location.search)}`}
                className="btn btn-primary"
              >
                Đăng nhập / Đăng ký ngay
              </Link>
              <Link to="/" className="btn btn-outline">Quay lại trang chủ</Link>
            </div>
          </div>
        ) : (
          children
        )}
      </main>
    </>
  )
}