package cn.ronghuanet.auth.impl;

import cn.ronghuanet.auth.domain.SysPermission;
import cn.ronghuanet.auth.mapper.SysPermissionMapper;
import cn.ronghuanet.auth.query.SysPermissionQuery;
import cn.ronghuanet.auth.security.PermissionCache;
import cn.ronghuanet.auth.service.SysPermissionService;
import cn.ronghuanet.basic.base.BaseServiceImpl;
import cn.ronghuanet.basic.util.SnowflakeIdGenerator;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SysPermissionServiceImpl
        extends BaseServiceImpl<SysPermission, SysPermissionQuery, SysPermission, SysPermissionMapper>
        implements SysPermissionService {

    private final PermissionCache permissionCache;

    public SysPermissionServiceImpl(SysPermissionMapper mapper,
                                    PermissionCache permissionCache,
                                    SnowflakeIdGenerator idGenerator) {
        super(mapper, idGenerator, SysPermissionQuery::new);
        this.permissionCache = permissionCache;
    }

    @Override
    protected void afterInsert(SysPermission entity) {
        permissionCache.evictAll();
    }

    @Override
    protected void afterUpdate(SysPermission entity) {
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
        return "权限";
    }

    @Override
    public List<SysPermission> list(SysPermissionQuery query) {
        return mapper.selectList(query == null ? new SysPermissionQuery() : query);
    }

    @Override
    protected void applyInsertDefaults(SysPermission entity) {
        super.applyInsertDefaults(entity);
        if (entity.getAppId() == null) {
            entity.setAppId(0L);
        }
        if (entity.getResourceType() == null) {
            entity.setResourceType(1);
        }
        if (entity.getStatus() == null) {
            entity.setStatus(1);
        }
    }
}
