import { crmService } from '../utils/request'

export function getOrderPage(params) {
  return crmService.get('/order/page', { params })
}

export function getOrderLines(id) {
  return crmService.get(`/order/${id}/lines`)
}
