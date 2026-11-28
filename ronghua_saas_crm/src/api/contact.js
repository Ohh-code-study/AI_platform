import { crmService } from '../utils/request'

export function getContactPage(params) {
  return crmService.get('/contact/page', { params })
}

export function createContact(data) {
  return crmService.post('/contact', data)
}

export function updateContact(id, data) {
  return crmService.put(`/contact/${id}`, data)
}

export function deleteContact(id) {
  return crmService.delete(`/contact/${id}`)
}
