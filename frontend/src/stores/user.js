import { defineStore } from 'pinia'
import { login as loginApi, register as registerApi } from '@/api/auth'

/**
 * 用户状态：Token 与用户信息持久化到 localStorage
 */
export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    user: JSON.parse(localStorage.getItem('user') || 'null'),
  }),

  getters: {
    isLoggedIn: (state) => !!state.token,
    isAdmin: (state) => state.user?.role === 'ADMIN',
  },

  actions: {
    async login(form) {
      const data = await loginApi(form)
      this.setAuth(data)
    },
    async register(form) {
      const data = await registerApi(form)
      this.setAuth(data)
    },
    setAuth({ token, user }) {
      this.token = token
      this.user = user
      localStorage.setItem('token', token)
      localStorage.setItem('user', JSON.stringify(user))
    },
    logout() {
      this.token = ''
      this.user = null
      localStorage.removeItem('token')
      localStorage.removeItem('user')
    },
  },
})
