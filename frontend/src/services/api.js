import axios from 'axios'

const api = axios.create({ baseURL: 'http://localhost:8080/api' })

api.interceptors.request.use((config) => {
  const token = sessionStorage.getItem('yepeto_token')
  if (token && !config.headers.Authorization) {
    config.headers.Authorization = token
  }
  return config
})

api.interceptors.response.use(
  (r) => r,
  (err) => {
    if (err.response?.status === 401 && sessionStorage.getItem('yepeto_token')) {
      sessionStorage.removeItem('yepeto_token')
      sessionStorage.removeItem('yepeto_usuario')
      window.location.href = '/login'
    }
    return Promise.reject(err)
  },
)

export default api