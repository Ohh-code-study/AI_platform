import { getTenantPage } from '../api/system/tenant'
import { getUserPage } from '../api/system/user'
import { getAppList } from '../api/system/app'
import { normalizeList, normalizePage, toIdString } from './data'

// 下拉数据在会话内缓存，避免每个页面重复拉取；force=true 可强制刷新。
const tenantCache = new Map()
const userCache = new Map()
const appCache = new Map()

function statusKey(status) {
  return status === undefined || status === null || status === '' ? '__all__' : String(status)
}

export async function fetchTenantOptions(status = undefined, force = false) {
  const key = statusKey(status)
  if (tenantCache.has(key) && !force) return tenantCache.get(key)
  const result = await getTenantPage({ pageNum: 1, pageSize: 200, status })
  const list = normalizePage(result).records
  tenantCache.set(key, list)
  return list
}

export function invalidateTenantOptions() {
  tenantCache.clear()
}

export async function fetchUserOptions(tenantId, force = false) {
  const key = toIdString(tenantId) || '__all__'
  if (userCache.has(key) && !force) return userCache.get(key)
  const result = await getUserPage({
    pageNum: 1,
    pageSize: 200,
    tenantId: tenantId || undefined
  })
  const list = normalizePage(result).records
  userCache.set(key, list)
  return list
}

export function invalidateUserOptions() {
  userCache.clear()
}

export async function fetchAppOptions(tenantId, status = undefined, force = false) {
  const key = `${toIdString(tenantId) || '__all__'}:${statusKey(status)}`
  if (appCache.has(key) && !force) return appCache.get(key)
  const result = await getAppList({ tenantId: tenantId || undefined, status })
  const list = normalizeList(result)
  appCache.set(key, list)
  return list
}

export function invalidateAppOptions() {
  appCache.clear()
}

export function tenantLabel(tenant) {
  if (!tenant) return '-'
  const name = tenant.tenantName || tenant.tenantCode || `租户 #${tenant.id}`
  return tenant.tenantCode ? `${name} / ${tenant.tenantCode}` : name
}

export function userLabel(user) {
  if (!user) return '-'
  const name = user.nickname || user.username || `用户 #${user.id}`
  return user.username && user.nickname ? `${name}（${user.username}）` : name
}

export function appLabel(app) {
  if (!app) return '-'
  return app.appName || app.appKey || `应用 #${app.id}`
}
