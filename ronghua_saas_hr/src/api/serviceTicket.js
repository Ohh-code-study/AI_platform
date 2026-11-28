import { crmService } from '../utils/request'

export function getTicketPage(params) {
  return crmService.get('/service-ticket/page', { params })
}

export function createTicket(data) {
  return crmService.post('/service-ticket', data)
}

export function updateTicket(id, data) {
  return crmService.put(`/service-ticket/${id}`, data)
}

export function completeTicket(id, satisfactionScore) {
  return crmService.post(`/service-ticket/${id}/complete`, null, { params: { satisfactionScore } })
}

export function deleteTicket(id) {
  return crmService.delete(`/service-ticket/${id}`)
}
