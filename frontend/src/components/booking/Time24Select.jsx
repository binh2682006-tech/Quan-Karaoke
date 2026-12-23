const KHUNG_30_PHUT = Array.from({ length: 48 }, (_, i) => {
  const gio = String(Math.floor(i / 2)).padStart(2, '0')
  const phut = i % 2 === 0 ? '00' : '30'
  return `${gio}:${phut}`
})

/**
 * Dropdown chọn giờ 24h theo bước 30 phút (00:00 → 23:30),
 * tránh nhầm AM/PM do locale hệ điều hành.
 */
export default function Time24Select({ value = '', onChange, ariaLabel }) {
  const danhSach = KHUNG_30_PHUT.includes(value) || !value
    ? KHUNG_30_PHUT
    : [...KHUNG_30_PHUT, value].sort()

  return (
    <select
      aria-label={ariaLabel}
      value={value}
      onChange={(e) => onChange && onChange(e.target.value)}
    >
      {danhSach.map((t) => (
        <option key={t} value={t}>{t}</option>
      ))}
    </select>
  )
}
