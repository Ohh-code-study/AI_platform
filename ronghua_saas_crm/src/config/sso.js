// CRM 是 B 域应用：clientId=ronghua-crm，页面 base=/crm/
export const CLIENT_ID = import.meta.env.VITE_CLIENT_ID || 'ronghua-crm'
export const REALM = import.meta.env.VITE_REALM || 'B'
export const APP_ID = Number(import.meta.env.VITE_APP_ID || 6)
export const SSO_BASE = import.meta.env.VITE_SSO_BASE || 'http://localhost:9999'

// 浏览器地址（带 /crm 前缀）
export const LOGIN_PATH = import.meta.env.VITE_LOGIN_PATH || '/crm/login'
export const CALLBACK_PATH = import.meta.env.VITE_CALLBACK_PATH || '/crm/sso/callback'

// Vue Router 路径（createWebHistory('/crm/') 会剥掉 /crm 前缀）
export const LOGIN_ROUTE = '/login'
export const CALLBACK_ROUTE = '/sso/callback'
export const DEFAULT_HOME = '/dashboard'

export const APP_NAME = import.meta.env.VITE_APP_NAME || '荣华 CRM'

export function getCallbackUri() {
  return window.location.origin + CALLBACK_PATH
}

/**
 * 必须整页跳转，浏览器才会带上认证域 SID_B Cookie 并跟随 302。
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

export function safeRedirect(state, fallback = DEFAULT_HOME) {
  if (typeof state === 'string' && state.startsWith('/') && !state.startsWith('//')) {
    return state
  }
  return fallback
}

export function defaultHome() {
  return DEFAULT_HOME
}
