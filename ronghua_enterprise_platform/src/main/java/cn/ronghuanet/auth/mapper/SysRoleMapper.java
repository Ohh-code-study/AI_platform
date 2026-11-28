package cn.ronghuanet.auth.mapper;

import cn.ronghuanet.auth.domain.SysRole;
import cn.ronghuanet.auth.query.SysRoleQuery;
import cn.ronghuanet.basic.base.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface SysRoleMapper extends BaseMapper<SysRole, SysRoleQuery, SysRole> {

    List<SysRole> selectList(SysRoleQuery query);
}
