import request from '../../utils/request'

export function getTenantPage(params) {
  return request.get('/org/tenant/page', { params })
}

export function getTenantDetail(id) {
  return request.get(`/org/tenant/${id}`)
}

export function createTenant(data) {
  return request.post('/org/tenant', data)
}

export function updateTenant(id, data) {
  return request.put(`/org/tenant/${id}`, data)
}

export function deleteTenant(id) {
  return request.delete(`/org/tenant/${id}`)
}

/** 平台代开：一次写入租户、部门、超管、员工、身份，并当场授权。 */
export function onboardTenant(data) {
  return request.post('/org/tenant/onboard', data)
}

/** 企业自助申请入驻（免登录）。 */
export function applyTenant(data) {
  return request.post('/org/tenant/apply', data)
}

/** 审核入驻：approved=true 通过，false 驳回。 */
export function auditTenant(id, data) {
  return request.put(`/org/tenant/${id}/audit`, data)
}

/** 查询自助申请进度。 */
export function getApplyProgress(params) {
  return request.get('/org/tenant/apply/progress', { params })
}