import { Link, NavLink } from 'react-router-dom'
import { useAuth, ROLE_LABELS } from '../../context/AuthContext'
import NotificationBell from '../common/NotificationBell.jsx'

export default function InternalLayout({ title, subtitle, allowedRoles, children }) {
  const { user, loading, navGroups, badges, dangXuat, switchDemoRole } = useAuth()

  if (loading) {
    return (
      <div className="login-page">
        <div className="text-muted">Đang tải phiên đăng nhập...</div>
      </div>
    )
  }

  if (!user || !(user.role === 'NHAN_VIEN' || user.role === 'QUAN_LY')) {
    window.location.href = '/dang-nhap?tab=staff'
    return null
  }

  const initials = (user.hoTen || 'NV').trim().split(' ').slice(-1)[0][0].toUpperCase()
  const denied = allowedRoles && !allowedRoles.includes(user.role)

  async function handleLogout() {
    await dangXuat()
    window.location.href = '/dang-nhap?tab=staff'
  }

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <div className="sidebar-brand">
          <div className="brand-logo">XH</div>
          <div>
            <div className="brand-title">Karaoke Xuân Huy</div>
            <div className="brand-sub">Cổng Quản lý Nội bộ</div>
          </div>
        </div>
        <nav className="sidebar-nav">
          {navGroups.map((group) => (
            <div className="nav-group" key={group.maNhomCN}>
              <div className="nav-group-title">
                <span>{group.title}</span>
                <span className="nav-group-badge">{group.badge}</span>
              </div>
              {group.items.map((item) => {
                const cnt = item.badgeKey ? badges[item.badgeKey] || 0 : 0
                return (
                  <NavLink
                    key={item.maCN}
                    to={item.duongDanUrl}
                    className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`}
                  >
                    <span className="nav-icon">{item.icon}</span>
                    <span>{item.tenMenu}</span>
                    {cnt > 0 && <span className="nav-count">{cnt}</span>}
                  </NavLink>
                )
              })}
            </div>
          ))}
        </nav>
        <div className="sidebar-footer">
          <div className="user-pill">
            <div className="user-avatar">{initials}</div>
            <div>
              <div className="user-name">{user.hoTen}</div>
              <div className="user-role">{ROLE_LABELS[user.role] || user.role}</div>
            </div>
          </div>
          <div className="btn-group">
            <Link to="/" className="btn btn-outline btn-sm" style={{ flex: 1 }}>Trang khách</Link>
            <button type="button" className="btn btn-outline btn-sm" style={{ flex: 1 }} onClick={handleLogout}>
              Đăng xuất
            </button>
          </div>
        </div>
      </aside>

      <div className="main-wrap">
        <header className="topbar">
          <div className="topbar-left">
            <h1>{title}</h1>
            <div className="page-desc">{subtitle || ''}</div>
          </div>
          <div className="topbar-right">
            <NotificationBell />
            <select
              className="quick-switch"
              title="Chuyển tài khoản làm việc"
              value=""
              onChange={(e) => {
                if (e.target.value) switchDemoRole(e.target.value)
              }}
            >
              <option value="">⇄ Chuyển vai trò</option>
              <option value="KHACH_HANG">Khách hàng (Cổng đặt phòng)</option>
              <option value="NHAN_VIEN">Nhân viên (Vận hành)</option>
              <option value="QUAN_LY">Quản lý (Phê duyệt &amp; QT)</option>
            </select>
          </div>
        </header>

        <main className="content">
          {denied ? (
            <div className="card access-denied">
              <div style={{ fontSize: 42, marginBottom: 10 }}>🔒</div>
              <h2 style={{ marginBottom: 8 }}>
                Chức năng không thuộc phạm vi vai trò {ROLE_LABELS[user.role]}
              </h2>
              <p className="text-muted" style={{ marginBottom: 18 }}>
                Tài khoản <strong>{ROLE_LABELS[user.role]}</strong> không trực tiếp thực hiện nghiệp vụ tại mục{' '}
                <strong>{title}</strong>.
              </p>
              <div className="btn-group" style={{ justifyContent: 'center' }}>
                <Link to={user.defaultHome || '/so-do-phong'} className="btn btn-primary">
                  Về trang làm việc của {ROLE_LABELS[user.role]}
                </Link>
              </div>
            </div>
          ) : (
            children
          )}
        </main>
      </div>
    </div>
  )
}
