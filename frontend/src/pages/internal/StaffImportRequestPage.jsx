import { useEffect, useState } from 'react'
import InternalLayout from '../../components/layout/InternalLayout.jsx'
import { nhapKhoApi } from '../../api/nhapKhoApi.js'

const fmt = (n) => new Intl.NumberFormat('vi-VN').format(Number(n || 0)) + ' đ'

const genDeliveryCode = () => {
  const d = new Date()
  const ymd = `${d.getFullYear()}${String(d.getMonth() + 1).padStart(2, '0')}${String(d.getDate()).padStart(2, '0')}`
  const rand = String(Math.floor(1000 + Math.random() * 9000))
  return `DG-${ymd}-${rand}`
}

export default function StaffImportRequestPage() {
  const [data, setData] = useState({ danhSachPhieu: [], danhSachDichVu: [], nguongTonThap: 5 })
  const [form, setForm] = useState({
    nhaCungCap: '',
    maDonGiaoHang: genDeliveryCode(),
    nguoiGiao: '',
    doiChieu: 'Khớp',
    ghiChu: '',
  })
  const [items, setItems] = useState([{ maDichVu: 'DV09', soLuong: 24, donGiaNhap: 11000, chenhLech: '' }])
  const [msg, setMsg] = useState(null)
  const [busy, setBusy] = useState(false)

  const load = async () => {
    try {
      const res = await nhapKhoApi.getStaffOverview()
      setData(res)
    } catch (e) {
      setMsg({ type: 'error', text: e.response?.data?.message || 'Không tải được dữ liệu kho.' })
    }
  }

  useEffect(() => {
    load()
  }, [])

  const updateItem = (idx, field, value) => {
    setItems((prev) => prev.map((it, i) => (i === idx ? { ...it, [field]: value } : it)))
  }

  const submit = async (tuChoiNhanTaiKho = false) => {
    setMsg(null)
    setBusy(true)
    try {
      const payload = {
        ...form,
        tuChoiNhanTaiKho,
        items: items.map((it) => ({
          maDichVu: it.maDichVu,
          soLuong: Number(it.soLuong),
          donGiaNhap: Number(it.donGiaNhap),
          chenhLech: it.chenhLech || null,
        })),
      }
      const res = await nhapKhoApi.createRequest(payload)
      setMsg({
        type: 'success',
        text: tuChoiNhanTaiKho
          ? `Đã lưu biên bản từ chối nhận hàng ${res.maPhieuNhap}.`
          : `Đã gửi phiếu yêu cầu ${res.maPhieuNhap} (Chờ Quản lý duyệt — chưa cộng tồn kho).`,
      })
      setForm({ nhaCungCap: '', maDonGiaoHang: genDeliveryCode(), nguoiGiao: '', doiChieu: 'Khớp', ghiChu: '' })
      await load()
    } catch (e) {
      setMsg({ type: 'error', text: e.response?.data?.message || 'Gửi phiếu thất bại.' })
    } finally {
      setBusy(false)
    }
  }

  const totalPreview = items.reduce((s, it) => s + Number(it.soLuong || 0) * Number(it.donGiaNhap || 0), 0)

  return (
    <InternalLayout
      title="Yêu cầu nhập hàng"
      subtitle="Kiểm nhận hàng giao từ NCC & lập phiếu yêu cầu nhập kho (Chờ Quản lý duyệt)"
      allowedRoles={['NHAN_VIEN']}
    >
      {msg && (
        <div className={`alert ${msg.type === 'error' ? 'alert-danger' : 'alert-success'}`} style={{ marginBottom: 16 }}>
          {msg.text}
        </div>
      )}

      <div className="card" style={{ marginBottom: 20 }}>
        <h3 className="card-title" style={{ marginBottom: 12 }}>Lập phiếu yêu cầu nhập kho (Chưa cộng tồn kho)</h3>
        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(4, minmax(0, 1fr))', gap: 12, marginBottom: 14 }}>
          <div>
            <label className="form-label">Nhà cung cấp *</label>
            <input className="form-input" value={form.nhaCungCap} onChange={(e) => setForm({ ...form, nhaCungCap: e.target.value })} placeholder="VD: Công ty Giải Khát Sài Gòn" />
          </div>
          <div>
            <label className="form-label">Mã đơn giao hàng (tự tạo)</label>
            <div style={{ display: 'flex', gap: 6 }}>
              <input className="form-input" value={form.maDonGiaoHang} onChange={(e) => setForm({ ...form, maDonGiaoHang: e.target.value })} placeholder="Tự động tạo khi gửi" />
              <button type="button" className="btn btn-outline btn-sm" onClick={() => setForm({ ...form, maDonGiaoHang: genDeliveryCode() })} title="Sinh mã đơn mới">Tạo mã</button>
            </div>
          </div>
          <div>
            <label className="form-label">Người giao</label>
            <input className="form-input" value={form.nguoiGiao} onChange={(e) => setForm({ ...form, nguoiGiao: e.target.value })} placeholder="Tên người giao hàng" />
          </div>
          <div>
            <label className="form-label">Đối chiếu</label>
            <select className="form-input" value={form.doiChieu} onChange={(e) => setForm({ ...form, doiChieu: e.target.value })}>
              <option value="Khớp">Khớp</option>
              <option value="Chênh lệch">Chênh lệch</option>
            </select>
          </div>
        </div>

        <table className="data-table" style={{ marginBottom: 12 }}>
          <thead>
            <tr>
              <th>Mặt hàng (Tồn hiện tại)</th>
              <th style={{ width: 120 }}>SL nhập</th>
              <th style={{ width: 150 }}>Đơn giá nhập</th>
              <th style={{ width: 150 }}>Thành tiền</th>
              <th style={{ width: 70 }}></th>
            </tr>
          </thead>
          <tbody>
            {items.map((it, idx) => (
              <tr key={idx}>
                <td>
                  <select className="form-input" value={it.maDichVu} onChange={(e) => updateItem(idx, 'maDichVu', e.target.value)}>
                    {data.danhSachDichVu.map((dv) => (
                      <option key={dv.maDichVu} value={dv.maDichVu}>
                        {dv.maDichVu} — {dv.tenDichVu} (Tồn: {dv.soLuongTon})
                      </option>
                    ))}
                  </select>
                </td>
                <td>
                  <input type="number" min="1" className="form-input" value={it.soLuong} onChange={(e) => updateItem(idx, 'soLuong', e.target.value)} />
                </td>
                <td>
                  <input type="number" min="0" step="500" className="form-input" value={it.donGiaNhap} onChange={(e) => updateItem(idx, 'donGiaNhap', e.target.value)} />
                </td>
                <td style={{ fontWeight: 600 }}>{fmt(Number(it.soLuong || 0) * Number(it.donGiaNhap || 0))}</td>
                <td>
                  {items.length > 1 && (
                    <button type="button" className="btn btn-outline btn-sm" onClick={() => setItems((p) => p.filter((_, i) => i !== idx))}>✕</button>
                  )}
                </td>
              </tr>
            ))}
          </tbody>
        </table>

        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: 12 }}>
          <button
            type="button"
            className="btn btn-outline btn-sm"
            onClick={() => setItems((p) => [...p, { maDichVu: data.danhSachDichVu[0]?.maDichVu || 'DV01', soLuong: 10, donGiaNhap: 10000, chenhLech: '' }])}
          >
            + Thêm dòng hàng
          </button>
          <div style={{ display: 'flex', alignItems: 'center', gap: 12 }}>
            <span>Tổng dự kiến: <strong>{fmt(totalPreview)}</strong></span>
            <button type="button" className="btn btn-outline" disabled={busy} onClick={() => submit(true)}>
              Từ chối nhận hàng
            </button>
            <button type="button" className="btn btn-primary" disabled={busy} onClick={() => submit(false)}>
              Gửi phiếu yêu cầu lên Quản lý duyệt
            </button>
          </div>
        </div>
      </div>

      <div className="card">
        <h3 className="card-title" style={{ marginBottom: 12 }}>Lịch sử phiếu yêu cầu nhập hàng</h3>
        <table className="data-table">
          <thead>
            <tr>
              <th>Mã phiếu</th>
              <th>Nhà cung cấp</th>
              <th>Mã đơn giao</th>
              <th>Tổng tiền</th>
              <th>Trạng thái</th>
              <th>Phản hồi Quản lý</th>
            </tr>
          </thead>
          <tbody>
            {data.danhSachPhieu.map((p) => (
              <tr key={p.maPhieuNhap}>
                <td><strong>{p.maPhieuNhap}</strong></td>
                <td>{p.nhaCungCapTen}</td>
                <td>{p.maDonGiaoHang}</td>
                <td>{fmt(p.tongTienNhap)}</td>
                <td><span className={`badge ${p.trangThai === 'Đã nhập kho' ? 'badge-success' : p.trangThai === 'Chờ duyệt' ? 'badge-warning' : 'badge-danger'}`}>{p.trangThai}</span></td>
                <td className="text-muted">{p.lyDoPhanHoi || '—'}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </InternalLayout>
  )
}
