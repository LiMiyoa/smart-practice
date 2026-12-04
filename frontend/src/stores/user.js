import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const username = ref(localStorage.getItem('username') || '')
  const isLoggedIn = ref(!!token.value)

  const login = (userToken, userName) => {
    token.value = userToken
    username.value = userName
    isLoggedIn.value = true
    localStorage.setItem('token', userToken)
    localStorage.setItem('username', userName)
  }

  const logout = () => {
    token.value = ''
    username.value = ''
    isLoggedIn.value = false
    localStorage.removeItem('token')
    localStorage.removeItem('username')
  }

  const checkLogin = () => {
    const t = localStorage.getItem('token')
    if (t) {
      token.value = t
      username.value = localStorage.getItem('username') || ''
      isLoggedIn.value = true
    }
  }

  return { token, username, isLoggedIn, login, logout, checkLogin }
})