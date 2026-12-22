import axiosClient from './axiosClient'

/** Lấy 4 chỉ số KPI và chi tiết 10 phòng (Nhân viên & Quản lý). */
export async function laySoDoPhong() {
  const { data } = await axiosClient.get('/so-do-phong')
  return data
}

/** Cập nhật trạng thái phòng / nhận khách mở phiên (chỉ Nhân viên). */
export async function capNhatTrangThaiPhong(maPhong, payload) {
  const { data } = await axiosClient.patch(`/so-do-phong/${maPhong}/trang-thai`, payload)
  return data
}
