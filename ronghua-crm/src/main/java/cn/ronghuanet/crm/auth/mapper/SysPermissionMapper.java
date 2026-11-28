package cn.ronghuanet.crm.auth.mapper;

import cn.ronghuanet.crm.auth.domain.SysPermission;
import cn.ronghuanet.crm.auth.query.SysPermissionQuery;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface SysPermissionMapper {

    List<SysPermission> selectList(SysPermissionQuery query);
}
