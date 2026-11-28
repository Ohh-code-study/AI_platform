import { crmService } from '../utils/request'

export function getOpportunityPage(params) {
  return crmService.get('/opportunity/page', { params })
}

export function createOpportunity(data) {
  return crmService.post('/opportunity', data)
}

export function updateOpportunity(id, data) {
  return crmService.put(`/opportunity/${id}`, data)
}

export function deleteOpportunity(id) {
  return crmService.delete(`/opportunity/${id}`)
}

export function winOpportunity(id) {
  return crmService.post(`/opportunity/${id}/win`)
}
