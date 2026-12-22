import { useEffect, useState } from 'react'
import InternalLayout from '../../components/layout/InternalLayout.jsx'
import { baoCaoApi } from '../../api/baoCaoApi.js'

const todayStr = () => new Date().toISOString().slice(0, 10)
const minusDaysStr = (d) => new Date(Date.now() - d * 86400000).toISOString().slice(0, 10)

export default function ManagerReportsPage() {
  const [loai, setLoai] = useState('REVENUE')
  const [tuNgay, setTuNgay] = useState(minusDaysStr(30))
  const [denNgay, setDenNgay] = useState(todayStr())
  const [report, setReport] = useState(null)
  const [msg, setMsg] = useState(null)

  const load = async (l = loai, tu = tuNgay, den = denNgay) => {
    setMsg(null)
    try {
      const res = await baoCaoApi.getReport(l, tu, den)
      setReport(res)
    } catch (e) {
      setMsg({ type: 'error', text: e.response?.data?.message || 'Không tải được báo cáo.' })
    }
  }

  useEffect(() => {
    load('REVENUE', tuNgay, denNgay)
  }, [])

  const doExport = async (format) => {
    setMsg(null)
    try {
      await baoCaoApi.exportFile(loai, format, tuNgay, denNgay)
    } catch (e) {
      setMsg({ type: 'error', text: `Xuất file ${format.toUpperCase()} thất bại.` })
    }
  }

  return (
    <InternalLayout title="Báo cáo thống kê" subtitle="Doanh thu, số giờ hát, dịch vụ bán ra & tồn kho — xuất Excel / PDF / CSV" allowedRoles={['QUAN_LY']}>
      {msg && <div className="alert alert-error" style={{ marginBottom: 16 }}>{msg.text}</div>}

      <div className="card" style={{ marginBottom: 20 }}>
        <div style={{ display: 'flex', flexWrap: 'wrap', gap: 12, alignItems: 'flex-end', justifyContent: 'space-between' }}>
          <div style={{ display: 'flex', flexWrap: 'wrap', gap: 12, alignItems: 'flex-end' }}>
            <div>
              <label className="form-label">Loại báo cáo</label>
              <select className="form-input" value={loai} onChange={(e) => setLoai(e.target.value)}>
                <option value="REVENUE">Doanh thu & Số giờ hát</option>
                <option value="SERVICES">Dịch vụ bán ra theo mặt hàng</option>
                <option value="INVENTORY">Tình trạng tồn kho & Nhập hàng</option>
              </select>
            </div>
            <div>
              <label className="form-label">Từ ngày</label>
              <input type="date" className="form-input" value={tuNgay} onChange={(e) => setTuNgay(e.target.value)} />
            </div>
            <div>
              <label className="form-label">Đến ngày</label>
              <input type="date" className="form-input" value={denNgay} onChange={(e) => setDenNgay(e.target.value)} />
            </div>
            <button type="button" className="btn btn-primary" onClick={() => load()}>Xem báo cáo</button>
          </div>
          <div style={{ display: 'flex', gap: 8 }}>
            <button type="button" className="btn btn-outline btn-sm" onClick={() => doExport('xlsx')}>Xuất Excel</button>
            <button type="button" className="btn btn-outline btn-sm" onClick={() => doExport('pdf')}>Xuất PDF</button>
            <button type="button" className="btn btn-outline btn-sm" onClick={() => doExport('csv')}>Xuất CSV</button>
          </div>
        </div>
      </div>

      {report && !report.coDuLieu ? (
        <div className="card">
          <p className="text-muted">Không có dữ liệu trong khoảng thời gian đã chọn ({report.tuNgay} → {report.denNgay}).</p>
        </div>
      ) : report && (
        <>
          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(4, minmax(0, 1fr))', gap: 14, marginBottom: 20 }}>
            {report.kpis.map((k, i) => (
              <div key={i} className="card">
                <div className="text-muted">{k.label}</div>
                <div style={{ fontSize: 22, fontWeight: 700, margin: '4px 0' }}>{k.value}</div>
                <div className="text-muted" style={{ fontSize: 12 }}>{k.sub}</div>
              </div>
            ))}
          </div>

          <div style={{ display: 'grid', gridTemplateColumns: '1fr 1.4fr', gap: 16 }}>
            <div className="card">
              <h3 className="card-title" style={{ marginBottom: 12 }}>Biểu đồ phân tích</h3>
              {report.chartItems.map((it, idx) => (
                <div key={idx} style={{ marginBottom: 10 }}>
                  <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: 13, marginBottom: 4 }}>
                    <span>{it.label}</span>
                    <strong>{it.valueText}</strong>
                  </div>
                  <div style={{ background: '#15213A', borderRadius: 6, height: 10, overflow: 'hidden' }}>
                    <div
                      style={{
                        width: `${Math.max(4, it.percent)}%`,
                        height: '100%',
                        background: it.isWarning ? '#EF4444' : '#2563EB',
                        borderRadius: 6,
                      }}
                    />
                  </div>
                </div>
              ))}
            </div>

            <div className="card" style={{ overflowX: 'auto' }}>
              <h3 className="card-title" style={{ marginBottom: 12 }}>Bảng số liệu chi tiết</h3>
              <table className="data-table">
                <thead>
                  <tr>{report.tableColumns.map((c) => <th key={c}>{c}</th>)}</tr>
                </thead>
                <tbody>
                  {report.tableRows.map((row, ri) => (
                    <tr key={ri}>
                      {report.tableColumns.map((c) => <td key={c}>{String(row[c] ?? '')}</td>)}
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </div>
        </>
      )}
    </InternalLayout>
  )
}
