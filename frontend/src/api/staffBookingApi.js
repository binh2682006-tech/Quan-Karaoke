import axiosClient from './axiosClient'

/** Lấy lưới 10 phòng tô màu theo khung giờ đang chọn (chỉ Nhân viên). */
export async function layLuoiTrangThaiPhong(params) {
  const { data } = await axiosClient.get('/nhan-vien/dat-phong/luoi-trang-thai', { params })
  return data
}

/** Tra cứu nhanh khách thành viên theo số điện thoại. */
export async function traCuuKhachThanhVien(sdt) {
  const { data } = await axiosClient.get('/nhan-vien/khach-hang/tra-cuu', { params: { sdt } })
  return data
}

/** Nhân viên lập phiếu đặt phòng trực tiếp (Đã xác nhận, gắn MaNV). */
export async function lapPhieuDatPhong(payload) {
  const { data } = await axiosClient.post('/nhan-vien/dat-phong', payload)
  return data
}

/** Danh sách phiếu trực tuyến đang Chờ xác nhận kèm kiểm tra phòng. */
export async function layDanhSachChoXacNhan() {
  const { data } = await axiosClient.get('/nhan-vien/dat-phong/cho-xac-nhan')
  return data
}

/** Lịch tất cả phiếu đặt theo ngày hát, loại phòng và trạng thái. */
export async function layLichDatPhong(params) {
  const { data } = await axiosClient.get('/nhan-vien/dat-phong/lich-dat', { params })
  return data
}

/** Nhân viên xác nhận phiếu đặt phòng trực tuyến (gán MaNV). */
export async function xacNhanPhieuDat(maPhieu) {
  const { data } = await axiosClient.patch(`/nhan-vien/dat-phong/${maPhieu}/xac-nhan`)
  return data
}

/** Nhân viên hủy phiếu đặt phòng kèm lý do. */
export async function huyPhieuDat(maPhieu, lyDo) {
  const { data } = await axiosClient.patch(`/nhan-vien/dat-phong/${maPhieu}/huy`, { lyDo })
  return data
}
