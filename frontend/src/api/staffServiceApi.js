import axiosClient from './axiosClient'

/** Lấy tổng quan MH08: đơn chờ xác nhận, thực đơn + cảnh báo tồn kho, phòng đang hát, lịch sử. */
export async function layTongQuanGoiDichVu() {
  const { data } = await axiosClient.get('/nhan-vien/goi-dich-vu/tong-quan')
  return data
}

/** Kiểm tra tồn kho giỏ dịch vụ trước khi lập phiếu. */
export async function kiemTraTonKho(payload) {
  const { data } = await axiosClient.post('/nhan-vien/goi-dich-vu/kiem-tra-ton', payload)
  return data
}

/** Nhân viên lập phiếu gọi món trực tiếp cho phòng đang hát (trừ kho ngay, trạng thái Đã giao). */
export async function lapPhieuGoiDichVu(payload) {
  const { data } = await axiosClient.post('/nhan-vien/goi-dich-vu', payload)
  return data
}

/** Duyệt đơn online: trừ kho và chuyển Đã giao. */
export async function xacNhanDonGoiDichVu(maPhieu) {
  const { data } = await axiosClient.patch(
    `/nhan-vien/goi-dich-vu/${encodeURIComponent(maPhieu)}/xac-nhan`,
  )
  return data
}

/** Từ chối đơn online kèm lý do. */
export async function tuChoiDonGoiDichVu(maPhieu, lyDo) {
  const { data } = await axiosClient.patch(
    `/nhan-vien/goi-dich-vu/${encodeURIComponent(maPhieu)}/tu-choi`,
    { lyDo },
  )
  return data
}
