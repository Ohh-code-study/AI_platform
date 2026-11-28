import { crmService } from '../utils/request'

/** 当前用户 CRM 菜单（平铺列表，含按钮节点）。 */
export function getCrmMenus() {
  return crmService.get('/portal/menu/current')
}

/** 当前用户 CRM 权限码。 */
export function getCrmCodes() {
  return crmService.get('/portal/my-codes')
}

/** 当前用户与数据范围。 */
export function getCrmProfile() {
  return crmService.get('/portal/profile')
}

/** 当前租户用户，线索指派用。 */
export function getCrmUsers() {
  return crmService.get('/portal/users')
}
