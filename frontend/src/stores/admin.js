import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useAdminStore = defineStore('admin', () => {
  const adminUser = ref(JSON.parse(localStorage.getItem('adminUser') || 'null'))
  const adminToken = ref(localStorage.getItem('adminToken') || '')
  const isAuth = ref(!!localStorage.getItem('adminToken'))

  function setAdmin(user, token) {
    adminUser.value = user
    adminToken.value = token
    isAuth.value = true
    localStorage.setItem('adminUser', JSON.stringify(user))
    localStorage.setItem('adminToken', token)
  }

  function logout() {
    adminUser.value = null
    adminToken.value = ''
    isAuth.value = false
    localStorage.removeItem('adminUser')
    localStorage.removeItem('adminToken')
  }

  return { adminUser, adminToken, isAuth, setAdmin, logout }
})
