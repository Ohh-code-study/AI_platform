import request from '../../utils/request'

export function getAppPage(params) {
  return request.get('/auth/app/page', { params })
}

export function getAppList(params) {
  return request.get('/auth/app/list', { params })
}

export function getAppDetail(id) {
  return request.get(`/auth/app/${id}`)
}

export function createApp(data) {
  return request.post('/auth/app', data)
}

/**
 * 创建应用：后端生成 app_key / app_secret，明文 secret 仅本次返回。
 */
export function createAppWithSecret(data) {
  return request.post('/auth/app/create', data)
}

export function updateApp(id, data) {
  return request.put(`/auth/app/${id}`, data)
}

export function deleteApp(id) {
  return request.delete(`/auth/app/${id}`)
}