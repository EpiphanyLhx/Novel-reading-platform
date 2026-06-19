import api from './index'
export const login = data => api.post('/user/login', data)
export const register = data => api.post('/user/register', data)
export const getProfile = () => api.get('/user/profile')
export const updateProfile = data => api.put('/user/profile', data)
export const getUserInfo = id => api.get(`/user/info/${id}`)
