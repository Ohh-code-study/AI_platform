package cn.ronghuanet.auth.api.impl;

import cn.ronghuanet.auth.api.ITenantAuthApi;
import cn.ronghuanet.auth.domain.SysTenantApp;
import cn.ronghuanet.auth.domain.SysUserRole;
import cn.ronghuanet.auth.mapper.SysUserRoleMapper;
import cn.ronghuanet.auth.service.SysTenantAppService;
import cn.ronghuanet.auth.service.SysUserRoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * 租户授权 Api 本地实现：单体阶段直接调 auth 模块自己的 Service / Mapper。
 * 拆微服务后替换为远程实现，org 调用方不变。
 */
@Service
@RequiredArgsConstructor
public class TenantAuthApiImpl implements ITenantAuthApi {

    private final SysTenantAppService sysTenantAppService;
    private final SysUserRoleService sysUserRoleService;
    private final SysUserRoleMapper sysUserRoleMapper;
    private final cn.ronghuanet.auth.security.PermissionCache permissionCache;

    @Override
    public void grantApps(Long tenantId, List<Long> appIds, Long operatorId) {
        if (appIds == null || appIds.isEmpty()) {
            return;
        }
        appIds.stream()
                .filter(Objects::nonNull)
                .distinct()
                .forEach(appId -> {
                    SysTenantApp tenantApp = new SysTenantApp();
                    tenantApp.setTenantId(tenantId);
                    tenantApp.setAppId(appId);
                    tenantApp.setStatus(1);
                    tenantApp.setGrantSource("PLATFORM");
                    tenantApp.setCreateBy(operatorId == null ? 1L : operatorId);
                    sysTenantAppService.insert(tenantApp);
                });
    }

    @Override
    public void grantRoles(Long tenantId, Long userId, List<Long> roleIds) {
        if (roleIds == null || roleIds.isEmpty()) {
            return;
        }
        roleIds.stream()
                .filter(Objects::nonNull)
                .distinct()
                .forEach(roleId -> {
                    SysUserRole userRole = new SysUserRole();
                    userRole.setTenantId(tenantId);
                    userRole.setUserId(userId);
                    userRole.setRoleId(roleId);
                    sysUserRoleService.insert(userRole);
                });
    }

    @Override
    public void replaceRoles(Long tenantId, Long userId, List<Long> roleIds) {
        if (roleIds == null) {
            return;
        }
        deleteUserRoles(userId);
        grantRoles(tenantId, userId, roleIds);
        permissionCache.evictAll();
    }

    @Override
    public List<Long> listRoleIds(Long userId) {
        return sysUserRoleMapper.selectRoleIdsByUserId(userId);
    }

    @Override
    public void deleteUserRoles(Long userId) {
        sysUserRoleMapper.deleteByUserId(userId);
        permissionCache.evictAll();
    }
}
