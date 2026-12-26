import { useEffect, useState } from 'react'
import InternalLayout from '../../components/layout/InternalLayout.jsx'
import { quanLyApi } from '../../api/baoCaoApi.js'

const fmt = (n) => new Intl.NumberFormat('vi-VN').format(Number(n || 0)) + ' đ'

export default function ManagerServicesPage() {
  const [services, setServices] = useState([])
  const [groups, setGroups] = useState([])
  const [nhom, setNhom] = useState('ALL')
  const [editing, setEditing] = useState(null)
  const [form, setForm] = useState({ tenDichVu: '', maNhomDV: '', donGiaBan: 20000, soLuongTon: 0, trangThai: 'Đang bán' })
  const [msg, setMsg] = useState(null)

  const load = async (g = nhom) => {
    try {
      const [s, gs] = await Promise.all([quanLyApi.getServices(g), quanLyApi.getServiceGroups()])
      setServices(s)
      setGroups(gs)
      if (gs.length > 0) {
        setForm((prev) => (gs.some((it) => it.maNhomDV === prev.maNhomDV) ? prev : { ...prev, maNhomDV: gs[0].maNhomDV }))
      }
    } catch (e) {
      setMsg({ type: 'error', text: e.response?.data?.message || 'Không tải được thực đơn.' })
    }
  }

  useEffect(() => {
    load('ALL')
  }, [])

  const save = async (e) => {
    e.preventDefault()
    setMsg(null)
    try {
      const payload = { ...form, donGiaBan: Number(form.donGiaBan), soLuongTon: Number(form.soLuongTon) }
      if (editing) {
        await quanLyApi.updateService(editing, payload)
        setMsg({ type: 'success', text: `Đã cập nhật dịch vụ ${editing}.` })
      } else {
        const created = await quanLyApi.createService(payload)
        setMsg({ type: 'success', text: `Đã thêm dịch vụ ${created.maDichVu} — "${payload.tenDichVu}".` })
      }
      setEditing(null)
      setForm({ tenDichVu: '', maNhomDV: groups[0]?.maNhomDV || '', donGiaBan: 20000, soLuongTon: 0, trangThai: 'Đang bán' })
      await load()
    } catch (err) {
      setMsg({ type: 'error', text: err.response?.data?.message || 'Lưu dịch vụ thất bại.' })
    }
  }

  const toggle = async (s) => {
    try {
      const next = s.trangThai === 'Đang bán' ? 'Ngừng bán' : 'Đang bán'
      await quanLyApi.toggleServiceStatus(s.maDichVu, next)
      await load()
    } catch (e) {
      setMsg({ type: 'error', text: e.response?.data?.message || 'Đổi trạng thái thất bại.' })
    }
  }

  const remove = async (s) => {
    if (!window.confirm(`Xác nhận xóa dịch vụ ${s.maDichVu} (${s.tenDichVu})?`)) return
    setMsg(null)
    try {
      await quanLyApi.deleteService(s.maDichVu)
      if (editing === s.maDichVu) setEditing(null)
      setMsg({ type: 'success', text: `Đã xóa dịch vụ ${s.maDichVu}.` })
      await load()
    } catch (e) {
      setMsg({ type: 'error', text: e.response?.data?.message || 'Không thể xóa dịch vụ.' })
    }
  }

  return (
    <InternalLayout title="Quản lý dịch vụ" subtitle="Danh mục thực đơn: thêm mới, sửa giá bán & mở bán / ngừng bán" allowedRoles={['QUAN_LY']}>
      {msg && <div className={`alert ${msg.type === 'error' ? 'alert-danger' : 'alert-success'}`} style={{ marginBottom: 16 }}>{msg.text}</div>}

      <form className="card" onSubmit={save} style={{ marginBottom: 20 }}>
        <h3 className="card-title" style={{ marginBottom: 12 }}>{editing ? `Sửa dịch vụ ${editing}` : 'Thêm dịch vụ / mặt hàng mới'}</h3>
        <div style={{ display: 'grid', gridTemplateColumns: '2fr 1fr 1fr 1fr 1fr', gap: 10 }}>
          <input className="form-input" placeholder="Tên mặt hàng" value={form.tenDichVu} onChange={(e) => setForm({ ...form, tenDichVu: e.target.value })} required />
          <select className="form-input" value={form.maNhomDV} onChange={(e) => setForm({ ...form, maNhomDV: e.target.value })}>
            {groups.map((g) => <option key={g.maNhomDV} value={g.maNhomDV}>{g.tenNhomDV}</option>)}
          </select>
          <input className="form-input" type="number" min="0" step="1000" placeholder="Đơn giá bán" value={form.donGiaBan} onChange={(e) => setForm({ ...form, donGiaBan: e.target.value })} required />
          <input className="form-input" type="number" min="0" placeholder="Tồn kho" value={form.soLuongTon} onChange={(e) => setForm({ ...form, soLuongTon: e.target.value })} required />
          <select className="form-input" value={form.trangThai} onChange={(e) => setForm({ ...form, trangThai: e.target.value })}>
            <option value="Đang bán">Đang bán</option>
            <option value="Ngừng bán">Ngừng bán</option>
          </select>
        </div>
        <div style={{ marginTop: 12, display: 'flex', gap: 8, justifyContent: 'flex-end' }}>
          {editing && <button type="button" className="btn btn-outline btn-sm" onClick={() => setEditing(null)}>Hủy</button>}
          <button type="submit" className="btn btn-primary btn-sm">{editing ? 'Lưu cập nhật' : '+ Thêm dịch vụ'}</button>
        </div>
      </form>

      <div className="card">
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 12 }}>
          <h3 className="card-title">Danh mục dịch vụ ({services.length})</h3>
          <select className="form-input" style={{ maxWidth: 200 }} value={nhom} onChange={(e) => { setNhom(e.target.value); load(e.target.value) }}>
            <option value="ALL">Tất cả nhóm</option>
            {groups.map((g) => <option key={g.maNhomDV} value={g.maNhomDV}>{g.tenNhomDV}</option>)}
          </select>
        </div>
        <table className="data-table">
          <thead>
            <tr><th>Mã DV</th><th>Tên mặt hàng</th><th>Nhóm</th><th>Đơn giá</th><th>Tồn kho</th><th>Trạng thái</th><th>Thao tác</th></tr>
          </thead>
          <tbody>
            {services.map((s) => (
              <tr key={s.maDichVu}>
                <td><strong>{s.maDichVu}</strong></td>
                <td>{s.tenDichVu}</td>
                <td>{s.tenNhomDV}</td>
                <td>{fmt(s.donGiaBan)}</td>
                <td>{s.soLuongTon}</td>
                <td><span className={`badge ${s.trangThai === 'Đang bán' ? 'badge-success' : 'badge-danger'}`}>{s.trangThai}</span></td>
                <td style={{ display: 'flex', gap: 6 }}>
                  <button type="button" className="btn btn-outline btn-sm" onClick={() => { setEditing(s.maDichVu); setForm({ tenDichVu: s.tenDichVu, maNhomDV: s.maNhomDV, donGiaBan: s.donGiaBan, soLuongTon: s.soLuongTon, trangThai: s.trangThai }) }}>Sửa</button>
                  <button type="button" className="btn btn-outline btn-sm" onClick={() => toggle(s)}>{s.trangThai === 'Đang bán' ? 'Ngừng bán' : 'Mở bán'}</button>
                  <button type="button" className="btn btn-outline btn-sm" style={{ color: 'var(--danger-text)', borderColor: 'rgba(239,68,68,0.35)' }} onClick={() => remove(s)}>Xóa</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </InternalLayout>
  )
}
