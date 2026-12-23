import { useEffect, useState } from 'react'
import { Link, useNavigate, useSearchParams } from 'react-router-dom'
import { login, registerCustomer } from '../../api/authApi'
import { useAuth } from '../../context/AuthContext'
import { AlertCircle, CheckCircle2, Info, WifiOff } from 'lucide-react'

const TABS = [
  { id: 'cus-login', label: 'Khách hàng' },
  { id: 'cus-reg', label: 'Đăng ký mới' },
  { id: 'staff', label: 'Nội bộ' },
]

function Alert({ type, children }) {
  if (!children) return null
  const Icon = type === 'danger' ? AlertCircle : type === 'warning' ? AlertCircle : type === 'success' ? CheckCircle2 : Info
  return (
    <div className={`alert alert-${type}`}>
      <Icon size={18} strokeWidth={1.75} style={{ flexShrink: 0, marginTop: 1 }} />
      <div>{children}</div>
    </div>
  )
}

export default function LoginPage() {
  const navigate = useNavigate()
  const { applyAuth } = useAuth()
  const [searchParams] = useSearchParams()
  const nextUrl = searchParams.get('next')

  const [tab, setTab] = useState(() => (searchParams.get('tab') === 'staff' ? 'staff' : 'cus-login'))
  const [alert, setAlert] = useState(null)
  const [busy, setBusy] = useState(false)

  // Tab Khách hàng
  const [phone, setPhone] = useState('')
  const [pass, setPass] = useState('')

  // Tab Đăng ký mới
  const [rPhone, setRPhone] = useState('')
  const [rName, setRName] = useState('')
  const [rEmail, setREmail] = useState('')
  const [rPass, setRPass] = useState('')

  // Tab Nội bộ
  const [staffUser, setStaffUser] = useState('')
  const [staffPass, setStaffPass] = useState('')

  useEffect(() => {
    if (searchParams.get('tab') === 'staff') setTab('staff')
  }, [searchParams])

  function changeTab(id) {
    setTab(id)
    setAlert(null)
  }

  function errorMessage(err, fallback) {
    if (!err?.response) {
      return 'Không kết nối được máy chủ. Kiểm tra backend đang chạy và cấu hình CORS.'
    }
    return err?.response?.data?.message || fallback
  }

  async function finish(auth, fallbackTarget) {
    await applyAuth(auth)
    const target = nextUrl || fallbackTarget
    navigate(target, { replace: true })
  }

  async function handleCustomerLogin(e) {
    e.preventDefault()
    setAlert(null)
    const username = phone.replace(/\s+/g, '').trim()
    const password = pass.trim()
    if (!username || !password) {
      setAlert({ type: 'danger', text: 'Vui lòng nhập đầy đủ số điện thoại và mật khẩu.' })
      return
    }
    setBusy(true)
    try {
      const auth = await login({ username, password, portal: 'CUSTOMER' })
      await finish(auth, '/khach-dat-phong')
    } catch (err) {
      setAlert({ type: 'danger', text: errorMessage(err, 'Số điện thoại hoặc mật khẩu không chính xác.') })
    } finally {
      setBusy(false)
    }
  }

  async function handleRegister(e) {
    e.preventDefault()
    setAlert(null)
    const soDienThoai = rPhone.replace(/\s+/g, '').trim()
    const hoTen = rName.trim()
    const email = rEmail.trim()
    const matKhau = rPass.trim()
    if (!soDienThoai || !hoTen || !matKhau) {
      setAlert({ type: 'danger', text: 'Vui lòng nhập đầy đủ số điện thoại, họ tên và mật khẩu.' })
      return
    }
    if (!/^0[0-9]{9}$/.test(soDienThoai)) {
      setAlert({ type: 'danger', text: 'Số điện thoại không hợp lệ (cần bắt đầu bằng số 0 và gồm đúng 10 chữ số).' })
      return
    }
    if (matKhau.length < 6) {
      setAlert({ type: 'danger', text: 'Mật khẩu cần tối thiểu 6 ký tự.' })
      return
    }
    setBusy(true)
    try {
      const auth = await registerCustomer({ soDienThoai, hoTen, email, matKhau })
      await finish(auth, '/khach-dat-phong')
    } catch (err) {
      const text = errorMessage(err, 'Không thể đăng ký tài khoản. Vui lòng thử lại.')
      setAlert({ type: text.includes('đã có tài khoản') ? 'warning' : 'danger', text })
    } finally {
      setBusy(false)
    }
  }

  async function handleStaffLogin(e) {
    e.preventDefault()
    setAlert(null)
    const username = staffUser.trim().toLowerCase()
    const password = staffPass.trim()
    if (!username || !password) {
      setAlert({ type: 'danger', text: 'Vui lòng nhập đầy đủ tên đăng nhập và mật khẩu.' })
      return
    }
    setBusy(true)
    try {
      const auth = await login({ username, password, portal: 'INTERNAL' })
      await finish(auth, auth.defaultHome || '/so-do-phong')
    } catch (err) {
      setAlert({ type: 'danger', text: errorMessage(err, 'Tên đăng nhập hoặc mật khẩu nội bộ không chính xác.') })
    } finally {
      setBusy(false)
    }
  }

  function fillCustomer(p) {
    setPhone(p)
    setPass('123456')
  }

  function fillStaff(u) {
    setStaffUser(u)
    setStaffPass('123456')
  }

  return (
    <div className="login-page">
      <div className="login-shell">
        {/* Cột giới thiệu */}
        <div className="login-hero">
          <div>
            <Link to="/" className="customer-brand" style={{ marginBottom: 26 }}>
              <div className="brand-logo" style={{ width: 46, height: 46, fontSize: 18 }}>XH</div>
              <div>
                <div style={{ fontSize: 21, fontWeight: 700, color: '#fff' }}>KARAOKE XUÂN HUY</div>
                <div style={{ fontSize: 14, color: 'var(--text-muted)' }}>Hệ thống Đặt phòng &amp; Quản lý</div>
              </div>
            </Link>

            <h2 style={{ fontSize: 24, lineHeight: 1.35, marginBottom: 12, color: '#fff' }}>
              Trải nghiệm đặt phòng &amp; phục vụ nhanh chóng
            </h2>
            <p className="text-muted" style={{ marginBottom: 22 }}>
              Khách hàng đăng nhập bằng số điện thoại để đặt phòng, gọi món tận phòng và tích điểm thành viên.
              Nhân viên và Quản lý truy cập cổng điều hành nội bộ.
            </p>

            <Link to="/" className="btn btn-outline" style={{ width: '100%' }}>
              ← Quay về trang Tra cứu &amp; Bảng giá
            </Link>
          </div>

          <div style={{ marginTop: 26, fontSize: 13.5, color: 'var(--text-dim)', borderTop: '1px solid var(--border)', paddingTop: 14 }}>
            © 2026 Karaoke Xuân Huy • Hotline: 1900 6868
          </div>
        </div>

        {/* Cột đăng nhập / đăng ký */}
        <div className="login-form-pane">
          <div className="tab-bar" style={{ marginBottom: 20 }}>
            {TABS.map((t) => (
              <button
                key={t.id}
                type="button"
                className={`tab-btn ${tab === t.id ? 'active' : ''}`}
                onClick={() => changeTab(t.id)}
              >
                {t.label}
              </button>
            ))}
          </div>

          <Alert type={alert?.type}>{alert?.text}</Alert>

          {/* Tab 1: Khách hàng đăng nhập */}
          {tab === 'cus-login' && (
            <form onSubmit={handleCustomerLogin} noValidate>
              <div className="form-group">
                <label htmlFor="c-phone">Số điện thoại <span className="req">*</span></label>
                <input
                  id="c-phone"
                  type="text"
                  placeholder="Nhập số điện thoại đã đăng ký"
                  value={phone}
                  onChange={(e) => setPhone(e.target.value)}
                />
              </div>
              <div className="form-group">
                <label htmlFor="c-pass">Mật khẩu <span className="req">*</span></label>
                <input
                  id="c-pass"
                  type="password"
                  placeholder="Nhập mật khẩu"
                  value={pass}
                  onChange={(e) => setPass(e.target.value)}
                />
              </div>
              <button type="submit" className="btn btn-primary" style={{ width: '100%' }} disabled={busy}>
                {busy ? 'Đang đăng nhập...' : 'Đăng nhập'}
              </button>

              <div style={{ marginTop: 14 }}>
                <div style={{ fontSize: 12.5, color: 'var(--text-dim)', marginBottom: 6 }}>
                  Tài khoản khách hàng có sẵn
                </div>
                <div className="btn-group">
                  <button type="button" className="btn btn-outline btn-sm" onClick={() => fillCustomer('0988123456')}>
                    Mai Giang Đông Gun (Vàng)
                  </button>
                  <button type="button" className="btn btn-outline btn-sm" onClick={() => fillCustomer('0912345678')}>
                    Nguyễn Phương Bình (Bạc)
                  </button>
                </div>
              </div>
            </form>
          )}

          {/* Tab 2: Đăng ký mới */}
          {tab === 'cus-reg' && (
            <form onSubmit={handleRegister} noValidate>
              <div className="form-group">
                <label htmlFor="r-phone">Số điện thoại <span className="req">*</span></label>
                <input
                  id="r-phone"
                  type="text"
                  placeholder="VD: 0901234567"
                  value={rPhone}
                  onChange={(e) => setRPhone(e.target.value)}
                />
              </div>
              <div className="form-group">
                <label htmlFor="r-name">Họ và tên <span className="req">*</span></label>
                <input
                  id="r-name"
                  type="text"
                  placeholder="Nhập họ tên của bạn"
                  value={rName}
                  onChange={(e) => setRName(e.target.value)}
                />
              </div>
              <div className="form-group">
                <label htmlFor="r-email">Email nhận thông báo</label>
                <input
                  id="r-email"
                  type="email"
                  placeholder="VD: tenban@gmail.com"
                  value={rEmail}
                  onChange={(e) => setREmail(e.target.value)}
                />
              </div>
              <div className="form-group">
                <label htmlFor="r-pass">Mật khẩu <span className="req">*</span></label>
                <input
                  id="r-pass"
                  type="password"
                  placeholder="Tối thiểu 6 ký tự"
                  value={rPass}
                  onChange={(e) => setRPass(e.target.value)}
                />
              </div>
              <button type="submit" className="btn btn-primary" style={{ width: '100%' }} disabled={busy}>
                {busy ? 'Đang tạo tài khoản...' : 'Tạo tài khoản & Đăng nhập'}
              </button>
            </form>
          )}

          {/* Tab 3: Nội bộ */}
          {tab === 'staff' && (
            <form onSubmit={handleStaffLogin} noValidate>
              <div className="form-group">
                <label htmlFor="s-user">Tên đăng nhập nhân sự <span className="req">*</span></label>
                <input
                  id="s-user"
                  type="text"
                  placeholder="Nhập tên đăng nhập"
                  value={staffUser}
                  onChange={(e) => setStaffUser(e.target.value)}
                />
              </div>
              <div className="form-group">
                <label htmlFor="s-pass">Mật khẩu <span className="req">*</span></label>
                <input
                  id="s-pass"
                  type="password"
                  placeholder="Nhập mật khẩu"
                  value={staffPass}
                  onChange={(e) => setStaffPass(e.target.value)}
                />
              </div>
              <button type="submit" className="btn btn-primary" style={{ width: '100%' }} disabled={busy}>
                {busy ? 'Đang đăng nhập...' : 'Đăng nhập cổng nội bộ'}
              </button>

              <div style={{ marginTop: 14 }}>
                <div style={{ fontSize: 12.5, color: 'var(--text-dim)', marginBottom: 6 }}>
                  Đăng nhập nhanh theo vai trò
                </div>
                <div className="btn-group">
                  <button type="button" className="btn btn-outline btn-sm" onClick={() => fillStaff('nhanvien')}>
                    Nhân viên
                  </button>
                  <button type="button" className="btn btn-outline btn-sm" onClick={() => fillStaff('quanly')}>
                    Quản lý
                  </button>
                </div>
              </div>
            </form>
          )}
        </div>
      </div>
    </div>
  )
}
