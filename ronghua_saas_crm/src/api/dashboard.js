import { crmService } from '../utils/request'

export function getDashboardSummary() {
  return crmService.get('/dashboard/summary')
}
