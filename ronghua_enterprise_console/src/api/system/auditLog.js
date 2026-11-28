import request from '../../utils/request'

export function getAuditLogPage(params) {
  return request.get('/auth/audit-log/page', { params })
}

export function getAuditLogDetail(id) {
  return request.get(`/auth/audit-log/${id}`)
}

export function createAuditLog(data) {
  return request.post('/auth/audit-log', data)
}

export function updateAuditLog(id, data) {
  return request.put(`/auth/audit-log/${id}`, data)
}

export function deleteAuditLog(id) {
  return request.delete(`/auth/audit-log/${id}`)
}
