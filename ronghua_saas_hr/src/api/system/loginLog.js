import request from '../../utils/request'

export function getLoginLogPage(params) {
  return request.get('/auth/login-log/page', { params })
}

export function getLoginLogDetail(id) {
  return request.get(`/auth/login-log/${id}`)
}

export function createLoginLog(data) {
  return request.post('/auth/login-log', data)
}

export function updateLoginLog(id, data) {
  return request.put(`/auth/login-log/${id}`, data)
}

export function deleteLoginLog(id) {
  return request.delete(`/auth/login-log/${id}`)
}
