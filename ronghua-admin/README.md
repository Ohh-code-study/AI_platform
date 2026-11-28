# ronghua-admin

Vue 3 + Vite + Element Plus 前端，day3 起改为：

```text
浏览器 → Vite(5173/5174/5175) → 网关(9999) → 业务(9000)
```

包含：

- 平台运营后台（17 个数据管理页）
- 管理端登录页 `/login`
- 企业自助申请页 `/apply`
- SSO 回调页 `/sso/callback`
- 企业工作台演示页 `/workbench`（B 域，5174）
- 第二个平台应用（PLATFORM 域，5175，用于同域免登验证）

## 一、启动

```bash
npm install

# 平台运营台（PLATFORM，5173）
npm run dev

# 企业工作台（B，5174）
npm run dev:workbench

# 第二个平台应用（PLATFORM，5175，验证同域免登）
npm run dev:admin2
```

三个实例共用同一套代码，通过 Vite 环境变量区分自己是谁：

| 实例 | clientId | realm | 用途 |
| --- | --- | --- | --- |
| 5173 | `ronghua-admin` | `PLATFORM` | 运营台 |
| 5175 | `ronghua-admin-2` | `PLATFORM` | 同域免登验证 |
| 5174 | `ronghua-workbench` | `B` | 跨域重登 / B 工作台 |

对应 `.env.development`、`.env.admin2`、`.env.workbench`。

### Vite 代理

```text
/api -> http://127.0.0.1:9999   # 网关
```

如需临时直连业务 9000 排障：

```bash
VITE_API_TARGET=http://127.0.0.1:9000 npm run dev
```

> 统一使用 `http://localhost:5173/5174/5175` 访问；Cookie 按主机区分，`127.0.0.1` 与 `localhost` 不共享。

## 二、登录链路

### 1. 首次登录（5173）

```text
打开受保护页
  → 无本地 Token，路由守卫整页跳 9999 /api/auth/sso
  → 无 SID_PLATFORM，302 到 5173 /login
  → 输入 admin / 123456
  → POST /api/auth/login 写 SID_PLATFORM Cookie
  → 整页回 /api/auth/sso
  → 302 到 /sso/callback?code&state
  → POST /api/auth/token 换 access/refresh，存本站 localStorage
  → router.replace(state || '/')
```

### 2. 同域免登（5175）

5173 已登录后，浏览器已有 `SID_PLATFORM`。
打开 5175 受保护页 → 5175 本地无 Token → 跳 9999 sso → 读到 `SID_PLATFORM` → 直接发 code，
**不需要再输密码**。

### 3. 跨域重登（5174 B）

打开 5174 `/workbench` → 5174 本地无 Token → 跳 9999 sso → 只有 `SID_PLATFORM`、没有 `SID_B`
→ 302 到 5174 `/login` → 用 `13234545678 / 123456` 重新登录 → 进入 B 工作台。

### 4. 刷新与退出

- 业务请求 401：`request.js` 自动用 refreshToken + SID Cookie 调
  `POST /api/auth/refreshToken`，成功后再重放原请求一次；
- refresh 失败：清本地 Token，回 `/login`；
- 退出：`POST /api/auth/logout?realm=xxx`，只清当前 realm 的 SID/refresh/Cookie。

## 三、页面与接口

### 公共页

| 路由 | 页面 | 说明 |
| --- | --- | --- |
| `/login` | 管理端登录 | 平台/企业账号登录；支持 SSO 参数 |
| `/apply` | 企业自助申请 | 申请入驻、查询审核进度 |
| `/sso/callback` | SSO 回调 | code 换 Token 后回首页 |
| `/workbench` | 企业工作台 | 仅 5174 B 模式，展示当前身份，不调用平台 API |

### 运营后台（5173/5175）

| 分组 | 页面 |
| --- | --- |
| 组织与账号 | 租户、部门、用户、员工、客户、身份绑定、邀请入职 |
| 权限与授权 | 角色、菜单、权限点、应用、租户应用授权 |
| 组织同步与导入 | 同步配置、同步日志、导入任务 |
| 日志审计 | 登录日志、审计日志 |

接口统一走 `/api/**`：

- 网关白名单：登录/SSO/申请入驻；
- 其余请求自动带 `Bearer accessToken`；
- 网关额外写 `X-User-*` 给业务，前端不感知。

## 四、环境变量

| 变量 | 说明 | 默认 |
| --- | --- | --- |
| `VITE_CLIENT_ID` | SSO clientId | `ronghua-admin` |
| `VITE_REALM` | 登录域 | `PLATFORM` |
| `VITE_SSO_BASE` | 认证域（网关） | `http://localhost:9999` |
| `VITE_LOGIN_PATH` | 本站登录页 | `/login` |
| `VITE_APPLY_PATH` | 企业申请页 | `/apply` |
| `VITE_CALLBACK_PATH` | SSO 回调页 | `/sso/callback` |
| `VITE_B_MODE` | 是否 B 工作台模式 | `false` |
| `VITE_APP_NAME` | 页面名 | 按模式 |

## 五、目录结构（day3 关键部分）

```text
src
├── api
│   ├── auth.js              # login / token / refresh / logout
│   └── system/*             # 17 个数据管理接口
├── config/sso.js            # clientId / realm / buildSsoUrl / safeRedirect
├── utils
│   ├── auth.js              # access/refresh 存取、JWT 解析
│   ├── request.js           # Bearer、withCredentials、401 自动 refresh
│   └── options.js           # 下拉缓存
├── router/index.js          # 公共页 + 17 管理页 + 路由守卫
├── layout/index.vue         # 运营后台布局 + 退出登录
└── views
    ├── login/index.vue      # 管理端登录
    ├── apply/index.vue      # 企业自助申请
    ├── sso/callback.vue     # SSO 回调
    ├── workbench/index.vue  # B 工作台
    └── system/*             # 17 个数据管理页
```

## 六、测试账号

| 用途 | 账号 | 密码 |
| --- | --- | --- |
| PLATFORM（5173/5175） | `admin` | `123456` |
| B（5174） | `13234545678` | `123456` |

## 七、构建

```bash
npm run build
```

构建产物使用默认配置（PLATFORM / ronghua-admin）。生产环境按站点分别注入 `VITE_*` 后构建。
