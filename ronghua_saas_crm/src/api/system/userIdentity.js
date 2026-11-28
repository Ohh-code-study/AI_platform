import request from '../../utils/request'

export function getUserIdentityPage(params) {
  return request.get('/org/user-identity/page', { params })
}

export function getUserIdentityDetail(id) {
  return request.get(`/org/user-identity/${id}`)
}

export function createUserIdentity(data) {
  return request.post('/org/user-identity', data)
}

export function updateUserIdentity(id, data) {
  return request.put(`/org/user-identity/${id}`, data)
}

export function deleteUserIdentity(id) {
  return request.delete(`/org/user-identity/${id}`)
}
