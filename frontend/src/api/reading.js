import api from './index'
export const addToBookshelf = novelId => api.post(`/reading/bookshelf/add/${novelId}`)
export const removeFromBookshelf = novelId => api.delete(`/reading/bookshelf/remove/${novelId}`)
export const checkBookshelf = novelId => api.get(`/reading/bookshelf/check/${novelId}`)
export const getBookshelf = (page = 1, size = 20) => api.get('/reading/bookshelf', { params: { page, size } })
export const saveReadingRecord = data => api.post('/reading/record', data)
export const getReadingHistory = (page = 1, size = 20) => api.get('/reading/history', { params: { page, size } })
export const getLatestRecord = novelId => api.get(`/reading/latest/${novelId}`)
