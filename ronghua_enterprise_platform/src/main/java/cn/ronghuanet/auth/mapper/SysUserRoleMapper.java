package cn.ronghuanet.auth.mapper;

import cn.ronghuanet.auth.domain.SysUserRole;
import cn.ronghuanet.auth.domain.SysUserRoleVO;
import cn.ronghuanet.auth.query.SysUserRoleQuery;
import cn.ronghuanet.basic.base.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface SysUserRoleMapper
        extends BaseMapper<SysUserRole, SysUserRoleQuery, SysUserRoleVO> {

    List<Long> selectRoleIdsByUserId(@Param("userId") Long userId);

    int deleteByUserId(@Param("userId") Long userId);
}
