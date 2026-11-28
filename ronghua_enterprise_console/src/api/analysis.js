import { crmService } from '../utils/request'

export function getAnalysisOverview() {
  return crmService.get('/analysis/overview')
}
