import { consoleService } from '../utils/request'

export function getCurrentTenant() {
  return consoleService.get('/tenant/current')
}

export function updateCurrentTenant(data) {
  return consoleService.put('/tenant/current', data)
}

export function getTenantApps() {
  return consoleService.get('/apps/list')
}

export const deptApi = {
  tree: (params) => consoleService.get('/dept/tree', { params }),
  page: (params) => consoleService.get('/dept/page', { params }),
  create: (data) => consoleService.post('/dept', data),
  update: (id, data) => consoleService.put(`/dept/${id}`, data),
  remove: (id) => consoleService.delete(`/dept/${id}`)
}

export const userApi = {
  page: (params) => consoleService.get('/user/page', { params }),
  create: (data) => consoleService.post('/user', data),
  update: (id, data) => consoleService.put(`/user/${id}`, data),
  remove: (id) => consoleService.delete(`/user/${id}`)
}

export const roleApi = {
  page: (params) => consoleService.get('/role/page', { params }),
  create: (data) => consoleService.post('/role', data),
  update: (id, data) => consoleService.put(`/role/${id}`, data),
  remove: (id) => consoleService.delete(`/role/${id}`)
}

export const userRoleApi = {
  page: (params) => consoleService.get('/user-role/page', { params }),
  create: (data) => consoleService.post('/user-role', data),
  remove: (id) => consoleService.delete(`/user-role/${id}`)
}
