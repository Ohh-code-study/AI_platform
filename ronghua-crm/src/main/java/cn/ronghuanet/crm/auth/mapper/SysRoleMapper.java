package cn.ronghuanet.crm.auth.mapper;

import cn.ronghuanet.crm.auth.domain.SysRole;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface SysRoleMapper {

    List<SysRole> selectByIds(@Param("ids") List<Long> ids);
}
