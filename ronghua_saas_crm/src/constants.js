export const TENANT_STATUS_OPTIONS = [
  { label: '冻结', value: 0, type: 'danger' },
  { label: '正常', value: 1, type: 'success' },
  { label: '待审核', value: 2, type: 'warning' },
  { label: '已注销', value: 3, type: 'info' },
  { label: '已驳回', value: 4, type: 'danger' }
]

export const PACKAGE_OPTIONS = [
  { label: '基础版', value: 'basic' },
  { label: '标准版', value: 'standard' },
  { label: '专业版', value: 'pro' },
  { label: '旗舰版', value: 'ultimate' }
]

export const ENABLE_STATUS_OPTIONS = [
  { label: '停用', value: 0, type: 'info' },
  { label: '启用', value: 1, type: 'success' }
]

export const DEPT_STATUS_OPTIONS = [
  { label: '停用', value: 0, type: 'info' },
  { label: '正常', value: 1, type: 'success' }
]

export const USER_STATUS_OPTIONS = [
  { label: '停用', value: 0, type: 'info' },
  { label: '正常', value: 1, type: 'success' },
  { label: '待激活', value: 2, type: 'warning' },
  { label: '已离职', value: 3, type: 'danger' },
  { label: '注销中/已注销', value: 4, type: 'info' }
]

export const USER_TYPE_OPTIONS = [
  { label: '企业员工', value: 1 },
  { label: '个人用户', value: 2 },
  { label: '平台运营', value: 3 }
]

export const DEPT_SOURCE_OPTIONS = [
  { label: '本地创建', value: 'local' },
  { label: '企业微信', value: 'wecom' },
  { label: '钉钉', value: 'dingtalk' }
]

export const ROLE_TYPE_OPTIONS = [
  { label: '平台内置', value: 1 },
  { label: '租户自定义', value: 2 }
]

export const DATA_SCOPE_OPTIONS = [
  { label: '全部数据', value: 1 },
  { label: '本部门', value: 2 },
  { label: '本部门及以下', value: 3 },
  { label: '仅本人', value: 4 },
  { label: '自定义', value: 5 }
]

export const APP_TYPE_OPTIONS = [
  { label: '网页应用', value: 1 },
  { label: '移动应用', value: 2 },
  { label: '服务端应用', value: 3 }
]

export const MENU_TYPE_OPTIONS = [
  { label: '目录', value: 0, type: 'warning' },
  { label: '菜单', value: 1, type: 'success' },
  { label: '按钮', value: 2, type: 'info' }
]

export const GRANT_TYPE_OPTIONS = [
  { label: '授权码模式', value: 'authorization_code' },
  { label: '刷新令牌', value: 'refresh_token' },
  { label: '密码模式', value: 'password' },
  { label: '客户端凭证', value: 'client_credentials' }
]

export const SCOPE_OPTIONS = [
  { label: '用户身份标识', value: 'openid' },
  { label: '基本资料', value: 'profile' },
  { label: '邮箱地址', value: 'email' },
  { label: '手机号码', value: 'phone' }
]

export function findOption(options, value) {
  return options.find((item) => item.value === value)
}

export function optionLabel(options, value, fallback = '-') {
  return findOption(options, value)?.label ?? fallback
}

export function optionTagType(options, value, fallback = 'info') {
  return findOption(options, value)?.type ?? fallback
}

export function joinOptionLabels(options, value) {
  const values = Array.isArray(value) ? value : String(value || '').split(',')
  const labels = values
    .map((item) => item.trim())
    .filter(Boolean)
    .map((item) => optionLabel(options, item, item))
  return labels.length ? labels.join('、') : '-'
}

/* ============================ 组织域 ============================ */

export const GENDER_OPTIONS = [
  { label: '未知', value: 0 },
  { label: '男', value: 1 },
  { label: '女', value: 2 }
]

export const REGISTER_CHANNEL_OPTIONS = [
  { label: 'H5', value: 'h5' },
  { label: 'APP', value: 'app' },
  { label: '小程序', value: 'miniapp' },
  { label: '微信公众号', value: 'wechat' }
]

export const MEMBER_LEVEL_OPTIONS = [
  { label: '普通会员', value: 0, type: 'info' },
  { label: '白银会员', value: 1, type: 'info' },
  { label: '黄金会员', value: 2, type: 'warning' },
  { label: '铂金会员', value: 3, type: 'warning' },
  { label: '钻石会员', value: 4, type: 'danger' }
]

export const REAL_NAME_STATUS_OPTIONS = [
  { label: '未实名', value: 0, type: 'warning' },
  { label: '已实名', value: 1, type: 'success' }
]

export const CANCEL_STATUS_OPTIONS = [
  { label: '正常', value: 0, type: 'success' },
  { label: '注销中', value: 1, type: 'warning' },
  { label: '已注销', value: 2, type: 'info' }
]

