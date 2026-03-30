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
      if (import.meta.env.DEV) {
        console.log('📂 开始从localStorage加载用户信息...')
      }
      const savedUserId = localStorage.getItem('userId')
      const savedUsername = localStorage.getItem('username')
      const savedEmail = localStorage.getItem('email')

      if (import.meta.env.DEV) {
        console.log('📋 localStorage内容:', { savedUserId, savedUsername, savedEmail })
      }

      if (savedUserId && savedUsername) {
        const parsedUserId = parseInt(savedUserId)
        if (!isNaN(parsedUserId)) {
          userId.value = parsedUserId
          username.value = savedUsername
          email.value = savedEmail || ''
          isLoggedIn.value = true
          if (import.meta.env.DEV) {
            console.log('✅ 成功加载用户信息:', { userId: userId.value, username: username.value, isLoggedIn: isLoggedIn.value })
          }
        } else if (import.meta.env.DEV) {
          console.error('❌ userId解析失败:', savedUserId)
        }
      } else if (import.meta.env.DEV) {
        console.log('⚠️ localStorage中没有用户信息')
      }
    } catch (error) {
      if (import.meta.env.DEV) {
        console.error('❌ 从localStorage加载用户信息失败:', error)
      }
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
    console.log('🔐 开始登录:', usernameParam)
    const response = await api.post('/auth/login', {
      username: usernameParam,
      password
    })

    console.log('📥 登录响应:', response.data)

    if (response.data.code === 200) {
      const data = response.data.data
      userId.value = data.userId
      username.value = data.username
      email.value = data.email || ''
      isLoggedIn.value = true

      console.log('✅ 登录成功，保存用户信息:', { userId: userId.value, username: username.value, isLoggedIn: isLoggedIn.value })

      saveToStorage()
      console.log('💾 已保存到localStorage')
    } else {
      console.error('❌ 登录失败:', response.data.message)
      throw new Error(response.data.message || '登录失败')
    }
  }

  const register = async (usernameParam: string, password: string, emailParam?: string) => {
    const response = await api.post('/auth/register', {
      username: usernameParam,
      password,
      email: emailParam
    })

    if (response.data.code === 200) {
      const data = response.data.data
      userId.value = data.userId
      username.value = data.username
      email.value = data.email || ''
      isLoggedIn.value = true

      saveToStorage()
    } else {
      throw new Error(response.data.message || '注册失败')
    }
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
