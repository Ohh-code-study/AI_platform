# roghua-api-gateway

day3 独立 API 网关（Spring Cloud Gateway / WebFlux），端口 **9999**。

> 工程名沿用课件拼写 `roghua-api-gateway`（少一个 n）；包名 `cn.ronghuanet.roghuaapigateway`。

## 1. 职责

```text
浏览器 / 前端
   │  http://localhost:9999/api/**
   ▼
网关 9999
   ├── 白名单放行（登录、SSO、申请入驻）
   ├── 取 Bearer JWT，用 gateway.auth.jwt-secret 验签
   ├── 校验 JWT.realm 与路径要求的登录域
   ├── 删客户端伪造的 X-User-*，写真实身份头
   └── 原样转发到业务 9000（不剥 /api）
```

业务单体 **9000 不要对公网暴露**，只暴露网关 9999；否则可绕过网关伪造 `X-User-*`。

## 2. 启动

```bash
mvn -DskipTests package
java -jar target/roghua-api-gateway-0.0.1-SNAPSHOT.jar
```

启动顺序：**业务 9000 → 网关 9999 → 前端**。

## 3. 路由

`application.yml`：

```yaml
spring:
  cloud:
    gateway:
      routes:
        - id: api-route
          uri: http://localhost:9000
          predicates:
            - Path=/api/**
        - id: b-route
          uri: http://localhost:9000
          predicates:
            - Path=/b/**
        - id: c-route
          uri: http://localhost:9000
          predicates:
            - Path=/c/**
```

- **禁止** `StripPrefix`：业务 Controller 路径自带 `/api`。
- 路由必须写在 `spring.cloud.gateway.routes` 下。

## 4. 鉴权配置

```yaml
gateway:
  auth:
    jwt-secret: ronghua-sso-secret-key-please-change-2026-ok
    white-list:
      - /api/auth/login
      - /api/auth/login-page
      - /api/auth/sso
      - /api/auth/token
      - /api/auth/refreshToken
      - /api/auth/logout
      - /api/org/tenant/apply
      - /api/org/tenant/apply/progress
    realm-routes:
      - pattern: /c/**
        realm: C
      - pattern: /b/**
        realm: B
      - pattern: /api/**
        realm: PLATFORM
```

- `jwt-secret` 必须与业务 `auth.jwt.secret` 完全一致；
- 白名单路径不验 Token；
- 非白名单无 Token → **401**；
- 有 Token 但 realm 与路径要求不符 → **403**（如 B 票打 `/api/**`）。

## 5. 全局过滤器

`src/main/java/cn/ronghuanet/roghuaapigateway/config/AuthGlobalFilter.java`

顺序：

1. `OPTIONS` 预检 / 白名单 → 直接放行；
2. 取 `Authorization: Bearer ...`，缺失 → 401；
3. jjwt 0.11.5 验签，失败 → 401；
4. 读 JWT `realm`，与 `realm-routes` 匹配，失败 → 403；
5. 删除客户端同名头，写入：

```text
X-User-Id / X-Tenant-Id / X-Username / X-Realm / X-Client-Id / X-Sid
```

6. 转发下游。

## 6. 最小验收

```bash
# 白名单：应 200（业务返回 404/400 也算穿过网关）
curl -i "http://localhost:9999/api/org/tenant/apply/progress?tenantCode=none"

# 非白名单无 Token：应 401
curl -i "http://localhost:9999/api/org/tenant/page?pageNum=1&pageSize=1"
```

登录拿票后验证：

```bash
# PLATFORM 登录
curl -s -X POST "http://localhost:9999/api/auth/login" \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"123456","clientId":"ronghua-admin","realm":"PLATFORM"}'

# B 登录
curl -s -X POST "http://localhost:9999/api/auth/login" \
  -H "Content-Type: application/json" \
  -d '{"username":"13234545678","password":"123456","clientId":"ronghua-workbench","realm":"B"}'
```

用 B 的 accessToken 调 `/api/org/tenant/page` 应 **403**；用 PLATFORM 的应 **200**。

## 7. 依赖

| 组件 | 版本 |
| --- | --- |
| Spring Boot | 3.3.5 |
| Spring Cloud | 2023.0.3 |
| Spring Cloud Gateway | 4.1.x |
| jjwt | 0.11.5（与业务同一套 API） |
| JDK | 17 |
