import axios from 'axios'
import { ElMessage } from 'element-plus'

/**
 * Axios 实例封装
 * - baseURL: 代理到后端 localhost:8080
 * - 自动携带 Authorization Token
 * - 统一处理错误提示
 */
const api = axios.create({
  baseURL: '/api',
  timeout: 30000,
})

// 请求拦截器：自动附加 Token
api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => Promise.reject(error)
)

// 响应拦截器：统一处理错误
api.interceptors.response.use(
  (response) => {
    const data = response.data
    // 后端统一返回 { code, message, data }
    if (data.code && data.code !== 200) {
      ElMessage.error(data.message || '请求失败')
      return Promise.reject(new Error(data.message))
    }
    return data
  },
  (error) => {
    if (error.response) {
      const status = error.response.status
      const msg = error.response.data?.message
      if (status === 401) {
        // 未登录 → 清除状态并跳转登录页
        ElMessage.error(msg || '请先登录')
        localStorage.removeItem('token')
        localStorage.removeItem('user')
        window.location.replace('/login')
      } else if (status === 403) {
        // 权限不足（token有效但无权限访问该资源）
        ElMessage.error(msg || '权限不足')
      } else {
        ElMessage.error(msg || '服务器错误')
      }
    } else {
      ElMessage.error('网络连接失败，请检查网络')
    }
    return Promise.reject(error)
  }
)

export default api
