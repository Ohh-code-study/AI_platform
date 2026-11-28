import request from '../../utils/request'

export function getSyncConfigPage(params) {
  return request.get('/org/sync-config/page', { params })
}

export function getSyncConfigDetail(id) {
  return request.get(`/org/sync-config/${id}`)
}

export function createSyncConfig(data) {
  return request.post('/org/sync-config', data)
}

export function updateSyncConfig(id, data) {
  return request.put(`/org/sync-config/${id}`, data)
}

export function deleteSyncConfig(id) {
  return request.delete(`/org/sync-config/${id}`)
}
