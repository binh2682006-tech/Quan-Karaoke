import axiosClient from './axiosClient'

/** Lấy các phòng đang hát của khách (và phiên khớp mã nếu có). */
export async function layPhienHienTai(maPhienCode) {
  const params = maPhienCode ? { maPhienCode } : {}
  const { data } = await axiosClient.get('/khach/goi-dich-vu/phien-hien-tai', { params })
  return data
}

/** Bạn đi cùng nhập mã phiên phòng để mở khóa gọi dịch vụ. */
export async function thamGiaPhien(maPhienCode) {
  const { data } = await axiosClient.post('/khach/goi-dich-vu/tham-gia-phien', { maPhienCode })
  return data
}

/** Gửi yêu cầu gọi dịch vụ cho phòng đang hát. */
export async function goiDichVu(payload) {
  const { data } = await axiosClient.post('/khach/goi-dich-vu', payload)
  return data
}
