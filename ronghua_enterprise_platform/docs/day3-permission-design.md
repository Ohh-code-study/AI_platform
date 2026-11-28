# day3 权限方案设计（day4 落地）

> day3 只定方案与清单；注解、扫描、拦截器、动态菜单、`v-perm`、数据权限 SQL
> 按 day4 拆步实现。本文件不是代码实现说明。

## 一、边界三句话

1. **网关验牌 ≠ 授权**：JWT 合法只说明“登录过”，不代表能操作。
2. **前端隐藏 ≠ 接口安全**：藏按钮只是体验，接口必须再拦一次。
3. **数据层必须带租户条件**：列表/详情/统计都要强制 `tenant_id`，再谈行/字段范围。

## 二、四层权限

| 层 | 控制什么 | 现有数据 | day4 要做什么 |
| --- | --- | --- | --- |
| 菜单 | 左侧能进哪些页 | `sys_menu`（目录/菜单/按钮，挂 `app_id`） | 登录后拉 `my-menus`，按角色过滤，动态侧边栏 |
| 按钮 | 页内操作显不显示 | `sys_menu.menu_type=2` + `perm_code` | 前端 `v-perm`，与后端权限码同一字符串 |
| 接口 | 绕过页面直接打 API | `sys_permission`（`perm_code`/`api_path`） | `@RequiresPermission` 或 URL 匹配；无码 403 |
| 数据 | 行级 / 字段级 | `sys_role.data_scope` | 租户强制隔离；`data_scope` 全部/本部门/本人；字段脱敏 |

## 三、RBAC 关系

```text
用户 ── sys_user_role ── 角色 ── sys_role_permission ── 权限码
                         │
              sys_role_menu ── 菜单/按钮（按 app_id 分组）
              接口权限（注解扫描进 sys_permission）
```

角色授权变更后：Redis 权限缓存要失效；前端菜单/按钮可轮询或重新登录刷新。

## 四、JWT 放什么

**结论：JWT 只放身份，不塞整棵菜单/全部权限码。**

- 网关/业务需要的身份：`userId`、`tenantId`、`realm`、`clientId`、`sid`、`username`；
- 菜单树、权限码列表：登录后/进站后调授权接口获取；
- 原因：JWT 体积、权限变更及时性、多站点按 `app_id` 过滤。

## 五、多站点动态菜单

- 菜单按 `app_id` / 站点分组；A 站只渲染 A 的树；
- 登录后调 `GET /api/auth/perm/my-menus`（day4 新增），按当前用户角色过滤；
- 前端可用 `import.meta.glob` 按组件路径动态注册；无菜单节点就没有入口；
- 按钮用 `v-perm="'system:user:delete'"`，权限码与后端注解一致。

## 六、权限变更同步

| 策略 | 做法 | 代价 |
| --- | --- | --- |
| 前端轮询 | 5～10 分钟重拉菜单/权限码 | 有延迟 |
| Redis 缓存 | `roleId → 权限码集合`，授权变更删缓存 | 必须保证失效 |
| MQ 推送（可选） | 角色/授权变更发消息，下游清缓存 | 成本高、实时性好 |

课堂最小可用：**Redis 缓存 + 授权变更清缓存**；轮询可后补。

## 七、业务侧拦截（day4）

请求链：

```text
浏览器 → 网关验 JWT、写 X-User-* → 业务
                                      ├ 权限拦截（有没有这个码）
                                      └ 查库时带 tenant_id / data_scope / 字段脱敏
```

### 三个注解

| 注解 | 含义 |
| --- | --- |
| `@NoLogin` | 不要求登录（登录/SSO、申请入驻） |
| `@NoPermission` | 必须登录，但不校验权限码（我的菜单、个人信息） |
| `@RequiresPermission("code")` | 必须拥有该权限码 |

### 拦截顺序

1. 非 `HandlerMethod` 放行；
2. 白名单 / `@NoLogin`；
3. 无 `X-User-Id` → 401；
4. 组装 `LoginUser` → `UserContext`（结束必须 `clear`）；
5. `@NoPermission` 放行；
6. `@RequiresPermission` 或 URL 匹配 `sys_permission`；
7. 无权限 → 403。

### 登记工具

- 扫描带 `@RequiresPermission` 的接口，批量 upsert `sys_permission`；
- 按 `appId + permCode` 去重；
- 工具接口 `@NoLogin`，仅内网可达。

## 八、数据与字段权限

| 层级 | 方案 |
| --- | --- |
| 租户 | 所有列表/详情/统计强制当前 `tenant_id`；平台租户 0 单独策略 |
| 行范围 | 读 `sys_role.data_scope`：全部/本部门/本部门及以下/本人/自定义 |
| 字段 | 手机号、密钥等脱敏或加密；序列化层按权限过滤 |

落地节奏（三选一）：

1. MyBatis 拦截器统一拼 `tenant_id` + `data_scope`（推荐，漏网少）；
2. 每个 Mapper 手写条件（灵活但易漏）；
3. 只做租户隔离，`data_scope` 留扩展点。

课堂默认：**租户隔离必做**；`data_scope` 做最小可用，不假实现。

## 九、day4 落地清单

| 步 | 产物 | 验收 |
| --- | --- | --- |
| 注解 | `@NoLogin` / `@NoPermission` / `@RequiresPermission` + 样例接口 | 编译过；拦截器能读到 |
| 扫描/白名单 | 权限码 upsert 工具；扫描进 `sys_permission` | 表里有码，可被角色勾选 |
| 动态菜单 | `my-menus` + 前端侧边栏 | 两个角色/两个站点菜单不同 |
| 权限拦截 | `AuthInterceptor` + Redis 缓存 | 有牌无码 403；改角色后缓存失效 |
| 按钮 | `v-perm` 同码显隐 | 藏按钮仍能拦 API |
| 数据权限 | 租户强制 + `data_scope` 最小实现 | 不同租户/部门看不到对方数据 |
