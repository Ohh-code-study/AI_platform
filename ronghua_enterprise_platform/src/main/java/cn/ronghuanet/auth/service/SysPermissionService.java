package cn.ronghuanet.auth.service;

import cn.ronghuanet.auth.domain.SysPermission;
import cn.ronghuanet.auth.query.SysPermissionQuery;
import cn.ronghuanet.basic.base.BaseService;

import java.util.List;

public interface SysPermissionService
        extends BaseService<SysPermission, SysPermissionQuery, SysPermission> {

    List<SysPermission> list(SysPermissionQuery query);
}
