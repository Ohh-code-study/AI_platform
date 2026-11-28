package cn.ronghuanet.auth.service;

import cn.ronghuanet.auth.domain.SysRole;
import cn.ronghuanet.auth.query.SysRoleQuery;
import cn.ronghuanet.basic.base.BaseService;

import java.util.List;

public interface SysRoleService extends BaseService<SysRole, SysRoleQuery, SysRole> {

    List<SysRole> list(SysRoleQuery query);
}
