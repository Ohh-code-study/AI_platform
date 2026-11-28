import request from '../../utils/request'

export function getRolePage(params) {
  return request.get('/auth/role/page', { params })
}

export function getRoleList(params) {
  return request.get('/auth/role/list', { params })
}

export function getRoleDetail(id) {
  return request.get(`/auth/role/${id}`)
}

export function createRole(data) {
  return request.post('/auth/role', data)
}

export function updateRole(id, data) {
  return request.put(`/auth/role/${id}`, data)
}

export function deleteRole(id) {
  return request.delete(`/auth/role/${id}`)
}

export function getMenuTree(params) {
  return request.get('/auth/menu/tree', { params })
}

export function getPermissionList(params) {
  return request.get('/auth/permission/list', { params })
}