package cn.ronghuanet.auth.impl;

import cn.ronghuanet.auth.service.SysRolePermissionService;
import cn.ronghuanet.auth.domain.SysRolePermission;
import cn.ronghuanet.auth.domain.SysRolePermissionVO;
import cn.ronghuanet.auth.mapper.SysRolePermissionMapper;
import cn.ronghuanet.auth.query.SysRolePermissionQuery;
import cn.ronghuanet.basic.BusinessException;
import cn.ronghuanet.basic.PageResult;
import cn.ronghuanet.basic.R;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SysRolePermissionServiceImpl implements SysRolePermissionService {

    private final SysRolePermissionMapper sysRolePermissionMapper;
    private final cn.ronghuanet.auth.security.PermissionCache permissionCache;

    @Override
    public PageResult<SysRolePermissionVO> page(SysRolePermissionQuery query) {
        SysRolePermissionQuery condition = query == null ? new SysRolePermissionQuery() : query;
        condition.normalize();
        long total = sysRolePermissionMapper.count(condition);
        if (total == 0) {
            return PageResult.of(List.of(), 0);
        }
        return PageResult.of(sysRolePermissionMapper.selectPage(condition), total);
    }

    @Override
    public SysRolePermissionVO getByKey(Long roleId, Long permissionId) {
        SysRolePermissionVO vo = sysRolePermissionMapper.selectByKey(roleId, permissionId);
        if (vo == null) {
            throw new BusinessException(R.NOT_FOUND_CODE, "角色权限关联不存在");
        }
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void insert(SysRolePermission entity) {
        checkKeys(entity);
        if (sysRolePermissionMapper.selectByKey(entity.getRoleId(), entity.getPermissionId()) != null) {
            throw new BusinessException("该角色已绑定该权限");
        }
        sysRolePermissionMapper.insert(entity);
        permissionCache.evictAll();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(SysRolePermission entity) {
        checkKeys(entity);
        sysRolePermissionMapper.update(entity);
        permissionCache.evictAll();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteByKey(Long roleId, Long permissionId) {
        int rows = sysRolePermissionMapper.deleteByKey(roleId, permissionId);
        if (rows == 0) {
            throw new BusinessException(R.NOT_FOUND_CODE, "角色权限关联不存在");
        }
        permissionCache.evictAll();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void insertBatch(List<SysRolePermission> list) {
        if (list == null || list.isEmpty()) {
            return;
        }
        sysRolePermissionMapper.insertBatch(list);
        permissionCache.evictAll();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteBatch(List<SysRolePermission> list) {
        if (list == null || list.isEmpty()) {
            return;
        }
        sysRolePermissionMapper.deleteBatch(list);
        permissionCache.evictAll();
    }

    private void checkKeys(SysRolePermission entity) {
        if (entity == null || entity.getRoleId() == null || entity.getPermissionId() == null) {
            throw new BusinessException("roleId 和 permissionId 不能为空");
        }
    }
}
