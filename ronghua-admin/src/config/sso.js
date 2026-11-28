// SSO 前端配置：每个前端通过 Vite 环境变量声明自己是谁（clientId / realm）。
export const CLIENT_ID = import.meta.env.VITE_CLIENT_ID || 'ronghua-admin'
export const REALM = import.meta.env.VITE_REALM || 'PLATFORM'
export const APP_ID = Number(import.meta.env.VITE_APP_ID || 1)
export const SSO_BASE = import.meta.env.VITE_SSO_BASE || 'http://localhost:9999'
export const LOGIN_PATH = import.meta.env.VITE_LOGIN_PATH || '/login'
export const APPLY_PATH = import.meta.env.VITE_APPLY_PATH || '/apply'
export const CALLBACK_PATH = import.meta.env.VITE_CALLBACK_PATH || '/sso/callback'
export const B_MODE = String(import.meta.env.VITE_B_MODE || 'false') === 'true'
export const APP_NAME =
  import.meta.env.VITE_APP_NAME || (B_MODE ? '荣华企业工作台' : '荣华管理后台')

export function getCallbackUri() {
  return window.location.origin + CALLBACK_PATH
}

/**
 * 拼 SSO 入口。必须整页跳转，浏览器才会带上认证域 Cookie 并跟随 302。
 */
export function buildSsoUrlWith(clientId, redirectUri, state) {
  const url = new URL('/api/auth/sso', SSO_BASE)
  url.searchParams.set('clientId', clientId)
  url.searchParams.set('redirectUri', redirectUri)
  url.searchParams.set('loginUrl', window.location.origin + LOGIN_PATH)
  url.searchParams.set('realm', REALM)
  if (state) {
    url.searchParams.set('state', state)
  }
  return url.toString()
}

export function buildSsoUrl(state) {
  return buildSsoUrlWith(CLIENT_ID, getCallbackUri(), state)
}

/**
 * state 只接受站内路径，避免开放重定向。
 */
export function safeRedirect(state, fallback = '/') {
  if (typeof state === 'string' && state.startsWith('/') && !state.startsWith('//')) {
    return state
  }
  return fallback
}

export function defaultHome() {
  return B_MODE ? '/workbench' : '/'
}
