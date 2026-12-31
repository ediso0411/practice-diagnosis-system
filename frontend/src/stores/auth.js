import { defineStore } from 'pinia'
import { login as loginApi, register as registerApi, getMe } from '@/api/auth'
import {
  getToken,
  setToken,
  removeToken,
  getStoredUser,
  setStoredUser,
  removeStoredUser
} from '@/utils/auth'

export const useAuthStore = defineStore('auth', {
  state: () => ({
    token: getToken(),
    user: getStoredUser()
  }),
  getters: {
    isLoggedIn: (state) => !!state.token,
    isAdmin: (state) => state.user && state.user.role === 'ADMIN',
    roleLabel: (state) => (state.user && state.user.role === 'ADMIN' ? '管理员' : '普通用户'),
    displayName: (state) => {
      if (!state.user) return ''
      return state.user.nickname || state.user.username || ''
    }
  },
  actions: {
    async login(form) {
      const data = await loginApi(form)
      this.token = data.token
      this.user = data.user
      setToken(data.token)
      setStoredUser(data.user)
      return data.user
    },
    async register(form) {
      return registerApi(form)
    },
    async fetchMe() {
      const user = await getMe()
      this.user = user
      setStoredUser(user)
      return user
    },
    setUser(user) {
      this.user = user
      setStoredUser(user)
    },
    logout() {
      this.token = ''
      this.user = null
      removeToken()
      removeStoredUser()
    }
  }
})
