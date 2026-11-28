import { hasPerm } from '../store/permission'

/**
 * v-perm="'system:user:delete'" / v-perm="['a','b']"
 * 无权限时直接从 DOM 移除；页面仍须靠接口 403 做最终边界。
 */
export default {
  mounted(el, binding) {
    const codes = Array.isArray(binding.value) ? binding.value : [binding.value]
    if (!codes.some((code) => hasPerm(code))) {
      el.parentNode?.removeChild(el)
    }
  }
}
