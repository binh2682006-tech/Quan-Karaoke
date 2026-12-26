import { useEffect, useState } from 'react'
import InternalLayout from '../../components/layout/InternalLayout.jsx'
import { quanLyApi } from '../../api/baoCaoApi.js'

const fmt = (n) => new Intl.NumberFormat('vi-VN').format(Number(n || 0)) + ' đ'

const roomBadgeClass = (status) => {
  if (status === 'Trống') return 'badge badge-success'
  if (status === 'Đang hát') return 'badge badge-singing'
  if (status === 'Đang dọn') return 'badge badge-warning'
  if (status === 'Bảo trì') return 'badge badge-danger'
  return 'badge badge-info'
}

export default function ManagerRoomsPage() {
  const [rooms, setRooms] = useState([])
  const [types, setTypes] = useState([])
  const [q, setQ] = useState('')
  const [editing, setEditing] = useState(null)
  const [form, setForm] = useState({ maPhong: '', tenPhong: '', maLoaiPhong: '', sucChua: 10, giaTheoGio: 150000, trangThai: 'Trống' })
  const [msg, setMsg] = useState(null)

  const load = async (kw = q) => {
    try {
      const [r, t] = await Promise.all([quanLyApi.getRooms(kw), quanLyApi.getRoomTypes()])
      setRooms(r)
      setTypes(t)
      if (t.length > 0) {
        setForm((prev) => (t.some((it) => it.maLoaiPhong === prev.maLoaiPhong) ? prev : { ...prev, maLoaiPhong: t[0].maLoaiPhong }))
      }
    } catch (e) {
      setMsg({ type: 'error', text: e.response?.data?.message || 'Không tải được danh sách phòng.' })
    }
  }

  useEffect(() => {
    load('')
  }, [])

  const save = async (e) => {
    e.preventDefault()
    setMsg(null)
    if (!Number.isFinite(Number(form.giaTheoGio)) || Number(form.giaTheoGio) <= 0) {
      setMsg({ type: 'error', text: 'Giá theo giờ phải lớn hơn 0.' })
      return
    }
    try {
      const payload = { ...form, sucChua: Number(form.sucChua), giaTheoGio: Number(form.giaTheoGio) }
      if (editing) {
        await quanLyApi.updateRoom(editing, payload)
        setMsg({ type: 'success', text: `Đã cập nhật phòng ${editing}.` })
      } else {
        await quanLyApi.createRoom(payload)
        setMsg({ type: 'success', text: `Đã thêm phòng ${payload.maPhong}.` })
      }
      setEditing(null)
      setForm({ maPhong: '', tenPhong: '', maLoaiPhong: types[0]?.maLoaiPhong || '', sucChua: 10, giaTheoGio: 150000, trangThai: 'Trống' })
      await load()
    } catch (err) {
      setMsg({ type: 'error', text: err.response?.data?.message || 'Lưu phòng thất bại.' })
    }
  }

  const remove = async (r) => {
    if (!window.confirm(`Xác nhận xóa phòng ${r.maPhong} (${r.tenPhong})?`)) return
    setMsg(null)
    try {
      await quanLyApi.deleteRoom(r.maPhong)
      if (editing === r.maPhong) setEditing(null)
      setMsg({ type: 'success', text: `Đã xóa phòng ${r.maPhong}.` })
      await load()
    } catch (err) {
      setMsg({ type: 'error', text: err.response?.data?.message || 'Không thể xóa phòng.' })
    }
  }

  return (
    <InternalLayout title="Quản lý phòng" subtitle="Danh mục phòng hát: loại phòng, sức chứa, giá giờ & trạng thái bảo trì" allowedRoles={['QUAN_LY']}>
      {msg && <div className={`alert ${msg.type === 'error' ? 'alert-danger' : 'alert-success'}`} style={{ marginBottom: 16 }}>{msg.text}</div>}

      <form className="card" onSubmit={save} style={{ marginBottom: 20 }}>
        <h3 className="card-title" style={{ marginBottom: 12 }}>{editing ? `Chỉnh sửa phòng ${editing}` : 'Thêm phòng hát mới'}</h3>
        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(6, minmax(0, 1fr))', gap: 10 }}>
          <input className="form-input" placeholder="Mã phòng" disabled={!!editing} value={form.maPhong} onChange={(e) => setForm({ ...form, maPhong: e.target.value })} required />
          <input className="form-input" placeholder="Tên phòng" value={form.tenPhong} onChange={(e) => setForm({ ...form, tenPhong: e.target.value })} required />
          <select className="form-input" value={form.maLoaiPhong} onChange={(e) => setForm({ ...form, maLoaiPhong: e.target.value })}>
            {types.map((t) => <option key={t.maLoaiPhong} value={t.maLoaiPhong}>{t.tenLoaiPhong}</option>)}
          </select>
          <input className="form-input" type="number" min="1" placeholder="Sức chứa" value={form.sucChua} onChange={(e) => setForm({ ...form, sucChua: e.target.value })} required />
          <input className="form-input" type="number" min="0" step="10000" placeholder="Giá/giờ" value={form.giaTheoGio} onChange={(e) => setForm({ ...form, giaTheoGio: e.target.value })} required />
          <select className="form-input" disabled={editing && form.trangThai === 'Đang hát'} value={form.trangThai} onChange={(e) => setForm({ ...form, trangThai: e.target.value })}>
            <option value="Trống">Trống</option>
            <option value="Đang dọn">Đang dọn</option>
            <option value="Bảo trì">Bảo trì</option>
            {form.trangThai === 'Đang hát' && <option value="Đang hát">Đang hát</option>}
          </select>
        </div>
        <div style={{ marginTop: 12, display: 'flex', gap: 8, justifyContent: 'flex-end' }}>
          {editing && <button type="button" className="btn btn-outline btn-sm" onClick={() => { setEditing(null); setForm({ maPhong: '', tenPhong: '', maLoaiPhong: types[0]?.maLoaiPhong || '', sucChua: 10, giaTheoGio: 150000, trangThai: 'Trống' }) }}>Hủy</button>}
          <button type="submit" className="btn btn-primary btn-sm">{editing ? 'Lưu cập nhật' : '+ Thêm phòng mới'}</button>
        </div>
      </form>

      <div className="card">
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 12 }}>
          <h3 className="card-title">Danh sách phòng hát ({rooms.length})</h3>
          <input className="form-input" style={{ maxWidth: 260 }} placeholder="Tìm mã / tên phòng..." value={q} onChange={(e) => { setQ(e.target.value); load(e.target.value) }} />
        </div>
        <table className="data-table">
          <thead>
            <tr><th>Mã phòng</th><th>Tên phòng</th><th>Loại</th><th>Sức chứa</th><th>Giá / giờ</th><th>Trạng thái</th><th></th></tr>
          </thead>
          <tbody>
            {rooms.map((r) => (
              <tr key={r.maPhong}>
                <td><strong>{r.maPhong}</strong></td>
                <td>{r.tenPhong}</td>
                <td>{r.tenLoaiPhong}</td>
                <td>{r.sucChua} người</td>
                <td>{fmt(r.giaTheoGio)}</td>
                <td><span className={roomBadgeClass(r.trangThai)}>{r.trangThai}</span></td>
                <td style={{ display: 'flex', gap: 6 }}>
                  <button type="button" className="btn btn-outline btn-sm" onClick={() => { setEditing(r.maPhong); setForm({ maPhong: r.maPhong, tenPhong: r.tenPhong, maLoaiPhong: r.maLoaiPhong, sucChua: r.sucChua, giaTheoGio: r.giaTheoGio, trangThai: r.trangThai }) }}>Sửa</button>
                  <button type="button" className="btn btn-outline btn-sm" disabled={r.trangThai === 'Đang hát'} style={{ color: 'var(--danger-text)', borderColor: 'rgba(239,68,68,0.35)' }} onClick={() => remove(r)}>Xóa</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </InternalLayout>
  )
}
