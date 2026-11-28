package cn.ronghuanet.auth.impl;

import cn.ronghuanet.auth.service.SysRoleMenuService;
import cn.ronghuanet.auth.domain.SysRoleMenu;
import cn.ronghuanet.auth.domain.SysRoleMenuVO;
import cn.ronghuanet.auth.mapper.SysRoleMenuMapper;
import cn.ronghuanet.auth.query.SysRoleMenuQuery;
import cn.ronghuanet.basic.BusinessException;
import cn.ronghuanet.basic.PageResult;
import cn.ronghuanet.basic.R;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SysRoleMenuServiceImpl implements SysRoleMenuService {

    private final SysRoleMenuMapper sysRoleMenuMapper;
    private final cn.ronghuanet.auth.security.PermissionCache permissionCache;

    @Override
    public PageResult<SysRoleMenuVO> page(SysRoleMenuQuery query) {
        SysRoleMenuQuery condition = query == null ? new SysRoleMenuQuery() : query;
        condition.normalize();
        long total = sysRoleMenuMapper.count(condition);
        if (total == 0) {
            return PageResult.of(List.of(), 0);
        }
        return PageResult.of(sysRoleMenuMapper.selectPage(condition), total);
    }

    @Override
    public SysRoleMenuVO getByKey(Long roleId, Long menuId) {
        SysRoleMenuVO vo = sysRoleMenuMapper.selectByKey(roleId, menuId);
        if (vo == null) {
            throw new BusinessException(R.NOT_FOUND_CODE, "角色菜单关联不存在");
        }
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void insert(SysRoleMenu entity) {
        checkKeys(entity);
        if (sysRoleMenuMapper.selectByKey(entity.getRoleId(), entity.getMenuId()) != null) {
            throw new BusinessException("该角色已绑定该菜单");
        }
        sysRoleMenuMapper.insert(entity);
        permissionCache.evictAll();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(SysRoleMenu entity) {
        checkKeys(entity);
        sysRoleMenuMapper.update(entity);
        permissionCache.evictAll();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteByKey(Long roleId, Long menuId) {
        int rows = sysRoleMenuMapper.deleteByKey(roleId, menuId);
        if (rows == 0) {
            throw new BusinessException(R.NOT_FOUND_CODE, "角色菜单关联不存在");
        }
        permissionCache.evictAll();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void insertBatch(List<SysRoleMenu> list) {
        if (list == null || list.isEmpty()) {
            return;
        }
        sysRoleMenuMapper.insertBatch(list);
        permissionCache.evictAll();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteBatch(List<SysRoleMenu> list) {
        if (list == null || list.isEmpty()) {
            return;
        }
        sysRoleMenuMapper.deleteBatch(list);
        permissionCache.evictAll();
    }

    private void checkKeys(SysRoleMenu entity) {
        if (entity == null || entity.getRoleId() == null || entity.getMenuId() == null) {
            throw new BusinessException("roleId 和 menuId 不能为空");
        }
    }
}
