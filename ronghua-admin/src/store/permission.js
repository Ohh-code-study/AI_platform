import { reactive } from 'vue'
import { getMyCodes, getMyMenus } from '../api/auth'
import { APP_ID } from '../config/sso'

/**
 * 权限/菜单轻量 store：登录后按 appId 拉取，退出时清空。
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
    const [menus, codes] = await Promise.all([
      getMyMenus({ appId: APP_ID }),
      getMyCodes({ appId: APP_ID })
    ])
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
