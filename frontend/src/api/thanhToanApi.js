import axiosClient from './axiosClient'

/** Lấy danh sách phòng đang hát cần thanh toán kèm lựa chọn khung giờ & khuyến mãi (MH09). */
export async function layPhongDangHatThanhToan() {
  const { data } = await axiosClient.get('/nhan-vien/thanh-toan/phong-dang-hat')
  return data
}

/** Tính hóa đơn tạm tính theo công thức Biểu mẫu 1.3 (làm tròn TS01, hạng, khuyến mãi, cọc). */
export async function tinhTienTamTinh(payload) {
  const { data } = await axiosClient.post('/nhan-vien/thanh-toan/tam-tinh', payload)
  return data
}

/** Chốt thu tiền, lưu hóa đơn, tích điểm & giải phóng phòng. */
export async function hoanTatThanhToan(payload) {
  const { data } = await axiosClient.post('/nhan-vien/thanh-toan/hoan-tat', payload)
  return data
}

/** 6 hóa đơn hoàn tất gần nhất. */
export async function layLichSuHoaDon() {
  const { data } = await axiosClient.get('/nhan-vien/hoa-don/lich-su')
  return data
}

/** Tải file PDF hóa đơn (trả về Blob). */
export async function taiHoaDonPdf(maHD) {
  const { data } = await axiosClient.get(
    `/nhan-vien/hoa-don/${encodeURIComponent(maHD)}/pdf`,
    { responseType: 'blob' },
  )
  return data
}
