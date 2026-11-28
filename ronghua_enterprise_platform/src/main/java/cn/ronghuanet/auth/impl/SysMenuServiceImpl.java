package cn.ronghuanet.auth.impl;

import cn.ronghuanet.auth.domain.SysMenu;
import cn.ronghuanet.auth.mapper.SysMenuMapper;
import cn.ronghuanet.auth.query.SysMenuQuery;
import cn.ronghuanet.auth.security.PermissionCache;
import cn.ronghuanet.auth.service.SysMenuService;
import cn.ronghuanet.basic.base.BaseServiceImpl;
import cn.ronghuanet.basic.util.SnowflakeIdGenerator;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SysMenuServiceImpl
        extends BaseServiceImpl<SysMenu, SysMenuQuery, SysMenu, SysMenuMapper>
        implements SysMenuService {

    private final PermissionCache permissionCache;

    public SysMenuServiceImpl(SysMenuMapper mapper,
                              PermissionCache permissionCache,
                              SnowflakeIdGenerator idGenerator) {
        super(mapper, idGenerator, SysMenuQuery::new);
        this.permissionCache = permissionCache;
    }

    @Override
    protected void afterInsert(SysMenu entity) {
        permissionCache.evictAll();
    }

    @Override
    protected void afterUpdate(SysMenu entity) {
        permissionCache.evictAll();
    }

    @Override
    protected void afterDeleteById(Long id) {
        permissionCache.evictAll();
    }

    @Override
    protected void beforeDeleteBatch(List<Long> ids) {
        permissionCache.evictAll();
    }

    @Override
    protected String entityName() {
        return "菜单";
    }

    @Override
    public List<SysMenu> list(SysMenuQuery query) {
        return mapper.selectList(query == null ? new SysMenuQuery() : query);
    }

    @Override
    protected void applyInsertDefaults(SysMenu entity) {
        super.applyInsertDefaults(entity);
        if (entity.getParentId() == null) {
            entity.setParentId(0L);
        }
        if (entity.getMenuType() == null) {
            entity.setMenuType(1);
        }
        if (entity.getSort() == null) {
            entity.setSort(0);
        }
        if (entity.getVisible() == null) {
            entity.setVisible(1);
        }
        if (entity.getStatus() == null) {
            entity.setStatus(1);
        }
    }
}
