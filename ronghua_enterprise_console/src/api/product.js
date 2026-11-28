import { crmService } from '../utils/request'

export function getProductPage(params) {
  return crmService.get('/product/page', { params })
}

export function getProductOptions() {
  return crmService.get('/product/options')
}

export function createProduct(data) {
  return crmService.post('/product', data)
}

export function updateProduct(id, data) {
  return crmService.put(`/product/${id}`, data)
}

export function deleteProduct(id) {
  return crmService.delete(`/product/${id}`)
}
