// 每个前端自己的 Token 存储；不同 origin 的 localStorage 互不共享。
export const ACCESS_KEY = 'ronghua_access_token'
export const REFRESH_KEY = 'ronghua_refresh_token'

export function getAccessToken() {
  return localStorage.getItem(ACCESS_KEY) || ''
}

export function getRefreshToken() {
  return localStorage.getItem(REFRESH_KEY) || ''
}

export function setTokens(data) {
  if (data?.accessToken) {
    localStorage.setItem(ACCESS_KEY, data.accessToken)
  }
  if (data?.refreshToken) {
    localStorage.setItem(REFRESH_KEY, data.refreshToken)
  }
}

export function clearTokens() {
  localStorage.removeItem(ACCESS_KEY)
  localStorage.removeItem(REFRESH_KEY)
}

export function hasAccessToken() {
  return Boolean(getAccessToken())
}

/**
 * 解析 JWT payload（不验签，只用于展示当前用户名 / realm）。
 */
export function decodeToken(token = getAccessToken()) {
  if (!token || token.split('.').length < 2) {
    return null
  }
  try {
    const payload = token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/')
    const padded = payload + '='.repeat((4 - (payload.length % 4)) % 4)
    return JSON.parse(atob(padded))
  } catch {
    return null
  }
}
