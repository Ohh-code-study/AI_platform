import request from '../../utils/request'

export function getCustomerPage(params) {
  return request.get('/org/customer/page', { params })
}

export function getCustomerDetail(id) {
  return request.get(`/org/customer/${id}`)
}

export function createCustomer(data) {
  return request.post('/org/customer', data)
}

export function updateCustomer(id, data) {
  return request.put(`/org/customer/${id}`, data)
}

export function deleteCustomer(id) {
  return request.delete(`/org/customer/${id}`)
}
