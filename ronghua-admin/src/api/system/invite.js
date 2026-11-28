import request from '../../utils/request'

export function getInvitePage(params) {
  return request.get('/org/invite/page', { params })
}

export function getInviteDetail(id) {
  return request.get(`/org/invite/${id}`)
}

export function createInvite(data) {
  return request.post('/org/invite', data)
}

export function updateInvite(id, data) {
  return request.put(`/org/invite/${id}`, data)
}

export function deleteInvite(id) {
  return request.delete(`/org/invite/${id}`)
}
