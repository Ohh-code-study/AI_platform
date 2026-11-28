package cn.ronghuanet.auth.mapper;

import cn.ronghuanet.auth.domain.SysMenu;
import cn.ronghuanet.auth.query.SysMenuQuery;
import cn.ronghuanet.basic.base.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface SysMenuMapper extends BaseMapper<SysMenu, SysMenuQuery, SysMenu> {

    List<SysMenu> selectList(SysMenuQuery query);
}
