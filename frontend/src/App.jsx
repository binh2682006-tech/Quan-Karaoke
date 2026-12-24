import { Link, Route, Routes } from 'react-router-dom'
import { AuthProvider } from './context/AuthContext.jsx'
import { ToastProvider } from './components/common/ToastProvider.jsx'
import LoginPage from './pages/auth/LoginPage.jsx'
import HomeLookupPage from './pages/customer/HomeLookupPage.jsx'
import CustomerBookingPage from './pages/customer/CustomerBookingPage.jsx'
import CustomerOrderPage from './pages/customer/CustomerOrderPage.jsx'
import CustomerHistoryPage from './pages/customer/CustomerHistoryPage.jsx'
import RoomMapPage from './pages/internal/RoomMapPage.jsx'
import StaffBookingPage from './pages/internal/StaffBookingPage.jsx'
import StaffServiceOrderPage from './pages/internal/StaffServiceOrderPage.jsx'
import StaffBillingPage from './pages/internal/StaffBillingPage.jsx'
import StaffImportRequestPage from './pages/internal/StaffImportRequestPage.jsx'
import ManagerComplaintPage from './pages/manager/ManagerComplaintPage.jsx'
import ManagerImportApprovalPage from './pages/manager/ManagerImportApprovalPage.jsx'
import ManagerRoomsPage from './pages/manager/ManagerRoomsPage.jsx'
import ManagerServicesPage from './pages/manager/ManagerServicesPage.jsx'
import ManagerSystemPage from './pages/manager/ManagerSystemPage.jsx'
import ManagerReportsPage from './pages/manager/ManagerReportsPage.jsx'

function NotFound() {
  return (
    <div className="login-page">
      <div className="card" style={{ maxWidth: 520, margin: 0 }}>
        <h1 className="card-title" style={{ fontSize: 22, marginBottom: 8 }}>Không tìm thấy trang</h1>
        <p className="text-muted" style={{ marginBottom: 16 }}>Đường dẫn không tồn tại.</p>
        <Link to="/" className="btn btn-outline btn-sm">← Về trang chủ</Link>
      </div>
    </div>
  )
}

export default function App() {
  return (
    <ToastProvider>
      <AuthProvider>
        <Routes>
        {/* Cổng Khách hàng (Top Navbar) */}
        <Route path="/" element={<HomeLookupPage />} />
        <Route path="/khach-dat-phong" element={<CustomerBookingPage />} />
        <Route path="/khach-goi-dich-vu" element={<CustomerOrderPage />} />
        <Route path="/khach-lich-su" element={<CustomerHistoryPage />} />

        {/* Cổng chung */}
        <Route path="/dang-nhap" element={<LoginPage />} />

        {/* Cổng Nội bộ: Nhân viên vận hành */}
        <Route path="/so-do-phong" element={<RoomMapPage />} />
        <Route path="/dat-phong" element={<StaffBookingPage />} />
        <Route path="/goi-dich-vu" element={<StaffServiceOrderPage />} />
        <Route path="/thanh-toan" element={<StaffBillingPage />} />
        <Route path="/nhap-hang" element={<StaffImportRequestPage />} />

        {/* Cổng Nội bộ: Quản lý giám sát & quản trị */}
        <Route path="/quan-ly-khieu-nai" element={<ManagerComplaintPage />} />
        <Route path="/quan-ly-duyet-kho" element={<ManagerImportApprovalPage />} />
        <Route path="/quan-ly-phong" element={<ManagerRoomsPage />} />
        <Route path="/quan-ly-dich-vu" element={<ManagerServicesPage />} />
        <Route path="/quan-ly-tai-khoan" element={<ManagerSystemPage />} />
        <Route path="/bao-cao" element={<ManagerReportsPage />} />

          <Route path="*" element={<NotFound />} />
        </Routes>
      </AuthProvider>
    </ToastProvider>
  )
}
