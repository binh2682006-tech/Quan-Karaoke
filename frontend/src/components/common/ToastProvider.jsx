import { createContext, useCallback, useContext, useMemo, useRef, useState } from 'react'
import { AlertCircle, CheckCircle2, Info, TriangleAlert, X } from 'lucide-react'

const ToastContext = createContext(null)

const TOAST_DURATION = 4000
const MAX_VISIBLE = 4

const TOAST_META = {
  success: { icon: CheckCircle2, label: 'Thành công' },
  error: { icon: AlertCircle, label: 'Lỗi' },
  warning: { icon: TriangleAlert, label: 'Chú ý' },
  info: { icon: Info, label: 'Thông tin' },
}

export function useToast() {
  const ctx = useContext(ToastContext)
  if (!ctx) {
    throw new Error('useToast phải nằm trong <ToastProvider>')
  }
  return ctx
}

export function ToastProvider({ children }) {
  const [toasts, setToasts] = useState([])
  const idRef = useRef(0)

  const dismiss = useCallback((id) => {
    setToasts((list) => list.filter((t) => t.id !== id))
  }, [])

  const push = useCallback(
    (message, type = 'info') => {
      if (!message) return null
      const id = ++idRef.current
      setToasts((list) => [...list, { id, type, message }].slice(-MAX_VISIBLE))
      window.setTimeout(() => dismiss(id), TOAST_DURATION)
      return id
    },
    [dismiss],
  )

  const api = useMemo(
    () => ({
      push,
      dismiss,
      success: (message) => push(message, 'success'),
      error: (message) => push(message, 'error'),
      warning: (message) => push(message, 'warning'),
      info: (message) => push(message, 'info'),
    }),
    [push, dismiss],
  )

  return (
    <ToastContext.Provider value={api}>
      {children}
      <div className="toast-stack no-print" aria-live="polite" aria-atomic="false">
        {toasts.map((t) => {
          const meta = TOAST_META[t.type] || TOAST_META.info
          const Icon = meta.icon
          return (
            <div
              key={t.id}
              className={`toast toast--${t.type}`}
              role={t.type === 'error' ? 'alert' : 'status'}
            >
              <span className="toast-icon" aria-hidden="true">
                <Icon size={17} strokeWidth={1.9} />
              </span>
              <div className="toast-body">
                <span className="toast-label">{meta.label}</span>
                <span className="toast-message">{t.message}</span>
              </div>
              <button
                type="button"
                className="toast-close"
                aria-label="Đóng thông báo"
                onClick={() => dismiss(t.id)}
              >
                <X size={14} strokeWidth={2} />
              </button>
            </div>
          )
        })}
      </div>
    </ToastContext.Provider>
  )
}

export default ToastProvider