export const EMPLOY_STATUS_OPTIONS = [
  { label: '待入职', value: 1, type: 'warning' },
  { label: '在职', value: 2, type: 'success' },
  { label: '离职', value: 3, type: 'info' }
]

export const EMPLOYEE_SOURCE_OPTIONS = [
  { label: '本地创建', value: 'local' },
  { label: '企业微信', value: 'wecom' },
  { label: '钉钉', value: 'dingtalk' },
  { label: '文件导入', value: 'import' },
  { label: '邀请入职', value: 'invite' }
]

export const INVITE_TYPE_OPTIONS = [
  { label: '员工邀请', value: 1, type: 'success' },
  { label: '管理员邀请', value: 2, type: 'warning' }
]

export const SYNC_PROVIDER_OPTIONS = [
  { label: '企业微信', value: 'wecom' },
  { label: '钉钉', value: 'dingtalk' },
  { label: '人事系统', value: 'hr' }
]

export const SYNC_TYPE_OPTIONS = [
  { label: '全量同步', value: 1 },
  { label: '增量同步', value: 2 },
  { label: '手动同步', value: 3 }
]

export const SYNC_STATUS_OPTIONS = [
  { label: '进行中', value: 0, type: 'warning' },
  { label: '成功', value: 1, type: 'success' },
  { label: '部分失败', value: 2, type: 'warning' },
  { label: '失败', value: 3, type: 'danger' }
]

export const IMPORT_TASK_TYPE_OPTIONS = [
  { label: '员工导入', value: 'employee' },
  { label: '角色导入', value: 'role' }
]

export const IMPORT_STATUS_OPTIONS = [
  { label: '待处理', value: 0, type: 'info' },
  { label: '处理中', value: 1, type: 'warning' },
  { label: '已完成', value: 2, type: 'success' },
  { label: '失败', value: 3, type: 'danger' }
]

export const IDENTITY_PROVIDER_OPTIONS = [
  { label: '本地账号', value: 'local' },
  { label: '企业微信', value: 'wecom' },
  { label: '钉钉', value: 'dingtalk' },
  { label: '飞书', value: 'feishu' },
  { label: 'OIDC', value: 'oidc' }
]

/* ============================ 认证域 ============================ */

export const PERMISSION_RESOURCE_TYPE_OPTIONS = [
  { label: '接口权限', value: 1, type: 'primary' },
  { label: '操作权限', value: 2, type: 'success' },
  { label: '数据权限', value: 3, type: 'warning' }
]

export const HTTP_METHOD_OPTIONS = [
  { label: 'GET', value: 'GET' },
  { label: 'POST', value: 'POST' },
  { label: 'PUT', value: 'PUT' },
  { label: 'DELETE', value: 'DELETE' },
  { label: 'PATCH', value: 'PATCH' }
]

export const GRANT_SOURCE_OPTIONS = [
  { label: '平台开通', value: 'PLATFORM' },
  { label: '套餐开通', value: 'PACKAGE' },
  { label: '手动开通', value: 'MANUAL' }
]

export const VISIBLE_OPTIONS = [
  { label: '隐藏', value: 0, type: 'info' },
  { label: '显示', value: 1, type: 'success' }
]

export const LOGIN_TYPE_OPTIONS = [
  { label: '账号密码', value: 'password' },
  { label: '短信验证码', value: 'sms' },
  { label: '企业微信', value: 'wecom' },
  { label: '钉钉', value: 'dingtalk' },
  { label: 'OIDC', value: 'oidc' }
]

export const LOGIN_RESULT_OPTIONS = [
  { label: '成功', value: 1, type: 'success' },
  { label: '失败', value: 0, type: 'danger' }
]

export const AUDIT_RESULT_OPTIONS = [
  { label: '成功', value: 'SUCCESS', type: 'success' },
  { label: '失败', value: 'FAIL', type: 'danger' }
]

export const AUDIT_RESOURCE_TYPE_OPTIONS = [
  { label: '用户', value: 'USER' },
  { label: '角色', value: 'ROLE' },
  { label: '应用', value: 'APP' },
  { label: '租户', value: 'TENANT' }
]

export const AUDIT_ACTION_OPTIONS = [
  { label: '登录', value: 'LOGIN' },
  { label: '登出', value: 'LOGOUT' },
  { label: '签发令牌', value: 'TOKEN_ISSUE' },
  { label: '撤销令牌', value: 'TOKEN_REVOKE' },
  { label: '授予角色', value: 'ROLE_GRANT' },
  { label: '回收角色', value: 'ROLE_REVOKE' },
  { label: '租户应用授权', value: 'TENANT_APP_GRANT' }
]