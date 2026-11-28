package cn.ronghuanet.crm.auth.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface SysRoleMenuMapper {

    List<Long> selectMenuIdsByRoleId(@Param("roleId") Long roleId);
}
