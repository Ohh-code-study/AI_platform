import request from '../utils/request'

/** 账号密码登录：后端会写 SID Cookie，并返回 access/refresh（便于联调）。 */
export function login(data) {
  return request.post('/auth/login', data)
}

/** 一次性 code 换 Token。 */
export function exchangeCode(data) {
  return request.post('/auth/token', data)
}

/** 刷新 accessToken（需要 SID Cookie）。 */
export function refreshToken(data) {
  return request.post('/auth/refreshToken', data)
}

/** 退出当前登录域。 */
export function logout(params) {
  return request.post('/auth/logout', null, { params })
}

/** 当前用户菜单（平铺列表，含按钮节点）。 */
export function getMyMenus(params) {
  return request.get('/auth/perm/my-menus', { params })
}

/** 当前用户权限码。 */
export function getMyCodes(params) {
  return request.get('/auth/perm/my-codes', { params })
}
