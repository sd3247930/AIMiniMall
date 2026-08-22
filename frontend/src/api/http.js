import axios from 'axios'
import { ElMessage } from 'element-plus'

/**
 * Axios 实例：
 * - 请求拦截器自动附带 JWT Token
 * - 响应拦截器解包统一结构 { code, message, data }
 */
const http = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api',
  timeout: 10000,
})

http.interceptors.request.use((config) => {
  const token = localStorage.getItem('token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

http.interceptors.response.use(
  (response) => {
    const body = response.data
    if (body.code === 0) {
      return body.data
    }
    ElMessage.error(body.message || '请求失败')
    return Promise.reject(new Error(body.message || '请求失败'))
  },
  (error) => {
    const status = error.response?.status
    const message = error.response?.data?.message || error.message || '网络错误'
    if (status === 401) {
      // 登录失效：清空本地凭证并回到登录页
      localStorage.removeItem('token')
      localStorage.removeItem('user')
      ElMessage.error('请先登录')
      window.location.href = '/login'
    } else if (status === 403) {
      ElMessage.error('没有权限访问')
    } else {
      ElMessage.error(message)
    }
    return Promise.reject(error)
  },
)

export default http
