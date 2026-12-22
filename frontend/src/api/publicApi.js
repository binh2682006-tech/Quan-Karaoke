import axiosClient from './axiosClient'

export async function getTraCuu(params = {}) {
  const { data } = await axiosClient.get('/public/tra-cuu', { params })
  return data
}

export async function getChiTietPhong(maPhong) {
  const { data } = await axiosClient.get(`/public/phong/${encodeURIComponent(maPhong)}`)
  return data
}
