import request from '../../utils/request'

export function getPermissionPage(params) {
  return request.get('/auth/permission/page', { params })
}

export function getPermissionList(params) {
  return request.get('/auth/permission/list', { params })
}

export function getPermissionDetail(id) {
  return request.get(`/auth/permission/${id}`)
}

export function createPermission(data) {
  return request.post('/auth/permission', data)
}

export function updatePermission(id, data) {
  return request.put(`/auth/permission/${id}`, data)
}

export function deletePermission(id) {
  return request.delete(`/auth/permission/${id}`)
}

/** 扫描 @RequiresPermission，按 app_id + perm_code upsert（内网工具接口）。 */
export function scanPermissions(params) {
  return request.post('/auth/tool/permission/scan', null, { params })
}
