import axios from 'axios'
import { ElMessage } from 'element-plus'
import { getToken, removeToken, removeStoredUser } from '@/utils/auth'

const service = axios.create({
  baseURL: '/api',
  timeout: 20000
})

// 请求拦截器：统一携带 token
service.interceptors.request.use(
  (config) => {
    const token = getToken()
    if (token) {
      config.headers = config.headers || {}
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => Promise.reject(error)
)

function redirectToLogin() {
  removeToken()
  removeStoredUser()
  if (window.location.pathname !== '/login') {
    window.location.href = '/login'
  }
}

// 响应拦截器：统一处理 { code, message, data }
service.interceptors.response.use(
  (response) => {
    const res = response.data
    // 非标准结构（如文件流）直接返回
    if (!res || typeof res !== 'object' || !('code' in res)) {
      return res
    }
    if (res.code === 200) {
      return res.data
    }
    if (res.code === 401) {
      ElMessage.error(res.message || '登录已失效，请重新登录')
      redirectToLogin()
      return Promise.reject(new Error(res.message || '未登录'))
    }
    if (res.code === 403) {
      ElMessage.error(res.message || '无权限执行该操作')
      return Promise.reject(new Error(res.message || '无权限'))
    }
    ElMessage.error(res.message || '请求失败')
    return Promise.reject(new Error(res.message || '请求失败'))
  },
  (error) => {
    let message = '网络异常，请稍后重试'
    if (error && error.response) {
      const status = error.response.status
      if (status === 401) {
        ElMessage.error('登录已失效，请重新登录')
        redirectToLogin()
        return Promise.reject(error)
      }
      message = `请求失败（${status}）`
    } else if (error && error.message && error.message.indexOf('timeout') >= 0) {
      message = '请求超时，请稍后重试'
    }
    ElMessage.error(message)
    return Promise.reject(error)
  }
)

export default service
