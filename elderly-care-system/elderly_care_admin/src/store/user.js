import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('elderly_token') || '')
  const userInfo = ref(JSON.parse(localStorage.getItem('elderly_user') || '{}'))
  const role = ref(localStorage.getItem('elderly_role') || '')
  const orgId = ref(Number(localStorage.getItem('elderly_orgId') || '2'))

  const isLoggedIn = computed(() => !!token.value)

  const setUser = (data) => {
    token.value = data.token || 'demo-token'
    userInfo.value = data.userInfo || data
    role.value = data.role || 'institution'
    orgId.value = data.orgId || 2
    localStorage.setItem('elderly_token', token.value)
    localStorage.setItem('elderly_user', JSON.stringify(userInfo.value))
    localStorage.setItem('elderly_role', role.value)
    localStorage.setItem('elderly_orgId', String(orgId.value))
  }

  const setRole = (newRole) => {
    role.value = newRole
    localStorage.setItem('elderly_role', newRole)
  }

  const setOrgId = (id) => {
    orgId.value = Number(id)
    localStorage.setItem('elderly_orgId', String(id))
  }

  const logout = () => {
    token.value = ''
    userInfo.value = {}
    role.value = ''
    orgId.value = 2
    localStorage.removeItem('elderly_token')
    localStorage.removeItem('elderly_user')
    localStorage.removeItem('elderly_role')
    localStorage.removeItem('elderly_orgId')
  }

  return {
    token,
    userInfo,
    role,
    orgId,
    isLoggedIn,
    setUser,
    setRole,
    setOrgId,
    logout
  }
})
