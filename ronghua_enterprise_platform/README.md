# ronghua_enterprise_platform

Spring Boot 3.3.5 + JDK 17 的业务单体，覆盖 `ai_platform` 库 **20 张表**的 CRUD 与 day2 开户业务；
day3 起由独立网关 `roghua-api-gateway:9999` 统一验牌，业务单体 `:9000` 只负责发牌与办事。

> day2 的 Spring Authorization Server（SAS）已在 day3 **停用并清理**；
> 原 `/oauth2/**`、Spring 表单 `/login` 不再使用。当前登录入口是自研 `/api/auth/**`。

## 一、架构总览

```text
浏览器（5173 运营台 / 5174 企业工作台 / 5175 第二平台应用）
        │  代理 /api → 9999
        ▼
roghua-api-gateway :9999
  白名单 / JWT 验签 / realm 校验 / 写 X-User-*
        │  /api/** 原样转发
        ▼
ronghua_enterprise_platform :9000
  自研 SSO 发牌 + 租户/应用/权限/CRUD + RabbitMQ + Redis
        │
        ├── MySQL ai_platform（20 张表）
        ├── Redis（SID / code / refresh / 申请防刷）
        └── RabbitMQ（租户审核通知）
```

## 二、快速启动

| 顺序 | 组件 | 端口 | 说明 |
| --- | --- | --- | --- |
| 1 | MySQL | 3306 | 库 `ai_platform`，root/123456 |
| 2 | Redis | 6379 | 本机 `D:\soft\redis-windows-7.2.1`，`requirepass 123456` |
| 3 | RabbitMQ | 5672 | guest/guest |
| 4 | 业务单体 | 9000 | 本工程 |
| 5 | 网关 | 9999 | `../roghua-api-gateway` |
| 6 | 前端 | 5173 / 5174 / 5175 | `../ronghua-admin` |

Redis 启动示例：

```bash
cd D:\soft\redis-windows-7.2.1
redis-server.exe redis.conf
```

## 三、测试账号

| 域 | 账号 | 密码 | 来源 |
| --- | --- | --- | --- |
| PLATFORM | `admin` | `123456` | `org_user`，tenant_id=0，user_type=3 |
| B | `13234545678` | `123456` | `org_user`，tenant_id>0，user_type=1 |
| C | 无现成账号 | - | 可用 `org_user` + user_type=2 创建 |

> 已按你的要求把现有 `org_user` 密码统一重置为 `123456`（BCrypt `{bcrypt}$2a$...`）。

## 四、day3 认证链路

### 1. 网关白名单

以下路径不要求 Bearer Token：

```text
/api/auth/login
/api/auth/login-page
/api/auth/sso
/api/auth/token
/api/auth/refreshToken
/api/auth/logout
/api/org/tenant/apply
/api/org/tenant/apply/progress
```

其余 `/api/**` 必须带 `Authorization: Bearer <accessToken>`；网关验签后写：

```text
X-User-Id / X-Tenant-Id / X-Username / X-Realm / X-Client-Id / X-Sid
```

并先删除客户端伪造的同名头。生产只暴露 9999，不暴露 9000。

### 2. 自研 SSO 接口

| 方法 | 路径 | 作用 |
| --- | --- | --- |
| POST | `/api/auth/login` | JSON 验密；建 SID、写 Cookie、返回 access/refresh |
| POST | `/api/auth/login-page` | 表单登录；Set-Cookie 后 302 回 SSO |
| GET | `/api/auth/sso` | 有 SID 发 code 并 302；无 SID 302 到登录页 |
| POST | `/api/auth/token` | 一次性 code 换 access/refresh |
| POST | `/api/auth/refreshToken` | 校验 SID + refresh → 新 access（轮换 refresh） |
| POST | `/api/auth/logout?realm=xxx` | 只退当前 realm |

四件套：

| 件 | 存储 | 说明 |
| --- | --- | --- |
| SID | Redis `auth:{realm}:sid:{sid}` + Cookie `SID_{realm}` | 空闲 900 秒滑动过期 |
| code | Redis `auth:{realm}:code:{code}` | 30 秒、一次性 |
| accessToken | 前端 localStorage | JWT，默认 900 秒 |
| refreshToken | Redis `auth:{realm}:refresh:{token}` | 默认 7 天；每个 client 各自一份 |

JWT payload：

```text
sub=username, userId, tenantId, username, sid, realm, aud=clientId, iat, exp
```

签名算法 HS256，密钥 `auth.jwt.secret` **必须与网关 `gateway.auth.jwt-secret` 完全一致**。

### 3. 三个登录域

| realm | 账号来源 | Cookie | 说明 |
| --- | --- | --- | --- |
| `PLATFORM` | `org_user` tenant_id=0、user_type=3 | `SID_PLATFORM` | 运营台 / 第二平台应用 |
| `B` | `org_user` tenant_id>0、user_type=1、租户启用 | `SID_B` | 企业工作台 |
| `C` | `org_user` tenant_id=0、user_type=2 | `SID_C` | 个人用户/商城（配置预留） |

规则：

- **同 realm 多个应用免登**：5173 与 5175 都是 PLATFORM，共用 `SID_PLATFORM`；
- **跨 realm 必须重新登录**：5173 登录后打开 5174（B）会回到 5174 登录页；
- B/C 票打 `/api/**`（要求 PLATFORM）会被网关 **403**；
- logout 只删除当前 realm 的 SID、refresh 和 Cookie。

