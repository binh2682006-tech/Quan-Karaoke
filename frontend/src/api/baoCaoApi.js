import axiosClient from './axiosClient.js'

export const baoCaoApi = {
  getReport: (loai, tuNgay, denNgay) =>
    axiosClient.get('/quan-ly/bao-cao', { params: { loai, tuNgay, denNgay } }).then((r) => r.data),
  exportFile: async (loai, format, tuNgay, denNgay) => {
    const res = await axiosClient.get('/quan-ly/bao-cao/export', {
      params: { loai, format, tuNgay, denNgay },
      responseType: 'blob',
    })
    const blob = new Blob([res.data])
    const url = window.URL.createObjectURL(blob)
    const a = document.createElement('a')
    a.href = url
    a.download = `bao-cao-${loai.toLowerCase()}.${format}`
    document.body.appendChild(a)
    a.click()
    a.remove()
    window.URL.revokeObjectURL(url)
  },
}

export const quanLyApi = {
  getRooms: (q = '') => axiosClient.get('/quan-ly/phong', { params: { q } }).then((r) => r.data),
  createRoom: (payload) => axiosClient.post('/quan-ly/phong', payload).then((r) => r.data),
  updateRoom: (maPhong, payload) => axiosClient.put(`/quan-ly/phong/${maPhong}`, payload).then((r) => r.data),
  deleteRoom: (maPhong) => axiosClient.delete(`/quan-ly/phong/${maPhong}`).then((r) => r.data),
  getRoomTypes: () => axiosClient.get('/danh-muc/loai-phong').then((r) => r.data),

  getServices: (nhom = '') => axiosClient.get('/quan-ly/dich-vu', { params: { nhom } }).then((r) => r.data),
  createService: (payload) => axiosClient.post('/quan-ly/dich-vu', payload).then((r) => r.data),
  updateService: (maDV, payload) => axiosClient.put(`/quan-ly/dich-vu/${maDV}`, payload).then((r) => r.data),
  toggleServiceStatus: (maDV, trangThai) =>
    axiosClient.patch(`/quan-ly/dich-vu/${maDV}/trang-thai`, { trangThai }).then((r) => r.data),
  deleteService: (maDV) => axiosClient.delete(`/quan-ly/dich-vu/${maDV}`).then((r) => r.data),
  getServiceGroups: () => axiosClient.get('/danh-muc/nhom-dich-vu').then((r) => r.data),

  getAccounts: (role = '') => axiosClient.get('/quan-ly/tai-khoan', { params: { role } }).then((r) => r.data),
  createAccount: (payload) => axiosClient.post('/quan-ly/tai-khoan', payload).then((r) => r.data),
  toggleAccountLock: (maTK) => axiosClient.patch(`/quan-ly/tai-khoan/${maTK}/khoa-mo`).then((r) => r.data),
  resetPassword: (maTK, matKhauMoi) =>
    axiosClient.patch(`/quan-ly/tai-khoan/${maTK}/cap-lai-mk`, { matKhauMoi }).then((r) => r.data),

  getParams: () => axiosClient.get('/quan-ly/tham-so').then((r) => r.data),
  updateParam: (payload) => axiosClient.put('/quan-ly/tham-so', payload).then((r) => r.data),
  getLogs: (hanhDong = '') => axiosClient.get('/quan-ly/nhat-ky', { params: { hanhDong } }).then((r) => r.data),
}
