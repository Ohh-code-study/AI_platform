import request from '../../utils/request'

export function getDeptPage(params) {
  return request.get('/org/dept/page', { params })
}

export function getDeptTree(params) {
  return request.get('/org/dept/tree', { params })
}

export function createDept(data) {
  return request.post('/org/dept', data)
}

export function updateDept(id, data) {
  return request.put(`/org/dept/${id}`, data)
}

export function deleteDept(id) {
  return request.delete(`/org/dept/${id}`)
}