### 4. 前端 SSO 流程

```text
无本地 Token
  → 整页打开 9999 /api/auth/sso?clientId&redirectUri&state
  → 无 SID：302 到该 client 的登录页
  → 登录成功：写 SID Cookie，再整页回 sso
  → 有 SID：发 code，302 到 /sso/callback?code&state
  → 回调 POST /api/auth/token，存 access/refresh 到本站 localStorage
```

## 五、day2 业务（保留）

- 应用管理：`POST /api/auth/app/create` 自动生成 `app_key` / `app_secret`，明文 secret 仅返回一次；
- 应用准入：`sys_tenant_app` 自动补 `createBy=1`、`createTime`；
- 租户入住：`POST /api/org/tenant/onboard` 一次写租户、根部门、超管、员工、本地身份，并授权；
- 企业自助：`POST /api/org/tenant/apply` + `PUT /api/org/tenant/{id}/audit`；
- RabbitMQ：审核结果发 `sms.fanout.exchange`，邮件/短信消费者先打日志；
- Redis：自助申请防刷（同 IP 60 秒，同编码/手机号 10 分钟；Redis 故障回退内存）；
- 20 张表 CRUD 与三层公共基类（`basic/base`）保持不变。

## 六、day3 新增配置

```yaml
auth:
  jwt:
    secret: ronghua-sso-secret-key-please-change-2026-ok
  sso:
    access-token-ttl: 900
    refresh-token-ttl: 604800
    sid-ttl: 900
    code-ttl: 30
    cookie-prefix: SID_
    cookie-domain: ""
    clients:
      - client-id: ronghua-admin      # 5173 PLATFORM
        realm: PLATFORM
        login-url: http://localhost:5173/login
        redirect-uris: [http://localhost:5173/sso/callback]
      - client-id: ronghua-admin-2    # 5175 PLATFORM（同域免登）
        realm: PLATFORM
        login-url: http://localhost:5175/login
        redirect-uris: [http://localhost:5175/sso/callback]
      - client-id: ronghua-workbench  # 5174 B（跨域重登）
        realm: B
        login-url: http://localhost:5174/login
        redirect-uris: [http://localhost:5174/sso/callback]
      - client-id: ronghua-mall       # C 预留
        realm: C
        login-url: http://localhost:5176/login
        redirect-uris: [http://localhost:5176/sso/callback]
```

> 统一使用 `localhost` 访问前端和网关；`127.0.0.1` 与 `localhost` 在浏览器里是不同 Cookie 主机。

## 七、权限方案（day4 落地）

day3 只做方案与清单，不写权限拦截代码。详见：

- [`docs/day3-permission-design.md`](docs/day3-permission-design.md)

包括：菜单/按钮/接口/数据四层、JWT 只放身份、动态菜单、Redis 权限缓存、
`@NoLogin` / `@NoPermission` / `@RequiresPermission`、拦截顺序、租户隔离与 `data_scope`。

## 八、目录结构（day3 关键部分）

```text
src/main/java/cn/ronghuanet
├── basic
│   ├── base/                 # BaseController / BaseService / BaseServiceImpl / BaseMapper
│   ├── annotation/NoLogin
│   ├── ratelimit/ApplyRateLimiter
│   └── util/SecureTokenUtil、PasswordUtil、IpUtil、SnowflakeIdGenerator
├── auth
│   ├── api                   # ITenantAuthApi（跨模块授权）
│   ├── config/PasswordConfig # 只保留 BCrypt，不再有 Spring Security 链
│   ├── controller/AuthController
│   ├── dto                   # LoginRequest / TokenResponse 等
│   ├── sso                   # SsoService / SsoStore / JwtTokenUtil / SsoProperties
│   │   └── model             # SsoSession / SsoCode / SsoRefresh
│   └── ...                   # 应用、角色、菜单、权限、日志 CRUD
└── org
    ├── dto                   # TenantOnboardDTO / TenantAuditDTO
    ├── mq                    # RabbitMQ 审核通知
    └── ...                   # 租户、部门、用户、员工、客户、身份等
```

## 九、已验证

- 业务 `mvn package`（临时 Maven 3.9.9）：**BUILD SUCCESS**，168 个 Java 源文件；
- 网关 `mvn package`：**BUILD SUCCESS**；
- 网关：白名单 200；非白名单无 Token 401；B 票打 `/api/**` 403；PLATFORM 票 200；
- 登录：PLATFORM admin、B 13234545678、C 临时 user_type=2 均成功，JWT realm 正确；
- SSO：PLATFORM code 换票；5175 使用 SID_PLATFORM 同域免登；5174 B 跨域回到登录页；
- refresh：SID Cookie + refresh 成功换新 access；同域多应用各自 refresh 互不覆盖；
- logout：只清当前 realm 的 SID/refresh/Cookie；
- 前端：5173 登录 → 5175 免登 → 5174 跨域重登 → 401 自动刷新 → 退出，全部通过；
- 测试数据已清理；现有 `admin` / `13234545678` 密码已重置为 123456。

## 十、当前不做

- day4：`@RequiresPermission` 拦截器、权限码扫描、动态菜单、`v-perm`、`data_scope` SQL、字段脱敏；
- 真实邮件 / 短信通道（消费者目前只打日志）；
- 真实企微 / 钉钉通讯录同步与 Excel 导入；
- 生产级 JWT 密钥托管、刷新令牌吊销列表、网关限流。
