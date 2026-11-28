# 代码文件清单

每个表对应 7 个文件：domain / query / mapper / service / impl / controller / mapper XML。

## 组织域 cn.ronghuanet.org

| 实体 | domain | query | mapper | service | impl | controller | XML |
| --- | --- | --- | --- | --- | --- | --- | --- |
| `OrgCustomer` | [OrgCustomer.java](src/main/java/cn/ronghuanet/org/domain/OrgCustomer.java) | [OrgCustomerQuery.java](src/main/java/cn/ronghuanet/org/query/OrgCustomerQuery.java) | [OrgCustomerMapper.java](src/main/java/cn/ronghuanet/org/mapper/OrgCustomerMapper.java) | [OrgCustomerService.java](src/main/java/cn/ronghuanet/org/service/OrgCustomerService.java) | [OrgCustomerServiceImpl.java](src/main/java/cn/ronghuanet/org/impl/OrgCustomerServiceImpl.java) | [OrgCustomerController.java](src/main/java/cn/ronghuanet/org/controller/OrgCustomerController.java) | [OrgCustomerMapper.xml](src/main/resources/cn/ronghuanet/org/mapper/OrgCustomerMapper.xml) |
| `OrgDept` | [OrgDept.java](src/main/java/cn/ronghuanet/org/domain/OrgDept.java) | [OrgDeptQuery.java](src/main/java/cn/ronghuanet/org/query/OrgDeptQuery.java) | [OrgDeptMapper.java](src/main/java/cn/ronghuanet/org/mapper/OrgDeptMapper.java) | [OrgDeptService.java](src/main/java/cn/ronghuanet/org/service/OrgDeptService.java) | [OrgDeptServiceImpl.java](src/main/java/cn/ronghuanet/org/impl/OrgDeptServiceImpl.java) | [OrgDeptController.java](src/main/java/cn/ronghuanet/org/controller/OrgDeptController.java) | [OrgDeptMapper.xml](src/main/resources/cn/ronghuanet/org/mapper/OrgDeptMapper.xml) |
| `OrgEmployee` | [OrgEmployee.java](src/main/java/cn/ronghuanet/org/domain/OrgEmployee.java) | [OrgEmployeeQuery.java](src/main/java/cn/ronghuanet/org/query/OrgEmployeeQuery.java) | [OrgEmployeeMapper.java](src/main/java/cn/ronghuanet/org/mapper/OrgEmployeeMapper.java) | [OrgEmployeeService.java](src/main/java/cn/ronghuanet/org/service/OrgEmployeeService.java) | [OrgEmployeeServiceImpl.java](src/main/java/cn/ronghuanet/org/impl/OrgEmployeeServiceImpl.java) | [OrgEmployeeController.java](src/main/java/cn/ronghuanet/org/controller/OrgEmployeeController.java) | [OrgEmployeeMapper.xml](src/main/resources/cn/ronghuanet/org/mapper/OrgEmployeeMapper.xml) |
| `OrgImportTask` | [OrgImportTask.java](src/main/java/cn/ronghuanet/org/domain/OrgImportTask.java) | [OrgImportTaskQuery.java](src/main/java/cn/ronghuanet/org/query/OrgImportTaskQuery.java) | [OrgImportTaskMapper.java](src/main/java/cn/ronghuanet/org/mapper/OrgImportTaskMapper.java) | [OrgImportTaskService.java](src/main/java/cn/ronghuanet/org/service/OrgImportTaskService.java) | [OrgImportTaskServiceImpl.java](src/main/java/cn/ronghuanet/org/impl/OrgImportTaskServiceImpl.java) | [OrgImportTaskController.java](src/main/java/cn/ronghuanet/org/controller/OrgImportTaskController.java) | [OrgImportTaskMapper.xml](src/main/resources/cn/ronghuanet/org/mapper/OrgImportTaskMapper.xml) |
| `OrgInvite` | [OrgInvite.java](src/main/java/cn/ronghuanet/org/domain/OrgInvite.java) | [OrgInviteQuery.java](src/main/java/cn/ronghuanet/org/query/OrgInviteQuery.java) | [OrgInviteMapper.java](src/main/java/cn/ronghuanet/org/mapper/OrgInviteMapper.java) | [OrgInviteService.java](src/main/java/cn/ronghuanet/org/service/OrgInviteService.java) | [OrgInviteServiceImpl.java](src/main/java/cn/ronghuanet/org/impl/OrgInviteServiceImpl.java) | [OrgInviteController.java](src/main/java/cn/ronghuanet/org/controller/OrgInviteController.java) | [OrgInviteMapper.xml](src/main/resources/cn/ronghuanet/org/mapper/OrgInviteMapper.xml) |
| `OrgSyncConfig` | [OrgSyncConfig.java](src/main/java/cn/ronghuanet/org/domain/OrgSyncConfig.java) | [OrgSyncConfigQuery.java](src/main/java/cn/ronghuanet/org/query/OrgSyncConfigQuery.java) | [OrgSyncConfigMapper.java](src/main/java/cn/ronghuanet/org/mapper/OrgSyncConfigMapper.java) | [OrgSyncConfigService.java](src/main/java/cn/ronghuanet/org/service/OrgSyncConfigService.java) | [OrgSyncConfigServiceImpl.java](src/main/java/cn/ronghuanet/org/impl/OrgSyncConfigServiceImpl.java) | [OrgSyncConfigController.java](src/main/java/cn/ronghuanet/org/controller/OrgSyncConfigController.java) | [OrgSyncConfigMapper.xml](src/main/resources/cn/ronghuanet/org/mapper/OrgSyncConfigMapper.xml) |
| `OrgSyncLog` | [OrgSyncLog.java](src/main/java/cn/ronghuanet/org/domain/OrgSyncLog.java) | [OrgSyncLogQuery.java](src/main/java/cn/ronghuanet/org/query/OrgSyncLogQuery.java) | [OrgSyncLogMapper.java](src/main/java/cn/ronghuanet/org/mapper/OrgSyncLogMapper.java) | [OrgSyncLogService.java](src/main/java/cn/ronghuanet/org/service/OrgSyncLogService.java) | [OrgSyncLogServiceImpl.java](src/main/java/cn/ronghuanet/org/impl/OrgSyncLogServiceImpl.java) | [OrgSyncLogController.java](src/main/java/cn/ronghuanet/org/controller/OrgSyncLogController.java) | [OrgSyncLogMapper.xml](src/main/resources/cn/ronghuanet/org/mapper/OrgSyncLogMapper.xml) |
| `OrgTenant` | [OrgTenant.java](src/main/java/cn/ronghuanet/org/domain/OrgTenant.java) | [OrgTenantQuery.java](src/main/java/cn/ronghuanet/org/query/OrgTenantQuery.java) | [OrgTenantMapper.java](src/main/java/cn/ronghuanet/org/mapper/OrgTenantMapper.java) | [OrgTenantService.java](src/main/java/cn/ronghuanet/org/service/OrgTenantService.java) | [OrgTenantServiceImpl.java](src/main/java/cn/ronghuanet/org/impl/OrgTenantServiceImpl.java) | [OrgTenantController.java](src/main/java/cn/ronghuanet/org/controller/OrgTenantController.java) | [OrgTenantMapper.xml](src/main/resources/cn/ronghuanet/org/mapper/OrgTenantMapper.xml) |
| `OrgUser` | [OrgUser.java](src/main/java/cn/ronghuanet/org/domain/OrgUser.java) | [OrgUserQuery.java](src/main/java/cn/ronghuanet/org/query/OrgUserQuery.java) | [OrgUserMapper.java](src/main/java/cn/ronghuanet/org/mapper/OrgUserMapper.java) | [OrgUserService.java](src/main/java/cn/ronghuanet/org/service/OrgUserService.java) | [OrgUserServiceImpl.java](src/main/java/cn/ronghuanet/org/impl/OrgUserServiceImpl.java) | [OrgUserController.java](src/main/java/cn/ronghuanet/org/controller/OrgUserController.java) | [OrgUserMapper.xml](src/main/resources/cn/ronghuanet/org/mapper/OrgUserMapper.xml) |
| `OrgUserIdentity` | [OrgUserIdentity.java](src/main/java/cn/ronghuanet/org/domain/OrgUserIdentity.java) | [OrgUserIdentityQuery.java](src/main/java/cn/ronghuanet/org/query/OrgUserIdentityQuery.java) | [OrgUserIdentityMapper.java](src/main/java/cn/ronghuanet/org/mapper/OrgUserIdentityMapper.java) | [OrgUserIdentityService.java](src/main/java/cn/ronghuanet/org/service/OrgUserIdentityService.java) | [OrgUserIdentityServiceImpl.java](src/main/java/cn/ronghuanet/org/impl/OrgUserIdentityServiceImpl.java) | [OrgUserIdentityController.java](src/main/java/cn/ronghuanet/org/controller/OrgUserIdentityController.java) | [OrgUserIdentityMapper.xml](src/main/resources/cn/ronghuanet/org/mapper/OrgUserIdentityMapper.xml) |

