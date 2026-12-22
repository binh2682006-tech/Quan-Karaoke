import axiosClient from './axiosClient'

/** Kiểm tra phòng trống theo khung giờ (dùng chung cho MH03 và MH07). */
export async function kiemTraPhongTrong(params) {
  const { data } = await axiosClient.get('/dat-phong/kiem-tra-trong', { params })
  return data
}

/** Khách hàng gửi yêu cầu đặt phòng trực tuyến (kênh Online, trạng thái Chờ xác nhận). */
export async function guiYeuCauDatPhong(payload) {
  const { data } = await axiosClient.post('/khach/dat-phong', payload)
  return data
}

/** MH05: lấy hồ sơ thành viên, phiên đang hát, lịch sử đặt phòng & gọi dịch vụ của khách. */
export async function layHoSoGiaoDich() {
  const { data } = await axiosClient.get('/khach/ho-so-giao-dich')
  return data
}

/** MH05: khách tự hủy phiếu đặt phòng đang ở trạng thái Chờ xác nhận. */
export async function huyPhieuCuaKhach(maPhieu) {
  const { data } = await axiosClient.patch(`/khach/dat-phong/${encodeURIComponent(maPhieu)}/huy`)
  return data
}
