package cn.ronghuanet.auth.service;

import cn.ronghuanet.auth.domain.SysRoleMenu;
import cn.ronghuanet.auth.domain.SysRoleMenuVO;
import cn.ronghuanet.auth.query.SysRoleMenuQuery;
import cn.ronghuanet.basic.PageResult;

import java.util.List;

public interface SysRoleMenuService {

    PageResult<SysRoleMenuVO> page(SysRoleMenuQuery query);

    SysRoleMenuVO getByKey(Long roleId, Long menuId);

    void insert(SysRoleMenu entity);

    /**
     * 复合主键表没有独立可更新的字段，PUT 语义定义为“幂等绑定”。
     */
    void update(SysRoleMenu entity);

    void deleteByKey(Long roleId, Long menuId);

    void insertBatch(List<SysRoleMenu> list);

    void deleteBatch(List<SysRoleMenu> list);
}
