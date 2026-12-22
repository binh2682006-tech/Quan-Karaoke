import axiosClient from './axiosClient'

export async function getMenuMe() {
  const { data } = await axiosClient.get('/menu/me')
  return data
}
