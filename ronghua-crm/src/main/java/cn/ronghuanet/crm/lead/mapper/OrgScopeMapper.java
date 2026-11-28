package cn.ronghuanet.crm.lead.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface OrgScopeMapper {

    Long selectUserDeptId(@Param("userId") Long userId, @Param("tenantId") Long tenantId);

    Long selectUserDeptIdByUserId(@Param("userId") Long userId);

    List<Long> selectDeptAndChildIds(@Param("tenantId") Long tenantId, @Param("deptId") Long deptId);

    List<Map<String, Object>> selectTenantUsers(@Param("tenantId") Long tenantId);
}
