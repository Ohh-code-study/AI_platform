package cn.ronghuanet.crm.opportunity.mapper;

import cn.ronghuanet.crm.opportunity.domain.CrmOpportunity;
import cn.ronghuanet.crm.opportunity.query.CrmOpportunityQuery;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CrmOpportunityMapper {

    List<CrmOpportunity> selectPage(@Param("q") CrmOpportunityQuery query, @Param("tenantId") Long tenantId);

    long count(@Param("q") CrmOpportunityQuery query, @Param("tenantId") Long tenantId);

    CrmOpportunity selectById(@Param("id") Long id, @Param("tenantId") Long tenantId);

    int insert(CrmOpportunity opportunity);

    int update(CrmOpportunity opportunity);

    int win(@Param("id") Long id, @Param("tenantId") Long tenantId, @Param("contractId") Long contractId);

    int deleteById(@Param("id") Long id, @Param("tenantId") Long tenantId);
}
