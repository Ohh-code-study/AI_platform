package cn.ronghuanet.crm.contract.mapper;

import cn.ronghuanet.crm.contract.domain.CrmContract;
import cn.ronghuanet.crm.contract.query.CrmContractQuery;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CrmContractMapper {

    List<CrmContract> selectPage(@Param("q") CrmContractQuery query, @Param("tenantId") Long tenantId);

    long count(@Param("q") CrmContractQuery query, @Param("tenantId") Long tenantId);

    CrmContract selectById(@Param("id") Long id, @Param("tenantId") Long tenantId);

    int insert(CrmContract contract);

    int update(CrmContract contract);

    int sign(@Param("id") Long id, @Param("tenantId") Long tenantId);

    int deleteById(@Param("id") Long id, @Param("tenantId") Long tenantId);
}
