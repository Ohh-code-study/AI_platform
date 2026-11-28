import { crmService } from '../utils/request'

export function getLeadPage(params) {
  return crmService.get('/lead/page', { params })
}

export function createLead(data) {
  return crmService.post('/lead', data)
}

export function updateLead(id, data) {
  return crmService.put(`/lead/${id}`, data)
}

export function deleteLead(id) {
  return crmService.delete(`/lead/${id}`)
}

export function assignLead(id, ownerId) {
  return crmService.post(`/lead/${id}/assign`, { ownerId })
}

export function toPool(id) {
  return crmService.post(`/lead/${id}/to-pool`)
}

export function toPoolLead(id) {
  return crmService.post(`/lead/${id}/to-pool`)
}

export function claimLead(id) {
  return crmService.post(`/lead/${id}/claim`)
}

export function convertLead(id) {
  return crmService.post(`/lead/${id}/convert`)
}