## 认证域 cn.ronghuanet.auth

| 实体 | domain | query | mapper | service | impl | controller | XML |
| --- | --- | --- | --- | --- | --- | --- | --- |
| `SysApp` | [SysApp.java](src/main/java/cn/ronghuanet/auth/domain/SysApp.java) | [SysAppQuery.java](src/main/java/cn/ronghuanet/auth/query/SysAppQuery.java) | [SysAppMapper.java](src/main/java/cn/ronghuanet/auth/mapper/SysAppMapper.java) | [SysAppService.java](src/main/java/cn/ronghuanet/auth/service/SysAppService.java) | [SysAppServiceImpl.java](src/main/java/cn/ronghuanet/auth/impl/SysAppServiceImpl.java) | [SysAppController.java](src/main/java/cn/ronghuanet/auth/controller/SysAppController.java) | [SysAppMapper.xml](src/main/resources/cn/ronghuanet/auth/mapper/SysAppMapper.xml) |
| `SysAuditLog` | [SysAuditLog.java](src/main/java/cn/ronghuanet/auth/domain/SysAuditLog.java) | [SysAuditLogQuery.java](src/main/java/cn/ronghuanet/auth/query/SysAuditLogQuery.java) | [SysAuditLogMapper.java](src/main/java/cn/ronghuanet/auth/mapper/SysAuditLogMapper.java) | [SysAuditLogService.java](src/main/java/cn/ronghuanet/auth/service/SysAuditLogService.java) | [SysAuditLogServiceImpl.java](src/main/java/cn/ronghuanet/auth/impl/SysAuditLogServiceImpl.java) | [SysAuditLogController.java](src/main/java/cn/ronghuanet/auth/controller/SysAuditLogController.java) | [SysAuditLogMapper.xml](src/main/resources/cn/ronghuanet/auth/mapper/SysAuditLogMapper.xml) |
| `SysLoginLog` | [SysLoginLog.java](src/main/java/cn/ronghuanet/auth/domain/SysLoginLog.java) | [SysLoginLogQuery.java](src/main/java/cn/ronghuanet/auth/query/SysLoginLogQuery.java) | [SysLoginLogMapper.java](src/main/java/cn/ronghuanet/auth/mapper/SysLoginLogMapper.java) | [SysLoginLogService.java](src/main/java/cn/ronghuanet/auth/service/SysLoginLogService.java) | [SysLoginLogServiceImpl.java](src/main/java/cn/ronghuanet/auth/impl/SysLoginLogServiceImpl.java) | [SysLoginLogController.java](src/main/java/cn/ronghuanet/auth/controller/SysLoginLogController.java) | [SysLoginLogMapper.xml](src/main/resources/cn/ronghuanet/auth/mapper/SysLoginLogMapper.xml) |
| `SysMenu` | [SysMenu.java](src/main/java/cn/ronghuanet/auth/domain/SysMenu.java) | [SysMenuQuery.java](src/main/java/cn/ronghuanet/auth/query/SysMenuQuery.java) | [SysMenuMapper.java](src/main/java/cn/ronghuanet/auth/mapper/SysMenuMapper.java) | [SysMenuService.java](src/main/java/cn/ronghuanet/auth/service/SysMenuService.java) | [SysMenuServiceImpl.java](src/main/java/cn/ronghuanet/auth/impl/SysMenuServiceImpl.java) | [SysMenuController.java](src/main/java/cn/ronghuanet/auth/controller/SysMenuController.java) | [SysMenuMapper.xml](src/main/resources/cn/ronghuanet/auth/mapper/SysMenuMapper.xml) |
| `SysPermission` | [SysPermission.java](src/main/java/cn/ronghuanet/auth/domain/SysPermission.java) | [SysPermissionQuery.java](src/main/java/cn/ronghuanet/auth/query/SysPermissionQuery.java) | [SysPermissionMapper.java](src/main/java/cn/ronghuanet/auth/mapper/SysPermissionMapper.java) | [SysPermissionService.java](src/main/java/cn/ronghuanet/auth/service/SysPermissionService.java) | [SysPermissionServiceImpl.java](src/main/java/cn/ronghuanet/auth/impl/SysPermissionServiceImpl.java) | [SysPermissionController.java](src/main/java/cn/ronghuanet/auth/controller/SysPermissionController.java) | [SysPermissionMapper.xml](src/main/resources/cn/ronghuanet/auth/mapper/SysPermissionMapper.xml) |
| `SysRole` | [SysRole.java](src/main/java/cn/ronghuanet/auth/domain/SysRole.java) | [SysRoleQuery.java](src/main/java/cn/ronghuanet/auth/query/SysRoleQuery.java) | [SysRoleMapper.java](src/main/java/cn/ronghuanet/auth/mapper/SysRoleMapper.java) | [SysRoleService.java](src/main/java/cn/ronghuanet/auth/service/SysRoleService.java) | [SysRoleServiceImpl.java](src/main/java/cn/ronghuanet/auth/impl/SysRoleServiceImpl.java) | [SysRoleController.java](src/main/java/cn/ronghuanet/auth/controller/SysRoleController.java) | [SysRoleMapper.xml](src/main/resources/cn/ronghuanet/auth/mapper/SysRoleMapper.xml) |
| `SysRoleMenu` | [SysRoleMenu.java](src/main/java/cn/ronghuanet/auth/domain/SysRoleMenu.java) | [SysRoleMenuQuery.java](src/main/java/cn/ronghuanet/auth/query/SysRoleMenuQuery.java) | [SysRoleMenuMapper.java](src/main/java/cn/ronghuanet/auth/mapper/SysRoleMenuMapper.java) | [SysRoleMenuService.java](src/main/java/cn/ronghuanet/auth/service/SysRoleMenuService.java) | [SysRoleMenuServiceImpl.java](src/main/java/cn/ronghuanet/auth/impl/SysRoleMenuServiceImpl.java) | [SysRoleMenuController.java](src/main/java/cn/ronghuanet/auth/controller/SysRoleMenuController.java) | [SysRoleMenuMapper.xml](src/main/resources/cn/ronghuanet/auth/mapper/SysRoleMenuMapper.xml) |
| `SysRolePermission` | [SysRolePermission.java](src/main/java/cn/ronghuanet/auth/domain/SysRolePermission.java) | [SysRolePermissionQuery.java](src/main/java/cn/ronghuanet/auth/query/SysRolePermissionQuery.java) | [SysRolePermissionMapper.java](src/main/java/cn/ronghuanet/auth/mapper/SysRolePermissionMapper.java) | [SysRolePermissionService.java](src/main/java/cn/ronghuanet/auth/service/SysRolePermissionService.java) | [SysRolePermissionServiceImpl.java](src/main/java/cn/ronghuanet/auth/impl/SysRolePermissionServiceImpl.java) | [SysRolePermissionController.java](src/main/java/cn/ronghuanet/auth/controller/SysRolePermissionController.java) | [SysRolePermissionMapper.xml](src/main/resources/cn/ronghuanet/auth/mapper/SysRolePermissionMapper.xml) |
| `SysTenantApp` | [SysTenantApp.java](src/main/java/cn/ronghuanet/auth/domain/SysTenantApp.java) | [SysTenantAppQuery.java](src/main/java/cn/ronghuanet/auth/query/SysTenantAppQuery.java) | [SysTenantAppMapper.java](src/main/java/cn/ronghuanet/auth/mapper/SysTenantAppMapper.java) | [SysTenantAppService.java](src/main/java/cn/ronghuanet/auth/service/SysTenantAppService.java) | [SysTenantAppServiceImpl.java](src/main/java/cn/ronghuanet/auth/impl/SysTenantAppServiceImpl.java) | [SysTenantAppController.java](src/main/java/cn/ronghuanet/auth/controller/SysTenantAppController.java) | [SysTenantAppMapper.xml](src/main/resources/cn/ronghuanet/auth/mapper/SysTenantAppMapper.xml) |
| `SysUserRole` | [SysUserRole.java](src/main/java/cn/ronghuanet/auth/domain/SysUserRole.java) | [SysUserRoleQuery.java](src/main/java/cn/ronghuanet/auth/query/SysUserRoleQuery.java) | [SysUserRoleMapper.java](src/main/java/cn/ronghuanet/auth/mapper/SysUserRoleMapper.java) | [SysUserRoleService.java](src/main/java/cn/ronghuanet/auth/service/SysUserRoleService.java) | [SysUserRoleServiceImpl.java](src/main/java/cn/ronghuanet/auth/impl/SysUserRoleServiceImpl.java) | [SysUserRoleController.java](src/main/java/cn/ronghuanet/auth/controller/SysUserRoleController.java) | [SysUserRoleMapper.xml](src/main/resources/cn/ronghuanet/auth/mapper/SysUserRoleMapper.xml) |

