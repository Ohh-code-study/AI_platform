import { hrService } from '../utils/request'

export function getDashboardSummary() {
  return hrService.get('/dashboard/summary')
}

export const departmentApi = {
  tree: () => hrService.get('/department/tree'),
  page: (params) => hrService.get('/department/page', { params }),
  create: (data) => hrService.post('/department', data),
  update: (id, data) => hrService.put(`/department/${id}`, data),
  remove: (id) => hrService.delete(`/department/${id}`)
}

export const positionApi = {
  page: (params) => hrService.get('/position/page', { params }),
  create: (data) => hrService.post('/position', data),
  update: (id, data) => hrService.put(`/position/${id}`, data),
  remove: (id) => hrService.delete(`/position/${id}`)
}

export const employeeApi = {
  page: (params) => hrService.get('/employee/page', { params }),
  get: (id) => hrService.get(`/employee/${id}`),
  create: (data) => hrService.post('/employee', data),
  update: (id, data) => hrService.put(`/employee/${id}`, data),
  remove: (id) => hrService.delete(`/employee/${id}`)
}

export const contractApi = {
  page: (params) => hrService.get('/contract/page', { params }),
  create: (data) => hrService.post('/contract', data),
  update: (id, data) => hrService.put(`/contract/${id}`, data),
  remove: (id) => hrService.delete(`/contract/${id}`)
}

export const attendanceApi = {
  page: (params) => hrService.get('/attendance/page', { params }),
  create: (data) => hrService.post('/attendance', data),
  update: (id, data) => hrService.put(`/attendance/${id}`, data)
}

export const leaveApi = {
  page: (params) => hrService.get('/leave/page', { params }),
  create: (data) => hrService.post('/leave', data),
  update: (id, data) => hrService.put(`/leave/${id}`, data),
  approve: (id, status, remark) => hrService.post(`/leave/${id}/approve`, null, { params: { status, remark } }),
  balancePage: (params) => hrService.get('/leave/balance/page', { params })
}

export const salaryApi = {
  page: (params) => hrService.get('/salary/page', { params }),
  create: (data) => hrService.post('/salary', data),
  update: (id, data) => hrService.put(`/salary/${id}`, data),
  pay: (id) => hrService.post(`/salary/${id}/pay`)
}

export const payrollApi = {
  page: (params) => hrService.get('/payroll/page', { params }),
  create: (data) => hrService.post('/payroll', data),
  update: (id, data) => hrService.put(`/payroll/${id}`, data),
  confirm: (id) => hrService.post(`/payroll/${id}/confirm`),
  pay: (id) => hrService.post(`/payroll/${id}/pay`)
}

export const transferApi = {
  page: (params) => hrService.get('/transfer/page', { params }),
  create: (data) => hrService.post('/transfer', data),
  update: (id, data) => hrService.put(`/transfer/${id}`, data),
  approve: (id, status, remark) => hrService.post(`/transfer/${id}/approve`, null, { params: { status, remark } }),
  remove: (id) => hrService.delete(`/transfer/${id}`)
}

export const resignApi = {
  page: (params) => hrService.get('/resign/page', { params }),
  create: (data) => hrService.post('/resign', data),
  update: (id, data) => hrService.put(`/resign/${id}`, data),
  approve: (id, status, remark) => hrService.post(`/resign/${id}/approve`, null, { params: { status, remark } }),
  remove: (id) => hrService.delete(`/resign/${id}`)
}

export const requisitionApi = {
  page: (params) => hrService.get('/recruitment/demand/page', { params }),
  create: (data) => hrService.post('/recruitment/demand', data),
  update: (id, data) => hrService.put(`/recruitment/demand/${id}`, data),
  remove: (id) => hrService.delete(`/recruitment/demand/${id}`)
}

export const candidateApi = {
  page: (params) => hrService.get('/recruitment/candidate/page', { params }),
  create: (data) => hrService.post('/recruitment/candidate', data),
  update: (id, data) => hrService.put(`/recruitment/candidate/${id}`, data),
  remove: (id) => hrService.delete(`/recruitment/candidate/${id}`),
  onboard: (id, params) => hrService.post(`/recruitment/candidate/${id}/onboard`, null, { params })
}

export const interviewApi = {
  page: (params) => hrService.get('/recruitment/interview/page', { params }),
  create: (data) => hrService.post('/recruitment/interview', data),
  update: (id, data) => hrService.put(`/recruitment/interview/${id}`, data),
  remove: (id) => hrService.delete(`/recruitment/interview/${id}`)
}

export const offerApi = {
  page: (params) => hrService.get('/recruitment/offer/page', { params }),
  create: (data) => hrService.post('/recruitment/offer', data),
  update: (id, data) => hrService.put(`/recruitment/offer/${id}`, data),
  onboard: (id) => hrService.post(`/recruitment/offer/${id}/onboard`)
}

export const syncApi = {
  page: (params) => hrService.get('/sync/page', { params }),
  full: () => hrService.post('/sync/full')
}
