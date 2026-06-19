import axios from 'axios'

const adminApi = axios.create({
  baseURL: '/api',
  timeout: 15000,
  headers: { 'Content-Type': 'application/json' }
})

// Request interceptor - attach admin token
adminApi.interceptors.request.use(config => {
  const token = localStorage.getItem('adminToken')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
}, error => Promise.reject(error))

// Response interceptor - handle errors
adminApi.interceptors.response.use(
  response => response.data,
  error => {
    if (error.response?.status === 401) {
      localStorage.removeItem('adminToken')
      localStorage.removeItem('adminUser')
      window.location.href = '/admin/login'
    }
    return Promise.reject(error)
  }
)

// Admin login
export function adminLogin(username, password) {
  return adminApi.post('/user/login', { username, password })
}

// Get stats
export function getStats() {
  return adminApi.get('/novel/admin/stats')
}

// List all novels (admin)
export function getAdminNovels(page = 1, size = 20) {
  return adminApi.get('/novel/admin/list', { params: { page, size } })
}

// Delete novel
export function deleteNovel(id) {
  return adminApi.delete(`/novel/${id}`)
}

// List all users
export function getUsers(page = 1, size = 20) {
  return adminApi.get('/user/list', { params: { page, size } })
}
