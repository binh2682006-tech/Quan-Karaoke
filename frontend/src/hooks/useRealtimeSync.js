import { useCallback, useEffect, useRef, useState } from 'react'
import { useAuth } from '../context/AuthContext'
import {
  danhDauDaDoc,
  danhDauDaDocTatCa,
  getThongBao,
  getThongBaoDongBo,
} from '../api/thongBaoApi'

/** Chu kỳ HTTP Polling đồng bộ badge & thông báo (miligiây). */
export const POLL_INTERVAL_MS = 4000

/**
 * Hook HTTP Polling 4 giây tới /api/thong-bao/dong-bo.
 * - Cập nhật 4 bộ đếm badge trên Sidebar (qua AuthContext.updateBadges)
 * - Cập nhật danh sách thông báo cho chuông trên Topbar
 * - Phát sự kiện window 'realtime:refresh' khi có sự kiện mới để màn hình đang mở tự làm mới dữ liệu
 */
export default function useRealtimeSync() {
  const { user, updateBadges } = useAuth()
  const maTaiKhoan = user?.maTaiKhoan || null

  const [unreadCount, setUnreadCount] = useState(0)
  const [notifications, setNotifications] = useState([])
  const [lastEventTimestamp, setLastEventTimestamp] = useState(null)

  const lastTimestampRef = useRef(null)
  const initializedRef = useRef(false)
  const busyRef = useRef(false)

  const taiDanhSach = useCallback(async () => {
    try {
      const list = await getThongBao()
      setNotifications(Array.isArray(list) ? list : [])
    } catch {
      // bỏ qua lỗi tạm thời, lần poll sau sẽ thử lại
    }
  }, [])

  const dongBoMotLan = useCallback(
    async ({ ep = false } = {}) => {
      if (!maTaiKhoan || busyRef.current) return
      busyRef.current = true
      try {
        const goi = await getThongBaoDongBo()
        if (goi?.badges) {
          updateBadges(goi.badges)
        }
        setUnreadCount(goi?.unreadCount || 0)

        const mocMoi = goi?.lastEventTimestamp || null
        const mocCu = lastTimestampRef.current
        const coSuKienMoi = mocMoi !== mocCu

        if (!initializedRef.current) {
          initializedRef.current = true
          lastTimestampRef.current = mocMoi
          setLastEventTimestamp(mocMoi)
          await taiDanhSach()
        } else if (coSuKienMoi) {
          lastTimestampRef.current = mocMoi
          setLastEventTimestamp(mocMoi)
          await taiDanhSach()
          window.dispatchEvent(
            new CustomEvent('realtime:refresh', { detail: { lastEventTimestamp: mocMoi } }),
          )
        } else if (ep) {
          await taiDanhSach()
        }
      } catch {
        // mất kết nối tạm thời: giữ nguyên dữ liệu và thử lại ở chu kỳ sau
      } finally {
        busyRef.current = false
      }
    },
    [maTaiKhoan, updateBadges, taiDanhSach],
  )

  useEffect(() => {
    if (!maTaiKhoan) {
      initializedRef.current = false
      lastTimestampRef.current = null
      setNotifications([])
      setUnreadCount(0)
      setLastEventTimestamp(null)
      return undefined
    }

    // reset trạng thái khi đổi tài khoản
    initializedRef.current = false
    lastTimestampRef.current = null

    dongBoMotLan({ ep: true })
    const timer = setInterval(() => {
      dongBoMotLan()
    }, POLL_INTERVAL_MS)

    return () => clearInterval(timer)
  }, [maTaiKhoan, dongBoMotLan])

  const markRead = useCallback(
    async (maTB) => {
      try {
        await danhDauDaDoc(maTB)
        await dongBoMotLan({ ep: true })
      } catch {
        // bỏ qua lỗi, lần poll sau sẽ đồng bộ lại
      }
    },
    [dongBoMotLan],
  )

  const markAllRead = useCallback(async () => {
    try {
      await danhDauDaDocTatCa()
      await dongBoMotLan({ ep: true })
    } catch {
      // bỏ qua lỗi, lần poll sau sẽ đồng bộ lại
    }
  }, [dongBoMotLan])

  const refresh = useCallback(() => dongBoMotLan({ ep: true }), [dongBoMotLan])

  return {
    unreadCount,
    notifications,
    lastEventTimestamp,
    markRead,
    markAllRead,
    refresh,
  }
}
