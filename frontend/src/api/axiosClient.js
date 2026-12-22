import axios from 'axios'

export const TOKEN_KEY = 'karaoke_token'
export const USER_KEY = 'karaoke_user'

const axiosClient = axios.create({
  baseURL: 'http://localhost:8080/api',
  headers: {
    'Content-Type': 'application/json',
  },
})

axiosClient.interceptors.request.use((config) => {
  const token = localStorage.getItem(TOKEN_KEY)
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

axiosClient.interceptors.response.use(
  (response) => response,
  (error) => {
    const status = error?.response?.status
    const isAuthCall = (error?.config?.url || '').startsWith('/auth/')
    if (status === 401 && !isAuthCall) {
      localStorage.removeItem(TOKEN_KEY)
      localStorage.removeItem(USER_KEY)
      const current = window.location.pathname + window.location.search
      if (!window.location.pathname.startsWith('/dang-nhap')) {
        window.location.href = `/dang-nhap?next=${encodeURIComponent(current)}`
      }
    }
    return Promise.reject(error)
  },
)

export default axiosClient
