import axios from 'axios'
import { ElMessage } from 'element-plus'
import { CLIENT_ID, LOGIN_PATH } from '../config/sso'
import {
  clearTokens,
  getAccessToken,
  getRefreshToken,
  setTokens
} from './auth'

const STATUS_MESSAGES = {
  400: '请求参数有误，请检查后重试',
  401: '登录状态已失效，请重新登录',
  403: '当前账号没有访问权限',
  404: '请求的资源不存在',
  405: '当前请求方式不受支持',
  408: '请求超时，请稍后重试',
  409: '数据状态冲突，请刷新后重试',
  500: '服务器处理异常，请联系管理员',
  502: '服务网关异常，请稍后重试',
  503: '服务暂时不可用，请稍后重试',
  504: '服务响应超时，请稍后重试'
}

function friendlyMessage(error) {
  const backendMessage = error.response?.data?.msg || error.response?.data?.message
  if (backendMessage) return backendMessage

  const status = error.response?.status
  if (status && STATUS_MESSAGES[status]) return STATUS_MESSAGES[status]

  if (error.code === 'ECONNABORTED' || /timeout/i.test(error.message || '')) {
    return '请求超时，请稍后重试'
  }
  if (/network error/i.test(error.message || '') || error.code === 'ERR_NETWORK') {
    return '无法连接网关，请确认 9999 网关与 9080 CRM / 9000 HR 已启动'
  }
  return '网络请求失败，请稍后重试'
}

const AUTH_PATHS = ['/auth/login', '/auth/token', '/auth/refreshToken', '/auth/logout']

function isAuthPath(url = '') {
  return AUTH_PATHS.includes(String(url).split('?')[0])
}

function redirectToLogin() {
  if (window.location.pathname === LOGIN_PATH) {
    return
  }
  const current = window.location.pathname + window.location.search
  window.location.href = `${LOGIN_PATH}?redirect=${encodeURIComponent(current)}`
}

let refreshPromise = null

function refreshAccessToken() {
  if (refreshPromise) {
    return refreshPromise
  }
  const refreshToken = getRefreshToken()
  if (!refreshToken) {
    return Promise.reject(new Error('no refresh token'))
  }
  refreshPromise = axios
    .post(
      '/api/auth/refreshToken',
      { refreshToken, clientId: CLIENT_ID },
      { withCredentials: true, timeout: 15000 }
    )
    .then((response) => {
      const body = response.data
      const data = body?.data ?? body
      if (!data?.accessToken) {
        throw new Error('refresh failed')
      }
      setTokens(data)
      return data.accessToken
    })
    .finally(() => {
      refreshPromise = null
    })
  return refreshPromise
}

function setAuthorization(config, token) {
  if (!token) return
  if (!config.headers) {
    config.headers = {}
  }
  if (typeof config.headers.set === 'function') {
    config.headers.set('Authorization', `Bearer ${token}`)
    return
  }
  Object.keys(config.headers).forEach((key) => {
    if (key.toLowerCase() === 'authorization') {
      delete config.headers[key]
    }
  })
  config.headers.Authorization = `Bearer ${token}`
}

function createService(baseURL) {
  const service = axios.create({
    baseURL,
    timeout: 15000,
    // 登录 / SSO / refresh / logout 需要携带认证域 SID_B Cookie
    withCredentials: true
  })

  service.interceptors.request.use((config) => {
    setAuthorization(config, getAccessToken())
    return config
  })

  service.interceptors.response.use(
    (response) => {
      const body = response.data
      if (body && typeof body === 'object' && Object.prototype.hasOwnProperty.call(body, 'code')) {
        const successCodes = [0, 200, '0', '200']
        if (!successCodes.includes(body.code)) {
          const message = body.msg || body.message || '请求处理失败'
          ElMessage.error(message)
          return Promise.reject(new Error(message))
        }
        return body.data
      }
      return body
    },
    async (error) => {
      const status = error.response?.status
      const config = error.config || {}

      if (status === 401 && !config._retry && !isAuthPath(config.url)) {
        config._retry = true
        try {
          const token = await refreshAccessToken()
          const headers = axios.AxiosHeaders
            ? axios.AxiosHeaders.from(config.headers || {})
            : { ...(config.headers || {}) }
          if (typeof headers.set === 'function') {
            headers.set('Authorization', `Bearer ${token}`)
          } else {
            headers.Authorization = `Bearer ${token}`
          }
          return service({ ...config, headers })
        } catch {
          clearTokens()
          sessionStorage.removeItem('sso_attempted')
          redirectToLogin()
          return Promise.reject(error)
        }
      }

      if (status === 401) {
        clearTokens()
        sessionStorage.removeItem('sso_attempted')
        redirectToLogin()
      }

      ElMessage.error(friendlyMessage(error))
      return Promise.reject(error)
    }
  )
  return service
}

// 认证接口：/api/auth/**
const service = createService('/api')

// CRM 业务接口：/crm/api/**
export const consoleService = createService('/console/api')
export const hrService = consoleService
export const crmService = consoleService

export default service
