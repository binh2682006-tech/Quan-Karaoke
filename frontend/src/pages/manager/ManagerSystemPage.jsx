import { useEffect, useState } from 'react'
import InternalLayout from '../../components/layout/InternalLayout.jsx'
import { quanLyApi } from '../../api/baoCaoApi.js'

export default function ManagerSystemPage() {
  const [tab, setTab] = useState('ACCOUNTS')
  const [accounts, setAccounts] = useState([])
  const [params, setParams] = useState([])
  const [logs, setLogs] = useState([])
  const [form, setForm] = useState({ maNV: '', hoTen: '', soDienThoai: '', tenDangNhap: '', matKhau: '', vaiTro: 'NHAN_VIEN' })
  const [msg, setMsg] = useState(null)

  const loadAll = async () => {
    try {
      const [a, p, l] = await Promise.all([quanLyApi.getAccounts(), quanLyApi.getParams(), quanLyApi.getLogs()])
      setAccounts(a)
      setParams(p)
      setLogs(l)
    } catch (e) {
      setMsg({ type: 'error', text: e.response?.data?.message || 'Không tải được dữ liệu hệ thống.' })
    }
  }

  useEffect(() => {
    loadAll()
  }, [])

  const createAcc = async (e) => {
    e.preventDefault()
    setMsg(null)
    try {
      await quanLyApi.createAccount(form)
      setMsg({ type: 'success', text: `Đã tạo tài khoản ${form.tenDangNhap}.` })
      setForm({ maNV: '', hoTen: '', soDienThoai: '', tenDangNhap: '', matKhau: '', vaiTro: 'NHAN_VIEN' })
      await loadAll()
    } catch (err) {
      setMsg({ type: 'error', text: err.response?.data?.message || 'Tạo tài khoản thất bại.' })
    }
  }

  const toggleLock = async (tk) => {
    setMsg(null)
    try {
      const res = await quanLyApi.toggleAccountLock(tk.maTaiKhoan)
      setMsg({ type: 'success', text: `Tài khoản ${tk.tenDangNhap}: ${res.trangThai}.` })
      await loadAll()
    } catch (err) {
      setMsg({ type: 'error', text: err.response?.data?.message || 'Không thể khóa/mở khóa tài khoản.' })
    }
  }

  const resetPwd = async (tk) => {
    setMsg(null)
    try {
      const res = await quanLyApi.resetPassword(tk.maTaiKhoan, '123456')
      setMsg({ type: 'success', text: res.message })
    } catch (err) {
      setMsg({ type: 'error', text: err.response?.data?.message || 'Cấp lại mật khẩu thất bại.' })
    }
  }

  const saveParam = async (ts) => {
    setMsg(null)
    try {
      await quanLyApi.updateParam({ maTS: ts.maTS, giaTri: Number(ts.giaTri), ghiChu: ts.ghiChu })
      setMsg({ type: 'success', text: `Đã cập nhật tham số ${ts.maTS} = ${ts.giaTri}.` })
      await loadAll()
    } catch (err) {
      setMsg({ type: 'error', text: err.response?.data?.message || 'Cập nhật tham số thất bại.' })
    }
  }

  return (
    <InternalLayout title="Quản lý tài khoản" subtitle="Tài khoản nhân sự, khóa phiên tức thì, tham số động TS01–TS10 & nhật ký kiểm toán" allowedRoles={['QUAN_LY']}>
      {msg && <div className={`alert ${msg.type === 'error' ? 'alert-danger' : 'alert-success'}`} style={{ marginBottom: 16 }}>{msg.text}</div>}

      <div className="page-tabs" style={{ marginBottom: 18 }}>
        <button type="button" className={`tab-btn ${tab === 'ACCOUNTS' ? 'active' : ''}`} onClick={() => setTab('ACCOUNTS')}>Tài khoản hệ thống ({accounts.length})</button>
        <button type="button" className={`tab-btn ${tab === 'PARAMS' ? 'active' : ''}`} onClick={() => setTab('PARAMS')}>Tham số động TS01–TS10</button>
        <button type="button" className={`tab-btn ${tab === 'LOGS' ? 'active' : ''}`} onClick={() => setTab('LOGS')}>Nhật ký kiểm toán ({logs.length})</button>
      </div>

      {tab === 'ACCOUNTS' && (
        <>
          <form className="card" onSubmit={createAcc} style={{ marginBottom: 20 }}>
            <h3 className="card-title" style={{ marginBottom: 12 }}>Tạo tài khoản nhân sự mới</h3>
            <div style={{ display: 'grid', gridTemplateColumns: 'repeat(6, minmax(0, 1fr))', gap: 10 }}>
              <input className="form-input" placeholder="Mã NV (VD: NV05)" value={form.maNV} onChange={(e) => setForm({ ...form, maNV: e.target.value })} required />
              <input className="form-input" placeholder="Họ tên" value={form.hoTen} onChange={(e) => setForm({ ...form, hoTen: e.target.value })} required />
              <input className="form-input" placeholder="SĐT" value={form.soDienThoai} onChange={(e) => setForm({ ...form, soDienThoai: e.target.value })} />
              <input className="form-input" placeholder="Tên đăng nhập" value={form.tenDangNhap} onChange={(e) => setForm({ ...form, tenDangNhap: e.target.value })} required />
              <input className="form-input" type="password" placeholder="Mật khẩu (>=6)" value={form.matKhau} onChange={(e) => setForm({ ...form, matKhau: e.target.value })} required />
              <select className="form-input" value={form.vaiTro} onChange={(e) => setForm({ ...form, vaiTro: e.target.value })}>
                <option value="NHAN_VIEN">Nhân viên</option>
                <option value="QUAN_LY">Quản lý</option>
              </select>
            </div>
            <div style={{ marginTop: 12, textAlign: 'right' }}>
              <button type="submit" className="btn btn-primary btn-sm">+ Tạo tài khoản</button>
            </div>
          </form>

          <div className="card">
            <table className="data-table">
              <thead><tr><th>Mã TK</th><th>Tên đăng nhập</th><th>Họ tên</th><th>Vai trò</th><th>Trạng thái</th><th>Thao tác</th></tr></thead>
              <tbody>
                {accounts.map((tk) => (
                  <tr key={tk.maTaiKhoan}>
                    <td><strong>{tk.maTaiKhoan}</strong></td>
                    <td>{tk.tenDangNhap}</td>
                    <td>{tk.hoTen}</td>
                    <td>{tk.tenNhom}</td>
                    <td><span className={`badge ${tk.trangThai === 'Hoạt động' ? 'badge-success' : 'badge-danger'}`}>{tk.trangThai}</span></td>
                    <td style={{ display: 'flex', gap: 6 }}>
                      <button type="button" className="btn btn-outline btn-sm" onClick={() => toggleLock(tk)}>{tk.trangThai === 'Hoạt động' ? 'Khóa' : 'Mở khóa'}</button>
                      <button type="button" className="btn btn-outline btn-sm" onClick={() => resetPwd(tk)}>Cấp lại MK</button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </>
      )}

      {tab === 'PARAMS' && (
        <div className="card">
          <table className="data-table">
            <thead><tr><th>Mã TS</th><th>Tên tham số</th><th style={{ width: 150 }}>Giá trị</th><th>Ghi chú</th><th style={{ width: 100 }}></th></tr></thead>
            <tbody>
              {params.map((ts, idx) => (
                <tr key={ts.maTS}>
                  <td><strong>{ts.maTS}</strong></td>
                  <td>{ts.tenTS}</td>
                  <td>
                    <input
                      type="number"
                      step="0.01"
                      className="form-input"
                      value={ts.giaTri}
                      onChange={(e) => setParams((prev) => prev.map((it, i) => (i === idx ? { ...it, giaTri: e.target.value } : it)))}
                    />
                  </td>
                  <td className="text-muted">{ts.ghiChu}</td>
                  <td><button type="button" className="btn btn-primary btn-sm" onClick={() => saveParam(ts)}>Lưu</button></td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {tab === 'LOGS' && (
        <div className="card">
          <table className="data-table">
            <thead><tr><th>Thời gian</th><th>Tài khoản</th><th>Hành động</th><th>Đối tượng</th><th>Chi tiết</th></tr></thead>
            <tbody>
              {logs.length === 0 ? (
                <tr><td colSpan={5} className="text-muted">Chưa có nhật ký nào.</td></tr>
              ) : logs.map((l) => (
                <tr key={l.maNK}>
                  <td>{String(l.thoiGian || '').replace('T', ' ').slice(0, 19)}</td>
                  <td>{l.tenDangNhap}</td>
                  <td><span className="badge">{l.hanhDong}</span></td>
                  <td>{l.doiTuong} {l.maDoiTuong ? `(${l.maDoiTuong})` : ''}</td>
                  <td className="text-muted">{l.chiTiet}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </InternalLayout>
  )
}
