import { crmService } from '../utils/request'

export function getContractPage(params) {
  return crmService.get('/contract/page', { params })
}

export function createContract(data) {
  return crmService.post('/contract', data)
}

export function updateContract(id, data) {
  return crmService.put(`/contract/${id}`, data)
}

export function deleteContract(id) {
  return crmService.delete(`/contract/${id}`)
}

export function signContract(id) {
  return crmService.post(`/contract/${id}/sign`)
}
