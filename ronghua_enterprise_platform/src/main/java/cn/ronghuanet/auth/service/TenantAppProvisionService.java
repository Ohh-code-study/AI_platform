package cn.ronghuanet.auth.service;

import cn.ronghuanet.auth.security.PermissionCache;
import cn.ronghuanet.basic.util.SnowflakeIdGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;

/**
 * 租户开通应用时自动补齐：
 * 1) 租户级应用管理员角色
 * 2) 该应用全部菜单 + 权限码
 * 3) 绑定到租户超管
 *
 * 避免新租户进入子系统时“登录成功但菜单为空”落到占位页。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TenantAppProvisionService {

    private final JdbcTemplate jdbcTemplate;
    private final SnowflakeIdGenerator idGenerator;
    private final PermissionCache permissionCache;

    @Transactional(rollbackFor = Exception.class)
    public void provisionApp(Long tenantId, Long appId) {
        if (tenantId == null || tenantId == 0L || appId == null) {
            return;
        }
        List<Map<String, Object>> apps = jdbcTemplate.queryForList(
                "SELECT app_key, app_name FROM sys_app WHERE id = ? AND deleted = 0", appId);
        if (apps.isEmpty()) {
            return;
        }
        String appKey = String.valueOf(apps.get(0).get("app_key"));
        String appName = String.valueOf(apps.get(0).get("app_name"));
        String roleCode = roleCodeOf(appKey);
        String roleName = appName + "管理员";

        Long roleId = findRoleId(tenantId, appId, roleCode);
        if (roleId == null) {
            roleId = idGenerator.nextId();
            jdbcTemplate.update(
                    "INSERT INTO sys_role (id, tenant_id, app_id, role_code, role_name, role_type, data_scope, sort, status, deleted) "
                            + "VALUES (?, ?, ?, ?, ?, 2, 1, 1, 1, 0)",
                    roleId, tenantId, appId, roleCode, roleName);
        }

        jdbcTemplate.update(
                "INSERT IGNORE INTO sys_role_menu (role_id, menu_id) "
                        + "SELECT ?, id FROM sys_menu WHERE app_id = ? AND status = 1", roleId, appId);
        jdbcTemplate.update(
                "INSERT IGNORE INTO sys_role_permission (role_id, permission_id) "
                        + "SELECT ?, id FROM sys_permission WHERE app_id = ? AND status = 1", roleId, appId);

        Long adminId = findTenantAdmin(tenantId);
        if (adminId == null) {
            log.warn("租户[{}]暂无管理员账号，应用[{}]角色已建但未绑定", tenantId, appId);
            return;
        }
        Integer bound = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM sys_user_role WHERE user_id = ? AND role_id = ?",
                Integer.class, adminId, roleId);
        if (bound == null || bound == 0) {
            jdbcTemplate.update(
                    "INSERT INTO sys_user_role (id, tenant_id, user_id, role_id) VALUES (?, ?, ?, ?)",
                    idGenerator.nextId(), tenantId, adminId, roleId);
        }
        permissionCache.evictUser(adminId);
        log.info("租户[{}]应用[{}]授权完成：role={}, admin={}", tenantId, appId, roleCode, adminId);
    }

    @Transactional(rollbackFor = Exception.class)
    public void provisionTenant(Long tenantId) {
        List<Long> appIds = jdbcTemplate.queryForList(
                "SELECT app_id FROM sys_tenant_app WHERE tenant_id = ? AND status = 1",
                Long.class, tenantId);
        appIds.forEach(appId -> provisionApp(tenantId, appId));
    }

    private Long findRoleId(Long tenantId, Long appId, String roleCode) {
        List<Long> ids = jdbcTemplate.queryForList(
                "SELECT id FROM sys_role WHERE tenant_id = ? AND app_id = ? AND role_code = ? AND deleted = 0 LIMIT 1",
                Long.class, tenantId, appId, roleCode);
        return ids.isEmpty() ? null : ids.get(0);
    }

    private Long findTenantAdmin(Long tenantId) {
        List<Long> ids = jdbcTemplate.queryForList(
                "SELECT id FROM org_user WHERE tenant_id = ? AND deleted = 0 AND user_type = 1 ORDER BY id LIMIT 1",
                Long.class, tenantId);
        return ids.isEmpty() ? null : ids.get(0);
    }

    private String roleCodeOf(String appKey) {
        String key = StringUtils.hasText(appKey) ? appKey : "APP";
        return key.replaceFirst("^ronghua[-_]", "").replaceAll("[^A-Za-z0-9]", "_").toUpperCase() + "_ADMIN";
    }
}
