import request from '../../utils/request'

export function getSyncLogPage(params) {
  return request.get('/org/sync-log/page', { params })
}

export function getSyncLogDetail(id) {
  return request.get(`/org/sync-log/${id}`)
}

export function createSyncLog(data) {
  return request.post('/org/sync-log', data)
}

export function updateSyncLog(id, data) {
  return request.put(`/org/sync-log/${id}`, data)
}

export function deleteSyncLog(id) {
  return request.delete(`/org/sync-log/${id}`)
}
