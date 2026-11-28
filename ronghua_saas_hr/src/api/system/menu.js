import request from '../../utils/request'

export function getMenuPage(params) {
  return request.get('/auth/menu/page', { params })
}

export function getMenuTree(params) {
  return request.get('/auth/menu/tree', { params })
}

export function getMenuDetail(id) {
  return request.get(`/auth/menu/${id}`)
}

export function createMenu(data) {
  return request.post('/auth/menu', data)
}

export function updateMenu(id, data) {
  return request.put(`/auth/menu/${id}`, data)
}

export function deleteMenu(id) {
  return request.delete(`/auth/menu/${id}`)
}
