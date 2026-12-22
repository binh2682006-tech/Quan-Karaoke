import axiosClient, { TOKEN_KEY, USER_KEY } from './axiosClient'

export async function login({ username, password, portal }) {
  const { data } = await axiosClient.post('/auth/login', { username, password, portal })
  return data
}

export async function registerCustomer({ soDienThoai, hoTen, email, matKhau }) {
  const { data } = await axiosClient.post('/auth/register', { soDienThoai, hoTen, email, matKhau })
  return data
}

export async function logout() {
  const { data } = await axiosClient.post('/auth/logout')
  return data
}

export async function getMe() {
  const { data } = await axiosClient.get('/auth/me')
  return data
}

export function saveSession(auth) {
  localStorage.setItem(TOKEN_KEY, auth.token)
  localStorage.setItem(USER_KEY, JSON.stringify(auth))
}

export function clearSession() {
  localStorage.removeItem(TOKEN_KEY)
  localStorage.removeItem(USER_KEY)
}

export function getStoredSession() {
  try {
    const raw = localStorage.getItem(USER_KEY)
    return raw ? JSON.parse(raw) : null
  } catch {
    return null
  }
}
