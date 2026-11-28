import request from '../../utils/request'

export function getUserPage(params) {
  return request.get('/org/user/page', { params })
}

export function getUserDetail(id) {
  return request.get(`/org/user/${id}`)
}

export function createUser(data) {
  return request.post('/org/user', data)
}

export function updateUser(id, data) {
  return request.put(`/org/user/${id}`, data)
}

export function deleteUser(id) {
  return request.delete(`/org/user/${id}`)
}