package cn.ronghuanet.crm.auth.mapper;

import cn.ronghuanet.crm.auth.domain.SysMenu;
import cn.ronghuanet.crm.auth.query.SysMenuQuery;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface SysMenuMapper {

    List<SysMenu> selectList(SysMenuQuery query);
}
