import { useEffect, useState } from 'react'
import InternalLayout from '../../components/layout/InternalLayout.jsx'
import { nhapKhoApi } from '../../api/nhapKhoApi.js'

const fmt = (n) => new Intl.NumberFormat('vi-VN').format(Number(n || 0)) + ' đ'

export default function ManagerImportApprovalPage() {
  const [data, setData] = useState({ phieuChoDuyet: [], lichSuPhieu: [], phieuChoDuyetCount: 0, phieuDaDuyetCount: 0, matHangCanhBaoCount: 0, nguongTonThap: 5 })
  const [selected, setSelected] = useState(null)
  const [lyDo, setLyDo] = useState('')
  const [msg, setMsg] = useState(null)
  const [busy, setBusy] = useState(false)

  const load = async () => {
    try {
      const res = await nhapKhoApi.getManagerOverview()
      setData(res)
    } catch (e) {
      setMsg({ type: 'error', text: e.response?.data?.message || 'Không tải được danh sách duyệt kho.' })
    }
  }

  useEffect(() => {
    load()
  }, [])

  const decide = async (pheDuyet) => {
    if (!selected) return
    setMsg(null)
    setBusy(true)
    try {
      const res = await nhapKhoApi.decide(selected.maPhieuNhap, { pheDuyet, lyDoPhanHoi: lyDo })
      setMsg({
        type: 'success',
        text: pheDuyet
          ? `Đã phê duyệt phiếu ${res.maPhieuNhap} và cộng tồn kho thành công.`
          : `Đã từ chối phiếu ${res.maPhieuNhap} (giữ nguyên tồn kho).`,
      })
      setSelected(null)
      setLyDo('')
      await load()
    } catch (e) {
      setMsg({ type: 'error', text: e.response?.data?.message || 'Xử lý thất bại.' })
    } finally {
      setBusy(false)
    }
  }

  return (
    <InternalLayout
      title="Duyệt phiếu nhập hàng"
      subtitle="Thẩm định & phê duyệt yêu cầu nhập kho từ Nhân viên (không tự lập phiếu)"
      allowedRoles={['QUAN_LY']}
    >
      {msg && (
        <div className={`alert ${msg.type === 'error' ? 'alert-danger' : 'alert-success'}`} style={{ marginBottom: 16 }}>
          {msg.text}
        </div>
      )}

      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(3, minmax(0, 1fr))', gap: 14, marginBottom: 20 }}>
        <div className="card">
          <div className="text-muted">Phiếu chờ duyệt</div>
          <div style={{ fontSize: 28, fontWeight: 700, color: '#F59E0B' }}>{data.phieuChoDuyetCount}</div>
        </div>
        <div className="card">
          <div className="text-muted">Mặt hàng tồn thấp / hết (≤ {data.nguongTonThap})</div>
          <div style={{ fontSize: 28, fontWeight: 700, color: '#EF4444' }}>{data.matHangCanhBaoCount}</div>
        </div>
        <div className="card">
          <div className="text-muted">Phiếu đã duyệt nhập kho</div>
          <div style={{ fontSize: 28, fontWeight: 700, color: '#22C55E' }}>{data.phieuDaDuyetCount}</div>
        </div>
      </div>

      <div className="card" style={{ marginBottom: 20 }}>
        <h3 className="card-title" style={{ marginBottom: 12 }}>Phiếu yêu cầu chờ Quản lý phê duyệt</h3>
        <table className="data-table">
          <thead>
            <tr>
              <th>Mã phiếu</th>
              <th>Nhà cung cấp</th>
              <th>Người lập</th>
              <th>Tổng tiền</th>
              <th>Đối chiếu</th>
              <th>Thao tác</th>
            </tr>
          </thead>
          <tbody>
            {data.phieuChoDuyet.length === 0 ? (
              <tr><td colSpan={6} className="text-muted">Không có phiếu nhập nào đang chờ duyệt.</td></tr>
            ) : data.phieuChoDuyet.map((p) => (
              <tr key={p.maPhieuNhap}>
                <td><strong>{p.maPhieuNhap}</strong></td>
                <td>{p.nhaCungCapTen}</td>
                <td>{p.tenNVLap}</td>
                <td>{fmt(p.tongTienNhap)}</td>
                <td>{p.doiChieu}</td>
                <td>
                  <button type="button" className="btn btn-primary btn-sm" onClick={() => { setSelected(p); setLyDo('') }}>
                    Xem & Duyệt
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {selected && (
        <div className="card" style={{ marginBottom: 20, border: '1px solid #3B82F6' }}>
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 12 }}>
            <h3 className="card-title">Thẩm định phiếu {selected.maPhieuNhap} — {selected.nhaCungCapTen}</h3>
            <button type="button" className="btn btn-outline btn-sm" onClick={() => setSelected(null)}>Đóng</button>
          </div>
          <table className="data-table" style={{ marginBottom: 14 }}>
            <thead>
              <tr>
                <th>Mặt hàng</th>
                <th>Tồn hiện tại</th>
                <th>SL nhập</th>
                <th>Tồn sau duyệt</th>
                <th>Đơn giá nhập</th>
                <th>Thành tiền</th>
              </tr>
            </thead>
            <tbody>
              {selected.items.map((it) => (
                <tr key={it.maChiTietNhap}>
                  <td>{it.maDichVu} — {it.tenDichVu}</td>
                  <td>{it.soLuongTonHienTai}</td>
                  <td style={{ color: '#22C55E', fontWeight: 600 }}>+{it.soLuong}</td>
                  <td style={{ fontWeight: 700 }}>{it.tonSauDuyet}</td>
                  <td>{fmt(it.donGiaNhap)}</td>
                  <td>{fmt(it.thanhTien)}</td>
                </tr>
              ))}
            </tbody>
          </table>
          <label className="form-label">Ghi chú / Lý do phản hồi (bắt buộc nếu Từ chối)</label>
          <textarea className="form-input" rows={2} value={lyDo} onChange={(e) => setLyDo(e.target.value)} style={{ marginBottom: 12 }} />
          <div style={{ display: 'flex', gap: 10, justifyContent: 'flex-end' }}>
            <button type="button" className="btn btn-outline" disabled={busy} onClick={() => decide(false)}>Từ chối phiếu</button>
            <button type="button" className="btn btn-primary" disabled={busy} onClick={() => decide(true)}>Phê duyệt & Cộng tồn kho ngay</button>
          </div>
        </div>
      )}

      <div className="card">
        <h3 className="card-title" style={{ marginBottom: 12 }}>Lịch sử đã xử lý</h3>
        <table className="data-table">
          <thead>
            <tr>
              <th>Mã phiếu</th>
              <th>Nhà cung cấp</th>
              <th>Tổng tiền</th>
              <th>Trạng thái</th>
              <th>Người duyệt</th>
              <th>Lý do / Ghi chú</th>
            </tr>
          </thead>
          <tbody>
            {data.lichSuPhieu.map((p) => (
              <tr key={p.maPhieuNhap}>
                <td><strong>{p.maPhieuNhap}</strong></td>
                <td>{p.nhaCungCapTen}</td>
                <td>{fmt(p.tongTienNhap)}</td>
                <td><span className={`badge ${p.trangThai === 'Đã nhập kho' ? 'badge-success' : 'badge-danger'}`}>{p.trangThai}</span></td>
                <td>{p.tenQLDuyet || '—'}</td>
                <td className="text-muted">{p.lyDoPhanHoi || '—'}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </InternalLayout>
  )
}
