import request from '../../utils/request'

export function getEmployeePage(params) {
  return request.get('/org/employee/page', { params })
}

export function getEmployeeDetail(id) {
  return request.get(`/org/employee/${id}`)
}

export function createEmployee(data) {
  return request.post('/org/employee', data)
}

export function updateEmployee(id, data) {
  return request.put(`/org/employee/${id}`, data)
}

export function deleteEmployee(id) {
  return request.delete(`/org/employee/${id}`)
}
