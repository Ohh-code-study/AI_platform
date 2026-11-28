import { crmService } from '../utils/request'

export function getCustomerPage(params) {
  return crmService.get('/customer/page', { params })
}

export function getCustomerOptions() {
  return crmService.get('/customer/options')
}

export function getCustomer(id) {
  return crmService.get(`/customer/${id}`)
}

export function createCustomer(data) {
  return crmService.post('/customer', data)
}

export function updateCustomer(id, data) {
  return crmService.put(`/customer/${id}`, data)
}

export function deleteCustomer(id) {
  return crmService.delete(`/customer/${id}`)
}
