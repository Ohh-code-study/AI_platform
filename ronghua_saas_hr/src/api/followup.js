import { crmService } from '../utils/request'

export function getFollowUps(params) {
  return crmService.get('/follow-up', { params })
}

export function createFollowUp(data) {
  return crmService.post('/follow-up', data)
}
