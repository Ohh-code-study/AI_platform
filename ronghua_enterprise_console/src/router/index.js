import { createRouter, createWebHistory } from 'vue-router'
import Layout from '../layout/index.vue'
import { hasAccessToken } from '../utils/auth'
import {
  CALLBACK_ROUTE,
  DEFAULT_HOME,
  LOGIN_ROUTE,
  buildSsoUrl
} from '../config/sso'
import { loadPermissions, permissionStore } from '../store/permission'

const publicRoutes = [
  {
    path: LOGIN_ROUTE,
    name: 'Login',
    component: () => import('../views/login/index.vue'),
    meta: { title: '企业控制台登录' }
  },
  {
    path: CALLBACK_ROUTE,
    name: 'SsoCallback',
    component: () => import('../views/sso/callback.vue'),
    meta: { title: '登录回调' }
  }
]

const layoutRoute = {
  path: '/',
  name: 'ConsoleLayout',
  component: Layout,
  redirect: DEFAULT_HOME,
  children: []
}

const routes = [
  ...publicRoutes,
  layoutRoute,
  // 注意：这里不能用 redirect: DEFAULT_HOME。
  // 动态路由还没注册时，/dashboard 会先命中通配路由，再被重定向回 /dashboard，造成无限递归。
  {
    path: '/:pathMatch(.*)*',
    name: 'ConsoleNotFound',
    component: () => import('../views/console/placeholder.vue')
  }
]

const router = createRouter({
  history: createWebHistory('/'),
  routes
})

// 页面组件由 sys_menu.component 映射，如 crm/lead/index -> views/console/lead/index.vue
const viewModules = import.meta.glob('../views/console/**/*.vue')

function resolveView(component) {
  if (!component) {
    return () => import('../views/console/placeholder.vue')
  }
  const key = `../views/${component}.vue`
  return viewModules[key] || (() => import('../views/console/placeholder.vue'))
}

let dynamicRegistered = false

function registerDynamicRoutes() {
  if (dynamicRegistered) {
    return
  }
  dynamicRegistered = true
  const pages = permissionStore.menus.filter(
    (menu) => Number(menu.menuType) === 1 && menu.path
  )
  pages.forEach((menu) => {
    router.addRoute('ConsoleLayout', {
      path: menu.path,
      name: `console-menu-${menu.id}`,
      component: resolveView(menu.component),
      meta: {
        title: menu.menuName,
        icon: menu.icon,
        perm: menu.permCode
      }
    })
  })
}

router.beforeEach(async (to) => {
  if ([LOGIN_ROUTE, CALLBACK_ROUTE].includes(to.path)) {
    return true
  }

  if (!hasAccessToken()) {
    if (sessionStorage.getItem('sso_attempted') !== '1') {
      sessionStorage.setItem('sso_attempted', '1')
      window.location.replace(buildSsoUrl(to.fullPath))
      return false
    }
    return { path: LOGIN_ROUTE, query: { redirect: to.fullPath } }
  }

  if (!permissionStore.loaded) {
    await loadPermissions()
    registerDynamicRoutes()
    // 动态路由刚加上，按原 fullPath 重新解析，避免沿用旧的通配匹配结果
    return { path: to.fullPath, replace: true }
  }

  return true
})

export default router
