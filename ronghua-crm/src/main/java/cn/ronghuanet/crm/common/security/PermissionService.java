package cn.ronghuanet.crm.common.security;

import cn.ronghuanet.crm.auth.domain.SysMenu;
import cn.ronghuanet.crm.auth.domain.SysPermission;
import cn.ronghuanet.crm.auth.domain.SysRole;
import cn.ronghuanet.crm.auth.mapper.SysMenuMapper;
import cn.ronghuanet.crm.auth.mapper.SysPermissionMapper;
import cn.ronghuanet.crm.auth.mapper.SysRoleMapper;
import cn.ronghuanet.crm.auth.mapper.SysRoleMenuMapper;
import cn.ronghuanet.crm.auth.mapper.SysRolePermissionMapper;
import cn.ronghuanet.crm.auth.mapper.SysUserRoleMapper;
import cn.ronghuanet.crm.auth.query.SysMenuQuery;
import cn.ronghuanet.crm.auth.query.SysPermissionQuery;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * CRM 侧只读平台 RBAC：用户 -> 角色 -> 菜单/权限/数据范围。
 */
@Service
@RequiredArgsConstructor
public class PermissionService {

    private final SysUserRoleMapper sysUserRoleMapper;
    private final SysRoleMenuMapper sysRoleMenuMapper;
    private final SysRolePermissionMapper sysRolePermissionMapper;
    private final SysMenuMapper sysMenuMapper;
    private final SysPermissionMapper sysPermissionMapper;
    private final SysRoleMapper sysRoleMapper;
    private final PermissionCache permissionCache;

    public List<SysMenu> getUserMenus(Long userId, Long appId) {
        if (userId == null || appId == null) {
            return List.of();
        }
        Set<Long> menuIds = roleMenuIds(userId);
        if (menuIds.isEmpty()) {
            return List.of();
        }
        SysMenuQuery query = new SysMenuQuery();
        query.setAppId(appId);
        query.setStatus(1);
        return sysMenuMapper.selectList(query).stream()
                .filter(menu -> menuIds.contains(menu.getId()))
                .toList();
    }

    public List<String> getUserPermissionCodes(Long userId, Long appId) {
        if (userId == null || appId == null) {
            return List.of();
        }
        List<String> cached = permissionCache.get(userId, appId);
        if (cached != null) {
            return cached;
        }

        Set<String> codes = new LinkedHashSet<>();
        List<Long> roleIds = roleIds(userId);
        if (!roleIds.isEmpty()) {
            SysPermissionQuery query = new SysPermissionQuery();
            query.setAppId(appId);
            query.setStatus(1);
            List<SysPermission> permissions = sysPermissionMapper.selectList(query);
            for (Long roleId : roleIds) {
                List<Long> ids = sysRolePermissionMapper.selectPermissionIdsByRoleId(roleId);
                if (ids == null || ids.isEmpty()) {
                    continue;
                }
                permissions.stream()
                        .filter(permission -> ids.contains(permission.getId()))
                        .map(SysPermission::getPermCode)
                        .filter(code -> code != null && !code.isBlank())
                        .forEach(codes::add);
            }
        }

        getUserMenus(userId, appId).stream()
                .filter(menu -> Integer.valueOf(2).equals(menu.getMenuType()))
                .map(SysMenu::getPermCode)
                .filter(code -> code != null && !code.isBlank())
                .forEach(codes::add);

        List<String> result = new ArrayList<>(codes);
        permissionCache.put(userId, appId, result);
        return result;
    }

    public boolean hasPermission(Long userId, Long appId, String permCode) {
        if (permCode == null || permCode.isBlank()) {
            return true;
        }
        return getUserPermissionCodes(userId, appId).contains(permCode);
    }

    /**
     * 1 全部 > 3 本部门及以下 > 2 本部门 > 4 仅本人。
     */
    public int getDataScope(Long userId, Long appId) {
        List<Long> roleIds = roleIds(userId);
        if (roleIds.isEmpty()) {
            return 4;
        }
        List<SysRole> roles = sysRoleMapper.selectByIds(roleIds);
        if (roles == null || roles.isEmpty()) {
            return 4;
        }
        Set<Integer> scopes = new HashSet<>();
        for (SysRole role : roles) {
            if (role.getDataScope() != null) {
                scopes.add(role.getDataScope());
            }
        }
        if (scopes.contains(1)) {
            return 1;
        }
        if (scopes.contains(3)) {
            return 3;
        }
        if (scopes.contains(2)) {
            return 2;
        }
        return 4;
    }

    private Set<Long> roleMenuIds(Long userId) {
        Set<Long> menuIds = new HashSet<>();
        for (Long roleId : roleIds(userId)) {
            List<Long> ids = sysRoleMenuMapper.selectMenuIdsByRoleId(roleId);
            if (ids != null) {
                menuIds.addAll(ids);
            }
        }
        return menuIds;
    }

    private List<Long> roleIds(Long userId) {
        List<Long> roleIds = sysUserRoleMapper.selectRoleIdsByUserId(userId);
        return roleIds == null ? List.of() : roleIds.stream().filter(Objects::nonNull).toList();
    }
}
