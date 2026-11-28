import { reactive } from 'vue'
import { getCrmCodes, getCrmMenus } from '../api/portal'

/**
 * CRM 菜单/权限态：登录后按 CRM appId=6 从 9080 门户拉取。
 */
export const permissionStore = reactive({
  menus: [],
  codes: [],
  loaded: false,
  loading: false
})

export async function loadPermissions(force = false) {
  if (permissionStore.loading) {
    return
  }
  if (permissionStore.loaded && !force) {
    return
  }
  permissionStore.loading = true
  try {
    const [menus, codes] = await Promise.all([getCrmMenus(), getCrmCodes()])
    permissionStore.menus = Array.isArray(menus) ? menus : []
    permissionStore.codes = Array.isArray(codes) ? codes : []
  } catch {
    permissionStore.menus = []
    permissionStore.codes = []
  } finally {
    permissionStore.loading = false
    permissionStore.loaded = true
  }
}

export function hasPerm(code) {
  if (!code) {
    return true
  }
  return permissionStore.codes.includes(code)
}

export function clearPermissions() {
  permissionStore.menus = []
  permissionStore.codes = []
  permissionStore.loaded = false
}
