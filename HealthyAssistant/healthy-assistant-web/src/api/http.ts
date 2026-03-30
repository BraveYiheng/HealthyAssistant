import axios from 'axios'
import { useAuth } from '../composables/useAuth'

const instance = axios.create({
  baseURL: 'http://localhost:8080/api',
  timeout: 10000,
})

instance.interceptors.request.use((config) => {
  const { token } = useAuth()
  if (token.value) {
    config.headers = config.headers || {}
    config.headers.Authorization = `Bearer ${token.value}`
  }
  return config
})

instance.interceptors.response.use(
  (resp) => resp,
  (error) => {
    if (error.response && error.response.status === 401) {
      const { clearAuth } = useAuth()
      clearAuth()
      window.location.href = '/login'
    }
    return Promise.reject(error)
  },
)

export default instance

