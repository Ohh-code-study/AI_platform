package cn.ronghuanet.auth.mapper;

import cn.ronghuanet.auth.domain.SysPermission;
import cn.ronghuanet.auth.query.SysPermissionQuery;
import cn.ronghuanet.basic.base.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface SysPermissionMapper extends BaseMapper<SysPermission, SysPermissionQuery, SysPermission> {

    List<SysPermission> selectList(SysPermissionQuery query);

    /**
     * 按 app_id + perm_code 唯一键 upsert（权限扫描 / 内网登记工具）。
     */
    int upsert(SysPermission entity);
}
