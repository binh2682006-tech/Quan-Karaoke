/** Tiện ích chuẩn hóa khung giờ 24h, hỗ trợ khung giờ qua nửa đêm (tối đa 12 giờ). */
export const PHUT_TOI_DA = 12 * 60
export const PHUT_MOI_NGAY = 24 * 60
export const PHUT_CHO_PHEP = 60
export const SAI_SO_TUONG_LAI_PHUT = 5

export function toMinutes(value) {
  if (!value || !String(value).includes(':')) return 0
  const [h, m] = String(value).split(':').map(Number)
  return (h || 0) * 60 + (m || 0)
}

export function laQuaDem(gioBatDau, gioKetThuc) {
  if (!gioBatDau || !gioKetThuc) return false
  return toMinutes(gioKetThuc) <= toMinutes(gioBatDau)
}

export function thoiLuongPhut(gioBatDau, gioKetThuc) {
  if (!gioBatDau || !gioKetThuc) return 0
  const batDau = toMinutes(gioBatDau)
  const ketThuc = toMinutes(gioKetThuc)
  return ketThuc > batDau ? ketThuc - batDau : ketThuc + PHUT_MOI_NGAY - batDau
}

export function khungGioHopLe(gioBatDau, gioKetThuc) {
  if (!gioBatDau || !gioKetThuc) return false
  const phut = thoiLuongPhut(gioBatDau, gioKetThuc)
  return phut > 0 && phut <= PHUT_TOI_DA
}

export function fmtKhungGio(gioBatDau, gioKetThuc) {
  const batDau = gioBatDau ? String(gioBatDau).slice(0, 5) : '--:--'
  const ketThuc = gioKetThuc ? String(gioKetThuc).slice(0, 5) : '--:--'
  if (!batDau || !ketThuc) return `${batDau} - ${ketThuc}`
  const nhan = toMinutes(ketThuc) <= toMinutes(batDau) ? ' (+1 ngày)' : ''
  return `${batDau} - ${ketThuc}${nhan}`
}

/* ===== Ràng buộc nhận phòng (sớm ≤ 60 phút) & kết thúc phiên (muộn ≤ 60 phút) ===== */

export function ngayGio(ngay, gio) {
  if (!ngay || !gio) return null
  const moc = new Date(`${String(ngay).slice(0, 10)}T${String(gio).slice(0, 5)}:00`)
  return Number.isNaN(moc.getTime()) ? null : moc
}

export function congPhut(date, phut) {
  return date ? new Date(date.getTime() + phut * 60000) : null
}

export function ketThucDat(ngayHat, gioBatDau, gioKetThuc) {
  const batDau = ngayGio(ngayHat, gioBatDau)
  if (!batDau) return null
  let ketThuc = ngayGio(ngayHat, gioKetThuc)
  if (!ketThuc) return null
  if (ketThuc <= batDau) ketThuc = congPhut(ketThuc, PHUT_MOI_NGAY)
  return ketThuc
}

/** Khoảng nhận phòng của phiếu đặt: [giờ hẹn − 60 phút, giờ kết thúc hẹn]. */
export function khoangNhanPhong(ngayHat, gioBatDau, gioKetThuc) {
  const batDau = ngayGio(ngayHat, gioBatDau)
  const muonNhat = ketThucDat(ngayHat, gioBatDau, gioKetThuc)
  if (!batDau || !muonNhat) return null
  return { somNhat: congPhut(batDau, -PHUT_CHO_PHEP), muonNhat }
}

/** Giờ ra tối đa của phiên: giờ kết thúc dự kiến + 60 phút. */
export function tinhGioRaToiDa(ngayVao, gioVao, gioRaDuKien) {
  const batDau = ngayGio(ngayVao, gioVao)
  if (!batDau) return null
  let ketThuc = ngayGio(ngayVao, gioRaDuKien)
  if (!ketThuc) return null
  if (ketThuc <= batDau) ketThuc = congPhut(ketThuc, PHUT_MOI_NGAY)
  return congPhut(ketThuc, PHUT_CHO_PHEP)
}

export function fmtNgayGio(date) {
  if (!date || Number.isNaN(date.getTime())) return '--:--'
  const gio = `${String(date.getHours()).padStart(2, '0')}:${String(date.getMinutes()).padStart(2, '0')}`
  const ngay = `${String(date.getDate()).padStart(2, '0')}/${String(date.getMonth() + 1).padStart(2, '0')}/${date.getFullYear()}`
  return `${gio} ${ngay}`
}

/** Chọn mốc ngày + giờ nằm trong [tu, den], trả null nếu không có. */
export function phanGiaiGioTrongKhoang(gio, tu, den) {
  if (!gio || !tu || !den) return null
  const thu = String(gio).slice(0, 5)
  const batDau = new Date(tu)
  batDau.setDate(batDau.getDate() - 1)
  for (let i = 0; i < 5; i += 1) {
    const ngay = `${batDau.getFullYear()}-${String(batDau.getMonth() + 1).padStart(2, '0')}-${String(batDau.getDate()).padStart(2, '0')}`
    const moc = ngayGio(ngay, thu)
    if (moc && moc >= tu && moc <= den) return moc
    batDau.setDate(batDau.getDate() + 1)
  }
  return null
}

/** Mốc ngày + giờ gần khoảng [tu, den] nhất (phân loại lỗi sớm/muộn). */
export function mocGanNhat(gio, tu, den) {
  if (!gio || !tu || !den) return null
  const thu = String(gio).slice(0, 5)
  const batDau = new Date(tu)
  batDau.setDate(batDau.getDate() - 1)
  let totNhat = null
  let lechTotNhat = Infinity
  for (let i = 0; i < 5; i += 1) {
    const ngay = `${batDau.getFullYear()}-${String(batDau.getMonth() + 1).padStart(2, '0')}-${String(batDau.getDate()).padStart(2, '0')}`
    const moc = ngayGio(ngay, thu)
    if (moc) {
      const lech = moc < tu ? (tu - moc) / 60000 : moc > den ? (moc - den) / 60000 : 0
      if (lech < lechTotNhat) {
        lechTotNhat = lech
        totNhat = moc
      }
    }
    batDau.setDate(batDau.getDate() + 1)
  }
  return totNhat
}

export function gioCongPhut(gio, phut) {
  const tong = (toMinutes(gio) + phut) % PHUT_MOI_NGAY
  const chuan = tong < 0 ? tong + PHUT_MOI_NGAY : tong
  return `${String(Math.floor(chuan / 60)).padStart(2, '0')}:${String(chuan % 60).padStart(2, '0')}`
}

export function ngayCong(ngay, soNgay) {
  const moc = ngayGio(ngay, '00:00')
  if (!moc) return ngay
  moc.setDate(moc.getDate() + soNgay)
  return `${moc.getFullYear()}-${String(moc.getMonth() + 1).padStart(2, '0')}-${String(moc.getDate()).padStart(2, '0')}`
}

export function buildNewOrderUrl({ maPhong, ngayHat, gioBatDau, gioKetThuc, sdt }) {
  const params = new URLSearchParams()
  params.set('moi', '1')
  if (maPhong) params.set('maPhong', maPhong)
  if (ngayHat) params.set('ngayHat', ngayHat)
  if (gioBatDau) params.set('gioBatDau', String(gioBatDau).slice(0, 5))
  if (gioKetThuc) params.set('gioKetThuc', String(gioKetThuc).slice(0, 5))
  if (sdt) params.set('sdt', sdt)
  return `/dat-phong?${params.toString()}`
}
