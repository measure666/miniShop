import axios from 'axios'
import { ref } from 'vue'
import { ElMessage } from 'element-plus'

// 创建 Axios 实例
const request = axios.create({
  baseURL: '/api',
  timeout: 5000
})

// Token 保存在当前标签页，用户资料由路由守卫在进入页面时重新查询。
const TOKEN_KEY = 'minishop_token'
export const userInfo = ref({})

export function setToken(value) {
  sessionStorage.setItem(TOKEN_KEY, value)
  userInfo.value = {}
}

export function getToken() {
  return sessionStorage.getItem(TOKEN_KEY)
}

export function clearToken() {
  sessionStorage.removeItem(TOKEN_KEY)
  userInfo.value = {}
}

// 只向本项目的受保护接口发送 Token。
request.interceptors.request.use((config) => {
  const url = new URL(request.getUri(config), window.location.origin)
  const isMiniShop = url.origin === window.location.origin && url.pathname.startsWith('/api/')
  const isPublic = ['/api/user/login', '/api/user/register'].includes(url.pathname)
  const token = getToken()

  config.requiresAuth = isMiniShop && !isPublic
  if (config.requiresAuth && token) {
    config.headers.token = token
  }

  return config
})

// 由路由文件传入 router，避免两个文件互相导入。
export function installAuthInterceptor(router) {
  request.interceptors.response.use(
    response => response,
    error => {
      const config = error.config
      const sentToken = config?.headers?.token
      const token = getToken()

      // 忽略旧请求的 401，避免清除后来登录的新账号。
      if (error.response?.status === 401 && config?.requiresAuth && (!token || sentToken === token)) {
        clearToken()
        // 路由守卫和退出函数会自行跳转。
        if (!config.handleRedirect && router.currentRoute.value.meta.requiresAuth) {
          ElMessage.warning('登录已失效，请重新登录')
          router.replace('/login')
        }
      }

      return Promise.reject(error)
    }
  )
}

export function errorMessage(error) {
  if (!error.isAxiosError) return error.message || '操作失败，请重试'
  if (error.response?.data?.msg) return error.response.data.msg
  if (error.code === 'ECONNABORTED') return '请求超时，请稍后重试'
  if (!error.response) return '连接失败，请检查网络和后端服务'
  return '请求失败，请稍后重试'
}

export default request
