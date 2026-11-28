package cn.ronghuanet.auth.service;

import cn.ronghuanet.auth.domain.SysMenu;
import cn.ronghuanet.auth.query.SysMenuQuery;
import cn.ronghuanet.basic.base.BaseService;

import java.util.List;

public interface SysMenuService extends BaseService<SysMenu, SysMenuQuery, SysMenu> {

    List<SysMenu> list(SysMenuQuery query);
}
