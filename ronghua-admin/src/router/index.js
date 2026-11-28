import { createRouter, createWebHistory } from 'vue-router'
import Layout from '../layout/index.vue'
import { hasAccessToken } from '../utils/auth'
import {
  APPLY_PATH,
  B_MODE,
  CALLBACK_PATH,
  LOGIN_PATH,
  buildSsoUrl
} from '../config/sso'

const adminChildren = [
  // 组织与账号
  {
    path: 'system/tenant',
    name: 'Tenant',
    component: () => import('../views/system/tenant/index.vue'),
    meta: { title: '租户管理', description: '管理企业租户、套餐方案与账号资源' }
  },
  {
    path: 'system/dept',
    name: 'Dept',
    component: () => import('../views/system/dept/index.vue'),
    meta: { title: '部门管理', description: '维护企业组织架构与部门层级关系' }
  },
  {
    path: 'system/user',
    name: 'User',
    component: () => import('../views/system/user/index.vue'),
    meta: { title: '用户管理', description: '统一管理账号信息、部门归属与角色授权' }
  },
  {
    path: 'system/employee',
    name: 'Employee',
    component: () => import('../views/system/employee/index.vue'),
    meta: { title: '员工档案', description: '维护员工工号、岗位职级与在职状态' }
  },
  {
    path: 'system/customer',
    name: 'Customer',
    component: () => import('../views/system/customer/index.vue'),
    meta: { title: '客户资料', description: '管理 2C 用户资料、会员等级与实名状态' }
  },
  {
    path: 'system/user-identity',
    name: 'UserIdentity',
    component: () => import('../views/system/userIdentity/index.vue'),
    meta: { title: '身份绑定', description: '维护本地账号与第三方身份的映射关系' }
  },
  {
    path: 'system/invite',
    name: 'Invite',
    component: () => import('../views/system/invite/index.vue'),
    meta: { title: '邀请入职', description: '生成邀请令牌并指定入职部门与默认角色' }
  },

  // 权限与授权
  {
    path: 'system/role',
    name: 'Role',
    component: () => import('../views/system/role/index.vue'),
    meta: { title: '角色管理', description: '配置角色数据范围、菜单权限与操作权限' }
  },
  {
    path: 'system/menu',
    name: 'Menu',
    component: () => import('../views/system/menu/index.vue'),
    meta: { title: '菜单管理', description: '按应用维护目录、菜单、按钮三级导航' }
  },
  {
    path: 'system/permission',
    name: 'Permission',
    component: () => import('../views/system/permission/index.vue'),
    meta: { title: '权限点管理', description: '维护接口、操作、数据权限标识与接口映射' }
  },
  {
    path: 'system/app',
    name: 'App',
    component: () => import('../views/system/app/index.vue'),
    meta: { title: '应用管理', description: '管理业务应用、回调地址与授权配置' }
  },
  {
    path: 'system/tenant-app',
    name: 'TenantApp',
    component: () => import('../views/system/tenantApp/index.vue'),
    meta: { title: '租户应用授权', description: '管理租户可访问应用、开通来源与到期时间' }
  },

  // 组织同步与导入
  {
    path: 'system/sync-config',
    name: 'SyncConfig',
    component: () => import('../views/system/syncConfig/index.vue'),
    meta: { title: '同步配置', description: '配置企微 / 钉钉 / 人事系统的通讯录同步' }
  },
  {
    path: 'system/sync-log',
    name: 'SyncLog',
    component: () => import('../views/system/syncLog/index.vue'),
    meta: { title: '同步日志', description: '查看通讯录同步批次、变更数量与失败明细' }
  },
  {
    path: 'system/import-task',
    name: 'ImportTask',
    component: () => import('../views/system/importTask/index.vue'),
    meta: { title: '导入任务', description: '跟踪批量导入进度与失败明细文件' }
  },

  // 日志审计
  {
    path: 'system/login-log',
    name: 'LoginLog',
    component: () => import('../views/system/loginLog/index.vue'),
    meta: { title: '登录日志', description: '记录账号登录方式、结果与客户端环境' }
  },
  {
    path: 'system/audit-log',
    name: 'AuditLog',
    component: () => import('../views/system/auditLog/index.vue'),
    meta: { title: '审计日志', description: '追踪授权、令牌、账号等关键操作' }
  }
]

const publicRoutes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/login/index.vue'),
    meta: { title: '管理端登录' }
  },
  {
    path: '/apply',
    name: 'Apply',
    component: () => import('../views/apply/index.vue'),
    meta: { title: '企业入驻申请' }
  },
  {
    path: '/sso/callback',
    name: 'SsoCallback',
    component: () => import('../views/sso/callback.vue'),
    meta: { title: '登录回调' }
  }
]

const adminRoute = {
  path: '/',
  component: Layout,
  redirect: '/system/tenant',
  children: adminChildren
}

const workbenchRoute = {
  path: '/workbench',
  name: 'Workbench',
  component: () => import('../views/workbench/index.vue'),
  meta: { title: '企业工作台' }
}

const routes = [
  ...publicRoutes,
  ...(B_MODE
    ? [
        { path: '/', redirect: '/workbench' },
        workbenchRoute,
        { path: '/:pathMatch(.*)*', redirect: '/workbench' }
      ]
    : [adminRoute, { path: '/:pathMatch(.*)*', redirect: '/system/tenant' }])
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

const PUBLIC_PATHS = [LOGIN_PATH, APPLY_PATH, CALLBACK_PATH]

router.beforeEach((to, _from, next) => {
  if (PUBLIC_PATHS.includes(to.path)) {
    next()
    return
  }
  if (hasAccessToken()) {
    next()
    return
  }

  // 无本地 Token：先尝试一次 SSO 免登；失败再回登录页，避免死循环
  if (sessionStorage.getItem('sso_attempted') !== '1') {
    sessionStorage.setItem('sso_attempted', '1')
    window.location.replace(buildSsoUrl(to.fullPath))
    next(false)
    return
  }
  next({ path: LOGIN_PATH, query: { redirect: to.fullPath } })
})

export default router
