package cn.ronghuanet.auth.service;

import cn.ronghuanet.auth.domain.SysRolePermission;
import cn.ronghuanet.auth.domain.SysRolePermissionVO;
import cn.ronghuanet.auth.query.SysRolePermissionQuery;
import cn.ronghuanet.basic.PageResult;

import java.util.List;

public interface SysRolePermissionService {

    PageResult<SysRolePermissionVO> page(SysRolePermissionQuery query);

    SysRolePermissionVO getByKey(Long roleId, Long permissionId);

    void insert(SysRolePermission entity);

    /**
     * 复合主键表没有独立可更新的字段，PUT 语义定义为“幂等绑定”。
     */
    void update(SysRolePermission entity);

    void deleteByKey(Long roleId, Long permissionId);

    void insertBatch(List<SysRolePermission> list);

    void deleteBatch(List<SysRolePermission> list);
}
