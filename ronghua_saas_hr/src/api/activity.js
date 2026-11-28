import { crmService } from '../utils/request'

export function getActivityPage(params) {
  return crmService.get('/activity/page', { params })
}

export function createActivity(data) {
  return crmService.post('/activity', data)
}

export function updateActivity(id, data) {
  return crmService.put(`/activity/${id}`, data)
}

export function deleteActivity(id) {
  return crmService.delete(`/activity/${id}`)
}

export function getActivityStats(id) {
  return crmService.get(`/activity/${id}/stats`)
}
