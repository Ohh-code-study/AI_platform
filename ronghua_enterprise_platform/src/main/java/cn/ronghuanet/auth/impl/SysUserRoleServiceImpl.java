package cn.ronghuanet.auth.impl;

import cn.ronghuanet.auth.domain.SysUserRole;
import cn.ronghuanet.auth.domain.SysUserRoleVO;
import cn.ronghuanet.auth.mapper.SysUserRoleMapper;
import cn.ronghuanet.auth.query.SysUserRoleQuery;
import cn.ronghuanet.auth.security.PermissionCache;
import cn.ronghuanet.auth.service.SysUserRoleService;
import cn.ronghuanet.basic.BusinessException;
import cn.ronghuanet.basic.base.BaseServiceImpl;
import cn.ronghuanet.basic.util.SnowflakeIdGenerator;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SysUserRoleServiceImpl
        extends BaseServiceImpl<SysUserRole, SysUserRoleQuery, SysUserRoleVO, SysUserRoleMapper>
        implements SysUserRoleService {

    private final PermissionCache permissionCache;

    public SysUserRoleServiceImpl(SysUserRoleMapper mapper,
                                  PermissionCache permissionCache,
                                  SnowflakeIdGenerator idGenerator) {
        super(mapper, idGenerator, SysUserRoleQuery::new);
        this.permissionCache = permissionCache;
    }

    @Override
    protected String entityName() {
        return "用户角色关联";
    }

    @Override
    protected String notFoundOrDeletedMessage() {
        return "用户角色关联不存在";
    }

    @Override
    protected void applyInsertDefaults(SysUserRole entity) {
        if (entity == null || entity.getUserId() == null || entity.getRoleId() == null) {
            throw new BusinessException("userId 和 roleId 不能为空");
        }
        super.applyInsertDefaults(entity);
    }

    @Override
    protected void afterInsert(SysUserRole entity) {
        permissionCache.evictAll();
    }

    @Override
    protected void afterUpdate(SysUserRole entity) {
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
}
