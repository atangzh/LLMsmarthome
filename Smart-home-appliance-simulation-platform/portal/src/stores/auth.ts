import { defineStore } from 'pinia'
import { ref } from 'vue'
import axios from 'axios'

const api = axios.create({
  baseURL: '/api',
  timeout: 5000
})

export const useAuthStore = defineStore('auth', () => {
  const userId = ref<number | null>(null)
  const username = ref<string>('')
  const email = ref<string>('')
  const isLoggedIn = ref(false)

  const loadFromStorage = () => {
    try {
      const savedUserId = localStorage.getItem('userId')
      const savedUsername = localStorage.getItem('username')
      const savedEmail = localStorage.getItem('email')

      if (savedUserId && savedUsername) {
        const parsedUserId = parseInt(savedUserId)
        if (!isNaN(parsedUserId)) {
          userId.value = parsedUserId
          username.value = savedUsername
          email.value = savedEmail || ''
          isLoggedIn.value = true
        }
      }
    } catch (error) {
      console.error('❌ 从localStorage加载用户信息失败:', error)
    }
  }

  const saveToStorage = () => {
    if (userId.value && username.value) {
      localStorage.setItem('userId', userId.value.toString())
      localStorage.setItem('username', username.value)
      if (email.value) {
        localStorage.setItem('email', email.value)
      }
    }
  }

  const clearStorage = () => {
    localStorage.removeItem('userId')
    localStorage.removeItem('username')
    localStorage.removeItem('email')
  }

  const login = async (usernameParam: string, password: string) => {
    const response = await api.post('/auth/login', {
      username: usernameParam,
      password
    })

    const data = response.data.data
    userId.value = data.userId
    username.value = data.username
    email.value = data.email || ''
    isLoggedIn.value = true

    saveToStorage()
  }

  const register = async (usernameParam: string, password: string, emailParam?: string) => {
    const response = await api.post('/auth/register', {
      username: usernameParam,
      password,
      email: emailParam
    })

    const data = response.data.data
    userId.value = data.userId
    username.value = data.username
    email.value = data.email || ''
    isLoggedIn.value = true

    saveToStorage()
  }

  const logout = () => {
    userId.value = null
    username.value = ''
    email.value = ''
    isLoggedIn.value = false

    clearStorage()
  }

  return {
    userId,
    username,
    email,
    isLoggedIn,
    loadFromStorage,
    login,
    register,
    logout
  }
})