## 关联表返回对象（嵌套查询）

- [SysRoleMenuVO.java](src/main/java/cn/ronghuanet/auth/domain/SysRoleMenuVO.java)
- [SysRolePermissionVO.java](src/main/java/cn/ronghuanet/auth/domain/SysRolePermissionVO.java)
- [SysUserRoleVO.java](src/main/java/cn/ronghuanet/auth/domain/SysUserRoleVO.java)

## 启动类

- [PlatformApplication.java](src/main/java/cn/ronghuanet/PlatformApplication.java)

## 公共层

- [BaseEntity.java](src/main/java/cn/ronghuanet/basic/base/BaseEntity.java)
- [TenantEntity.java](src/main/java/cn/ronghuanet/basic/base/TenantEntity.java)
- [BaseMapper.java](src/main/java/cn/ronghuanet/basic/base/BaseMapper.java)
- [BaseService.java](src/main/java/cn/ronghuanet/basic/base/BaseService.java)
- [BaseServiceImpl.java](src/main/java/cn/ronghuanet/basic/base/BaseServiceImpl.java)
- [BaseController.java](src/main/java/cn/ronghuanet/basic/base/BaseController.java)
- [BusinessException.java](src/main/java/cn/ronghuanet/basic/BusinessException.java)
- [JacksonConfig.java](src/main/java/cn/ronghuanet/basic/config/JacksonConfig.java)
- [Knife4jConfig.java](src/main/java/cn/ronghuanet/basic/config/Knife4jConfig.java)
- [GlobalExceptionHandler.java](src/main/java/cn/ronghuanet/basic/GlobalExceptionHandler.java)
- [PageQuery.java](src/main/java/cn/ronghuanet/basic/PageQuery.java)
- [PageResult.java](src/main/java/cn/ronghuanet/basic/PageResult.java)
- [R.java](src/main/java/cn/ronghuanet/basic/R.java)
- [SnowflakeIdGenerator.java](src/main/java/cn/ronghuanet/basic/util/SnowflakeIdGenerator.java)

