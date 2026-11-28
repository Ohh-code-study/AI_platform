import request from '../../utils/request'

export function getImportTaskPage(params) {
  return request.get('/org/import-task/page', { params })
}

export function getImportTaskDetail(id) {
  return request.get(`/org/import-task/${id}`)
}

export function createImportTask(data) {
  return request.post('/org/import-task', data)
}

export function updateImportTask(id, data) {
  return request.put(`/org/import-task/${id}`, data)
}

export function deleteImportTask(id) {
  return request.delete(`/org/import-task/${id}`)
}
