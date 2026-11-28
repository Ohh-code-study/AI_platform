import request from '../../utils/request'

export function getTenantAppPage(params) {
  return request.get('/auth/tenant-app/page', { params })
}

export function getTenantAppDetail(id) {
  return request.get(`/auth/tenant-app/${id}`)
}

export function createTenantApp(data) {
  return request.post('/auth/tenant-app', data)
}

export function updateTenantApp(id, data) {
  return request.put(`/auth/tenant-app/${id}`, data)
}

export function deleteTenantApp(id) {
  return request.delete(`/auth/tenant-app/${id}`)
}
