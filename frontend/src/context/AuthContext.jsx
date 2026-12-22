import { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react'
import { clearSession, getMe, getStoredSession, login, logout as apiLogout, saveSession } from '../api/authApi'
import { TOKEN_KEY } from '../api/axiosClient'
import { getMenuMe } from '../api/menuApi'

const AuthContext = createContext(null)

export const ROLE_LABELS = {
  KHACH_HANG: 'Khách hàng',
  NHAN_VIEN: 'Nhân viên',
  QUAN_LY: 'Quản lý',
}

const DEMO_ACCOUNTS = {
  KHACH_HANG: { username: '0988123456', password: '123456', portal: 'CUSTOMER' },
  NHAN_VIEN: { username: 'nhanvien', password: '123456', portal: 'INTERNAL' },
  QUAN_LY: { username: 'quanly', password: '123456', portal: 'INTERNAL' },
}

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => getStoredSession())
  const [navGroups, setNavGroups] = useState([])
  const [readOnly, setReadOnly] = useState({})
  const [badges, setBadges] = useState({
    pendingBookings: 0,
    pendingOrders: 0,
    pendingComplaints: 0,
    pendingImports: 0,
  })
  const [loading, setLoading] = useState(() => !!localStorage.getItem(TOKEN_KEY))

  const isInternal = user && (user.role === 'NHAN_VIEN' || user.role === 'QUAN_LY')
  const isCustomer = user && user.role === 'KHACH_HANG'

  const updateBadges = useCallback((next) => {
    if (!next) return
    setBadges((prev) => ({ ...prev, ...next }))
  }, [])

  const loadMenu = useCallback(async () => {
    try {
      const menu = await getMenuMe()
      setNavGroups(menu.navGroups || [])
      setReadOnly(menu.readOnly || {})
      updateBadges(menu.badges)
    } catch {
      setNavGroups([])
      setReadOnly({})
    }
  }, [updateBadges])

  useEffect(() => {
    let active = true
    async function init() {
      const token = localStorage.getItem(TOKEN_KEY)
      if (!token) {
        setLoading(false)
        return
      }
      try {
        const me = await getMe()
        if (!active) return
        saveSession(me)
        setUser(me)
        if (me.role === 'NHAN_VIEN' || me.role === 'QUAN_LY') {
          await loadMenu()
        }
      } catch {
        clearSession()
        if (active) setUser(null)
      } finally {
        if (active) setLoading(false)
      }
    }
    init()
    return () => {
      active = false
    }
  }, [loadMenu])

  const applyAuth = useCallback(
    async (auth) => {
      saveSession(auth)
      setUser(auth)
      if (auth.role === 'NHAN_VIEN' || auth.role === 'QUAN_LY') {
        await loadMenu()
      } else {
        setNavGroups([])
        setReadOnly({})
      }
      updateBadges({
        pendingBookings: 0,
        pendingOrders: 0,
        pendingComplaints: 0,
        pendingImports: 0,
      })
    },
    [loadMenu, updateBadges],
  )

  const dangXuat = useCallback(async () => {
    try {
      await apiLogout()
    } catch {
      // bỏ qua lỗi mạng khi đăng xuất
    }
    clearSession()
    setUser(null)
    setNavGroups([])
    setReadOnly({})
    setBadges({
      pendingBookings: 0,
      pendingOrders: 0,
      pendingComplaints: 0,
      pendingImports: 0,
    })
  }, [])

  const switchDemoRole = useCallback(
    async (role) => {
      const acc = DEMO_ACCOUNTS[role]
      if (!acc) return
      try {
        const auth = await login(acc)
        await applyAuth(auth)
        window.location.href = auth.defaultHome || '/'
      } catch {
        window.location.href = `/dang-nhap${role === 'KHACH_HANG' ? '' : '?tab=staff'}`
      }
    },
    [applyAuth],
  )

  const value = useMemo(
    () => ({
      user,
      loading,
      isInternal,
      isCustomer,
      navGroups,
      readOnly,
      badges,
      updateBadges,
      applyAuth,
      dangXuat,
      switchDemoRole,
      refreshMenu: loadMenu,
    }),
    [user, loading, isInternal, isCustomer, navGroups, readOnly, badges, updateBadges, applyAuth, dangXuat, switchDemoRole, loadMenu],
  )

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

export function useAuth() {
  const ctx = useContext(AuthContext)
  if (!ctx) {
    throw new Error('useAuth phải được dùng trong AuthProvider')
  }
  return ctx
}
