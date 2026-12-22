import axiosClient from './axiosClient'

/** Nhân viên (MH09) gửi yêu cầu khiếu nại / đề xuất điều chỉnh lên Quản lý. */
export async function guiYeuCauKhieuNai(payload) {
  const { data } = await axiosClient.post('/nhan-vien/khieu-nai', payload)
  return data
}

/** Quản lý (MH10) lấy tổng quan khiếu nại: chờ xử lý, lịch sử & KPI. */
export async function layTongQuanKhieuNai() {
  const { data } = await axiosClient.get('/quan-ly/khieu-nai')
  return data
}

/** Quản lý (MH10) thẩm định chấp nhận / từ chối khiếu nại. */
export async function xuLyKhieuNai(maKN, payload) {
  const { data } = await axiosClient.patch(
    `/quan-ly/khieu-nai/${encodeURIComponent(maKN)}/xu-ly`,
    payload,
  )
  return data
}
