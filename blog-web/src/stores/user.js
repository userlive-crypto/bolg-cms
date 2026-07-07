import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { getToken, setToken, removeToken } from '@/utils/auth'
import { login as loginApi } from '@/api/auth'
import router from '@/router'

const USER_KEY = 'blog_user'

function loadUser() {
  try {
    const raw = localStorage.getItem(USER_KEY)
    return raw ? JSON.parse(raw) : null
  } catch {
    localStorage.removeItem(USER_KEY)
    return null
  }
}

export const useUserStore = defineStore('user', () => {
  const token = ref(getToken())
  const userInfo = ref(loadUser())

  const isLoggedIn = computed(() => !!token.value)
  const isAdmin = computed(() => String(userInfo.value?.role || '').toUpperCase() === 'ADMIN')

  async function login(username, password) {
    const res = await loginApi({ username, password })
    token.value = res.token
    userInfo.value = res.userInfo
    setToken(res.token)
    localStorage.setItem(USER_KEY, JSON.stringify(res.userInfo))
  }

  function logout() {
    token.value = null
    userInfo.value = null
    removeToken()
    localStorage.removeItem(USER_KEY)
    router.push('/login')
  }

  return { token, userInfo, isLoggedIn, isAdmin, login, logout }
})
