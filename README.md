# AI_platform 项目总览（day3）

本目录包含三个工程和课程资料：

```text
AI_platform/
├── ronghua_enterprise_platform/   # 业务单体 :9000（组织/应用/权限/SSO 发牌）
├── roghua-api-gateway/            # API 网关 :9999（验牌/白名单/realm/X-User-*）
├── ronghua-admin/                 # Vue 前端（5173/5174/5175）
└── doc/                           # day2/day3 课件
```

## 一、整体架构

```text
浏览器 5173/5174/5175
        │  /api 代理
        ▼
网关 9999
  白名单 / JWT 验签 / realm 校验 / 写 X-User-*
        │  /api/** 原样转发
        ▼
业务 9000
  自研 SSO 发牌 + 租户/应用/权限/CRUD + RabbitMQ + Redis
        │
        ├── MySQL ai_platform（20 张表）
        ├── Redis（SID/code/refresh/防刷）
        └── RabbitMQ（审核通知）
```

## 二、启动顺序

1. MySQL（3306，`ai_platform`，root/123456）
2. Redis（6379，本机 `D:\soft\redis-windows-7.2.1`，密码 123456）
3. RabbitMQ（5672，guest/guest）
4. 业务 `ronghua_enterprise_platform`（9000）
5. 网关 `roghua-api-gateway`（9999）
6. 前端：
   - `npm run dev` → 5173 平台运营台
   - `npm run dev:workbench` → 5174 企业工作台（B）
   - `npm run dev:admin2` → 5175 第二个平台应用（PLATFORM，验证免登）

## 三、测试账号

| 域 | 账号 | 密码 |
| --- | --- | --- |
| PLATFORM | `admin` | `123456` |
| B | `13234545678` | `123456` |

## 四、三条主线

### 1. 平台运营（day1/day2）

- 20 张表 CRUD；
- 应用上架：自动生成 `app_key` / `app_secret`；
- 租户入住：租户 + 部门 + 超管 + 员工 + 本地身份 + 应用准入 + 角色；
- 企业自助申请 + 审核 + RabbitMQ 通知 + Redis 防刷。

### 2. 登录与网关（day3）

- 自研 SSO：SID + code + JWT + refresh；
- 网关 9999 统一验牌，业务 9000 不再自己验 JWT；
- 三个登录域 PLATFORM / B / C：
  - 同域多应用免登（5173 ↔ 5175）；
  - 跨域必须重登（5173 → 5174 B）；
  - B/C 票打平台 `/api/**` → 403；
- 前端登录页、SSO 回调、路由守卫、401 自动 refresh、退出。

### 3. 权限（day4）

day3 只输出方案，不写代码：

- 菜单 / 按钮 / 接口 / 数据四层；
- `@NoLogin` / `@NoPermission` / `@RequiresPermission`；
- 动态菜单、`v-perm`、Redis 权限缓存、租户隔离与 `data_scope`。

详见 `ronghua_enterprise_platform/docs/day3-permission-design.md`。

## 五、推荐阅读顺序

1. `ronghua_enterprise_platform/README.md`：业务单体、SSO、配置、测试账号；
2. `roghua-api-gateway/README.md`：网关路由、白名单、JWT 过滤器；
3. `ronghua-admin/README.md`：前端登录链路、三个实例、环境变量；
4. `doc/项目实战-day3.md`：课件原始需求；
5. `ronghua_enterprise_platform/docs/day3-permission-design.md`：day4 权限方案。

## 六、当前边界

- day3 已完成：SAS 停用、网关、自研 SSO、三登录域、前端登录/刷新/退出；
- day4 待做：权限拦截、动态菜单、按钮权限、数据权限；
- 尚未接真实邮件/短信、企微/钉钉通讯录同步、Excel 导入。
