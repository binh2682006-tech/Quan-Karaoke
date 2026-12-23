import { useEffect, useState } from 'react'
import InternalLayout from '../../components/layout/InternalLayout.jsx'
import { baoCaoApi } from '../../api/baoCaoApi.js'

const todayStr = () => new Date().toISOString().slice(0, 10)
const minusDaysStr = (d) => new Date(Date.now() - d * 86400000).toISOString().slice(0, 10)

function isNumericValue(value) {
  if (typeof value === 'number') return Number.isFinite(value)
  const s = String(value ?? '').trim()
  if (!s) return false
  return /^-?[\d.,\s]+(?:đ|%|h)?$/u.test(s)
}

function numericColumns(report) {
  const cols = new Set()
  const columns = report?.tableColumns || []
  const rows = report?.tableRows || []
  for (const col of columns) {
    const values = rows
      .map((row) => row?.[col])
      .filter((v) => v !== null && v !== undefined && String(v).trim() !== '')
    if (values.length > 0 && values.every(isNumericValue)) cols.add(col)
  }
  return cols
}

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
      setReport(null)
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

  const numericCols = report ? numericColumns(report) : new Set()
  const chartItems = report?.chartItems || []
  const tableColumns = report?.tableColumns || []
  const tableRows = report?.tableRows || []
  const coDuLieu = report && report.coDuLieu && tableRows.length > 0

  return (
    <InternalLayout title="Báo cáo thống kê" subtitle="Doanh thu, số giờ hát, dịch vụ bán ra & tồn kho — xuất Excel / PDF / CSV" allowedRoles={['QUAN_LY']}>
      {msg && <div className="alert alert-danger" style={{ marginBottom: 16 }}>{msg.text}</div>}

      <div className="card" style={{ marginBottom: 20 }}>
        <div className="report-toolbar">
          <div className="report-filters">
            <div className="report-filter">
              <label className="form-label" htmlFor="report-type">Loại báo cáo</label>
              <select id="report-type" className="form-input" value={loai} onChange={(e) => setLoai(e.target.value)}>
                <option value="REVENUE">Doanh thu &amp; Số giờ hát</option>
                <option value="SERVICES">Dịch vụ bán ra theo mặt hàng</option>
                <option value="INVENTORY">Tình trạng tồn kho &amp; Nhập hàng</option>
              </select>
            </div>
            <div className="report-filter">
              <label className="form-label" htmlFor="report-from">Từ ngày</label>
              <input id="report-from" type="date" className="form-input" value={tuNgay} onChange={(e) => setTuNgay(e.target.value)} />
            </div>
            <div className="report-filter">
              <label className="form-label" htmlFor="report-to">Đến ngày</label>
              <input id="report-to" type="date" className="form-input" value={denNgay} onChange={(e) => setDenNgay(e.target.value)} />
            </div>
            <button type="button" className="btn btn-primary" onClick={() => load()}>Xem báo cáo</button>
          </div>
          <div className="report-exports">
            <button type="button" className="btn btn-outline btn-sm" onClick={() => doExport('xlsx')}>Xuất Excel</button>
            <button type="button" className="btn btn-outline btn-sm" onClick={() => doExport('pdf')}>Xuất PDF</button>
            <button type="button" className="btn btn-outline btn-sm" onClick={() => doExport('csv')}>Xuất CSV</button>
          </div>
        </div>
      </div>

      {!report ? (
        !msg && (
          <div className="card">
            <p className="text-muted" style={{ margin: 0 }}>Chọn loại báo cáo và khoảng ngày, sau đó bấm “Xem báo cáo”.</p>
          </div>
        )
      ) : !coDuLieu ? (
        <div className="card">
          <p className="text-muted" style={{ margin: 0 }}>
            Không có dữ liệu trong khoảng thời gian đã chọn ({report.tuNgay} → {report.denNgay}).
          </p>
        </div>
      ) : (
        <>
          <div className="report-kpi-grid">
            {(report.kpis || []).map((k, i) => (
              <div key={i} className="card" style={{ minWidth: 0 }}>
                <div className="text-muted" style={{ fontSize: 13.5 }}>{k.label}</div>
                <div style={{ fontSize: 24, fontWeight: 700, lineHeight: 1.25, margin: '6px 0 4px', overflowWrap: 'anywhere' }}>
                  {k.value}
                </div>
                <div className="text-dim" style={{ fontSize: 12.5 }}>{k.sub}</div>
              </div>
            ))}
          </div>

          <div className="card">
            <h3 className="card-title" style={{ marginBottom: 14 }}>Biểu đồ phân tích</h3>
            {chartItems.length === 0 ? (
              <p className="text-muted" style={{ margin: 0 }}>Không có dữ liệu biểu đồ cho báo cáo này.</p>
            ) : (
              chartItems.map((it, idx) => (
                <div key={idx} style={{ marginBottom: 12 }}>
                  <div style={{ display: 'flex', justifyContent: 'space-between', gap: 12, fontSize: 13.5, marginBottom: 5 }}>
                    <span>{it.label}</span>
                    <strong style={{ whiteSpace: 'nowrap' }}>{it.valueText}</strong>
                  </div>
                  <div style={{ background: 'var(--bg-surface-2)', borderRadius: 6, height: 10, overflow: 'hidden' }}>
                    <div
                      style={{
                        width: `${Math.max(4, Math.min(100, Number(it.percent) || 0))}%`,
                        height: '100%',
                        background: it.isWarning ? 'var(--danger)' : 'var(--primary)',
                        borderRadius: 6,
                      }}
                    />
                  </div>
                </div>
              ))
            )}
          </div>

          <div className="card">
            <h3 className="card-title" style={{ marginBottom: 12 }}>Bảng số liệu chi tiết</h3>
            <div className="report-table-wrap">
              <table className="data-table">
                <thead>
                  <tr>
                    {tableColumns.map((c) => (
                      <th key={c} className={numericCols.has(c) ? 'text-right' : ''}>{c}</th>
                    ))}
                  </tr>
                </thead>
                <tbody>
                  {tableRows.map((row, ri) => (
                    <tr key={ri}>
                      {tableColumns.map((c) => (
                        <td key={c} className={numericCols.has(c) ? 'text-right' : ''}>
                          {String(row[c] ?? '')}
                        </td>
                      ))}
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
