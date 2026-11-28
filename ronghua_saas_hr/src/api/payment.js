import { crmService } from '../utils/request'

export function getPaymentPlans(contractId) {
  return crmService.get('/payment/plans', { params: { contractId } })
}

export function getOverduePlans() {
  return crmService.get('/payment/overdue')
}

export function getPaymentPage(params) {
  return crmService.get('/payment/page', { params })
}

export function registerPayment(data) {
  return crmService.post('/payment/register', data)
}

export function getPaymentSummary(contractId) {
  return crmService.get('/payment/summary', { params: { contractId } })
}