## day2 新增文件

### 公共层

- [SecureTokenUtil.java](src/main/java/cn/ronghuanet/basic/util/SecureTokenUtil.java)
- [PasswordUtil.java](src/main/java/cn/ronghuanet/basic/util/PasswordUtil.java)
- [IpUtil.java](src/main/java/cn/ronghuanet/basic/util/IpUtil.java)
- [CommonConstants.java](src/main/java/cn/ronghuanet/basic/constants/CommonConstants.java)
- [NoLogin.java](src/main/java/cn/ronghuanet/basic/annotation/NoLogin.java)
- [ApplyRateLimiter.java](src/main/java/cn/ronghuanet/basic/ratelimit/ApplyRateLimiter.java)

### 认证域

- [ITenantAuthApi.java](src/main/java/cn/ronghuanet/auth/api/ITenantAuthApi.java)
- [TenantAuthApiImpl.java](src/main/java/cn/ronghuanet/auth/api/impl/TenantAuthApiImpl.java)
- [AppCreateResult.java](src/main/java/cn/ronghuanet/auth/dto/AppCreateResult.java)
- [PasswordConfig.java](src/main/java/cn/ronghuanet/auth/config/PasswordConfig.java)
- [AuthController.java](src/main/java/cn/ronghuanet/auth/controller/AuthController.java)
- [LoginRequest.java](src/main/java/cn/ronghuanet/auth/dto/LoginRequest.java)
- [TokenRequest.java](src/main/java/cn/ronghuanet/auth/dto/TokenRequest.java)
- [RefreshRequest.java](src/main/java/cn/ronghuanet/auth/dto/RefreshRequest.java)
- [TokenResponse.java](src/main/java/cn/ronghuanet/auth/dto/TokenResponse.java)
- [SsoClient.java](src/main/java/cn/ronghuanet/auth/sso/SsoClient.java)
- [SsoProperties.java](src/main/java/cn/ronghuanet/auth/sso/SsoProperties.java)
- [SsoStore.java](src/main/java/cn/ronghuanet/auth/sso/SsoStore.java)
- [JwtTokenUtil.java](src/main/java/cn/ronghuanet/auth/sso/JwtTokenUtil.java)
- [SsoService.java](src/main/java/cn/ronghuanet/auth/sso/SsoService.java)
- [SsoSession.java](src/main/java/cn/ronghuanet/auth/sso/model/SsoSession.java)
- [SsoCode.java](src/main/java/cn/ronghuanet/auth/sso/model/SsoCode.java)
- [SsoRefresh.java](src/main/java/cn/ronghuanet/auth/sso/model/SsoRefresh.java)

