package cn.ronghuanet.auth.impl;

import cn.ronghuanet.auth.domain.SysRole;
import cn.ronghuanet.auth.domain.SysRoleMenu;
import cn.ronghuanet.auth.domain.SysRolePermission;
import cn.ronghuanet.auth.mapper.SysRoleMapper;
import cn.ronghuanet.auth.mapper.SysRoleMenuMapper;
import cn.ronghuanet.auth.mapper.SysRolePermissionMapper;
import cn.ronghuanet.auth.query.SysRoleQuery;
import cn.ronghuanet.auth.service.SysRoleService;
import cn.ronghuanet.auth.security.PermissionCache;
import cn.ronghuanet.basic.base.BaseServiceImpl;
import cn.ronghuanet.basic.util.SnowflakeIdGenerator;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Service
public class SysRoleServiceImpl
        extends BaseServiceImpl<SysRole, SysRoleQuery, SysRole, SysRoleMapper>
        implements SysRoleService {

    private final SysRoleMenuMapper sysRoleMenuMapper;
    private final SysRolePermissionMapper sysRolePermissionMapper;
    private final PermissionCache permissionCache;

    public SysRoleServiceImpl(SysRoleMapper mapper,
                              SysRoleMenuMapper sysRoleMenuMapper,
                              SysRolePermissionMapper sysRolePermissionMapper,
                              PermissionCache permissionCache,
                              SnowflakeIdGenerator idGenerator) {
        super(mapper, idGenerator, SysRoleQuery::new);
        this.sysRoleMenuMapper = sysRoleMenuMapper;
        this.sysRolePermissionMapper = sysRolePermissionMapper;
        this.permissionCache = permissionCache;
    }

    @Override
    protected String entityName() {
        return "角色";
    }

    @Override
    public List<SysRole> list(SysRoleQuery query) {
        return mapper.selectList(query == null ? new SysRoleQuery() : query);
    }

    @Override
    protected void applyInsertDefaults(SysRole entity) {
        super.applyInsertDefaults(entity);
        if (entity.getAppId() == null) {
            entity.setAppId(0L);
        }
        if (entity.getRoleType() == null) {
            entity.setRoleType(2);
        }
        if (entity.getDataScope() == null) {
            entity.setDataScope(4);
        }
        if (entity.getSort() == null) {
            entity.setSort(0);
        }
        if (entity.getStatus() == null) {
            entity.setStatus(1);
        }
    }

    @Override
    protected void afterGet(SysRole view) {
        view.setMenuIds(sysRoleMenuMapper.selectMenuIdsByRoleId(view.getId()));
        view.setPermissionIds(sysRolePermissionMapper.selectPermissionIdsByRoleId(view.getId()));
    }

    @Override
    protected void afterInsert(SysRole entity) {
        saveRelations(entity);
        permissionCache.evictAll();
    }

    @Override
    protected void afterUpdate(SysRole entity) {
        saveRelations(entity);
        permissionCache.evictAll();
    }

    @Override
    protected void afterDeleteById(Long id) {
        sysRoleMenuMapper.deleteByRoleId(id);
        sysRolePermissionMapper.deleteByRoleId(id);
        permissionCache.evictAll();
    }

    @Override
    protected void beforeDeleteBatch(List<Long> ids) {
        for (Long id : ids) {
            sysRoleMenuMapper.deleteByRoleId(id);
            sysRolePermissionMapper.deleteByRoleId(id);
        }
        permissionCache.evictAll();
    }

    /**
     * 前端角色表单会携带 menuIds / permissionIds：
     * 字段为 null 表示本次不改授权；空数组表示清空授权。
     */
    private void saveRelations(SysRole entity) {
        Long roleId = entity.getId();

        if (entity.getMenuIds() != null) {
            sysRoleMenuMapper.deleteByRoleId(roleId);
            List<SysRoleMenu> menus = entity.getMenuIds().stream()
                    .filter(Objects::nonNull)
                    .distinct()
                    .map(menuId -> {
                        SysRoleMenu relation = new SysRoleMenu();
                        relation.setRoleId(roleId);
                        relation.setMenuId(menuId);
                        return relation;
                    })
                    .toList();
            if (!menus.isEmpty()) {
                sysRoleMenuMapper.insertBatch(menus);
            }
        }

        if (entity.getPermissionIds() != null) {
            sysRolePermissionMapper.deleteByRoleId(roleId);
            List<SysRolePermission> permissions = entity.getPermissionIds().stream()
                    .filter(Objects::nonNull)
                    .distinct()
                    .map(permissionId -> {
                        SysRolePermission relation = new SysRolePermission();
                        relation.setRoleId(roleId);
                        relation.setPermissionId(permissionId);
                        return relation;
                    })
                    .toList();
            if (!permissions.isEmpty()) {
                sysRolePermissionMapper.insertBatch(permissions);
            }
        }
    }
}
