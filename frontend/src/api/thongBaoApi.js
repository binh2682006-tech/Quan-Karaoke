import axiosClient from './axiosClient'

export async function getThongBaoDongBo() {
  const { data } = await axiosClient.get('/thong-bao/dong-bo')
  return data
}

export async function getThongBao() {
  const { data } = await axiosClient.get('/thong-bao')
  return data
}

export async function danhDauDaDoc(maTB) {
  const { data } = await axiosClient.patch(`/thong-bao/${maTB}/read`)
  return data
}

export async function danhDauDaDocTatCa() {
  const { data } = await axiosClient.patch('/thong-bao/read-all')
  return data
}
