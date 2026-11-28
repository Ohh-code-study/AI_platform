package cn.ronghuanet.auth.security;

import cn.ronghuanet.auth.domain.SysMenu;
import cn.ronghuanet.auth.domain.SysPermission;
import cn.ronghuanet.auth.mapper.SysMenuMapper;
import cn.ronghuanet.auth.mapper.SysPermissionMapper;
import cn.ronghuanet.auth.mapper.SysRoleMenuMapper;
import cn.ronghuanet.auth.mapper.SysRolePermissionMapper;
import cn.ronghuanet.auth.mapper.SysUserRoleMapper;
import cn.ronghuanet.auth.query.SysMenuQuery;
import cn.ronghuanet.auth.query.SysPermissionQuery;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * 权限查询：用户 → 角色 → 菜单/权限码。
 *
 * <p>菜单树和权限码不进 JWT，登录后按 userId + appId 拉取；权限码走 Redis 缓存。</p>
 */
@Service
@RequiredArgsConstructor
public class PermissionService {

    private final SysUserRoleMapper sysUserRoleMapper;
    private final SysRoleMenuMapper sysRoleMenuMapper;
    private final SysRolePermissionMapper sysRolePermissionMapper;
    private final SysMenuMapper sysMenuMapper;
    private final SysPermissionMapper sysPermissionMapper;
    private final PermissionCache permissionCache;

    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    /**
     * 当前用户在指定应用下可见的菜单（平铺列表，含按钮节点），前端自行建树。
     */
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
        List<SysMenu> menus = sysMenuMapper.selectList(query);
        return menus.stream()
                .filter(menu -> menuIds.contains(menu.getId()))
                .toList();
    }

    /**
     * 当前用户在指定应用下的权限码（角色权限 + 菜单按钮节点）。
     */
    public List<String> getUserPermissionCodes(Long userId, Long appId) {
        if (userId == null || appId == null) {
            return List.of();
        }
        List<String> cached = permissionCache.get(userId, appId);
        if (cached != null) {
            return cached;
        }

        Set<String> codes = new LinkedHashSet<>();
        Set<Long> permissionIds = rolePermissionIds(userId);
        if (!permissionIds.isEmpty()) {
            SysPermissionQuery query = new SysPermissionQuery();
            query.setAppId(appId);
            query.setStatus(1);
            sysPermissionMapper.selectList(query).stream()
                    .filter(permission -> permissionIds.contains(permission.getId()))
                    .map(SysPermission::getPermCode)
                    .filter(StringUtils::hasText)
                    .forEach(codes::add);
        }

        // 按钮节点的 perm_code 也作为前端 v-perm 的权限码
        getUserMenus(userId, appId).stream()
                .filter(menu -> Integer.valueOf(2).equals(menu.getMenuType()))
                .map(SysMenu::getPermCode)
                .filter(StringUtils::hasText)
                .forEach(codes::add);

        List<String> result = new ArrayList<>(codes);
        permissionCache.put(userId, appId, result);
        return result;
    }

    public boolean hasPermission(Long userId, Long appId, String permCode) {
        if (!StringUtils.hasText(permCode)) {
            return true;
        }
        return getUserPermissionCodes(userId, appId).contains(permCode);
    }

    /**
     * 按 sys_permission 的 api_path/http_method 匹配接口权限（可选，默认关闭）。
     */
    public boolean matchApiPermission(Long userId, Long appId, String httpMethod, String apiPath) {
        if (userId == null || appId == null || !StringUtils.hasText(apiPath)) {
            return false;
        }
        List<String> codes = getUserPermissionCodes(userId, appId);
        if (codes.isEmpty()) {
            return false;
        }
        String requestPath = normalizePattern(apiPath);
        SysPermissionQuery query = new SysPermissionQuery();
        query.setAppId(appId);
        query.setStatus(1);
        for (SysPermission permission : sysPermissionMapper.selectList(query)) {
            if (!codes.contains(permission.getPermCode())) {
                continue;
            }
            if (StringUtils.hasText(permission.getHttpMethod())
                    && !permission.getHttpMethod().equalsIgnoreCase(httpMethod)) {
                continue;
            }
            if (!StringUtils.hasText(permission.getApiPath())) {
                continue;
            }
            if (pathMatcher.match(normalizePattern(permission.getApiPath()), requestPath)) {
                return true;
            }
        }
        return false;
    }

    private Set<Long> roleMenuIds(Long userId) {
        Set<Long> menuIds = new HashSet<>();
        for (Long roleId : safeRoles(userId)) {
            List<Long> ids = sysRoleMenuMapper.selectMenuIdsByRoleId(roleId);
            if (ids != null) {
                menuIds.addAll(ids);
            }
        }
        return menuIds;
    }

    private Set<Long> rolePermissionIds(Long userId) {
        Set<Long> permissionIds = new HashSet<>();
        for (Long roleId : safeRoles(userId)) {
            List<Long> ids = sysRolePermissionMapper.selectPermissionIdsByRoleId(roleId);
            if (ids != null) {
                permissionIds.addAll(ids);
            }
        }
        return permissionIds;
    }

    private List<Long> safeRoles(Long userId) {
        List<Long> roleIds = sysUserRoleMapper.selectRoleIdsByUserId(userId);
        return roleIds == null ? List.of() : roleIds;
    }

    private String normalizePattern(String path) {
        return path.replaceAll("\\{[^/]+}", "*");
    }
}