> day2 的 SAS 相关类（SecurityConfig / AuthorizationServerJwtConfig /
> DbRegisteredClientRepository / SecurityPermitProperties / LoginUser /
> OrgUserDetailsService）已在 day3 删除。

### 组织域

- [TenantOnboardDTO.java](src/main/java/cn/ronghuanet/org/dto/TenantOnboardDTO.java)
- [TenantAuditDTO.java](src/main/java/cn/ronghuanet/org/dto/TenantAuditDTO.java)
- [TenantApplyProgressVO.java](src/main/java/cn/ronghuanet/org/dto/TenantApplyProgressVO.java)
- [RabbitmqConfig.java](src/main/java/cn/ronghuanet/org/mq/RabbitmqConfig.java)
- [TenantAuditNotifier.java](src/main/java/cn/ronghuanet/org/mq/TenantAuditNotifier.java)
- [TenantAuditEmailConsumer.java](src/main/java/cn/ronghuanet/org/mq/TenantAuditEmailConsumer.java)
- [TenantAuditSmsConsumer.java](src/main/java/cn/ronghuanet/org/mq/TenantAuditSmsConsumer.java)

### 静态资源

- `src/main/resources/static/favicon.ico`
- `src/main/resources/static/.well-known/appspecific/com.chrome.devtools.json`

## 独立网关工程

- [pom.xml](../roghua-api-gateway/pom.xml)
- [GatewayApplication.java](../roghua-api-gateway/src/main/java/cn/ronghuanet/roghuaapigateway/GatewayApplication.java)
- [GatewayAuthProperties.java](../roghua-api-gateway/src/main/java/cn/ronghuanet/roghuaapigateway/properties/GatewayAuthProperties.java)
- [AuthGlobalFilter.java](../roghua-api-gateway/src/main/java/cn/ronghuanet/roghuaapigateway/config/AuthGlobalFilter.java)
- [application.yml](../roghua-api-gateway/src/main/resources/application.yml)

> 合计 188 个 Java/XML 文件（不含 README、本清单、DDL、静态资源和独立网关工程）。其中 6 个为 `basic/base` 三层公共基类。
