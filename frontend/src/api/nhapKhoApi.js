import axiosClient from './axiosClient.js'

export const nhapKhoApi = {
  getStaffOverview: () => axiosClient.get('/nhan-vien/nhap-hang').then((r) => r.data),
  createRequest: (payload) => axiosClient.post('/nhan-vien/nhap-hang/yeu-cau', payload).then((r) => r.data),
  getManagerOverview: () => axiosClient.get('/quan-ly/nhap-hang').then((r) => r.data),
  decide: (maPhieu, payload) => axiosClient.patch(`/quan-ly/nhap-hang/${maPhieu}/quyet-dinh`, payload).then((r) => r.data),
}
