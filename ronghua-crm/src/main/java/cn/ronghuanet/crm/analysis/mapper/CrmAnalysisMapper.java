package cn.ronghuanet.crm.analysis.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Map;

@Mapper
public interface CrmAnalysisMapper {

    Map<String, Object> leadStats(@Param("tenantId") Long tenantId);

    Map<String, Object> opportunityStats(@Param("tenantId") Long tenantId);

    Map<String, Object> contractStats(@Param("tenantId") Long tenantId);

    Map<String, Object> orderStats(@Param("tenantId") Long tenantId);

    Map<String, Object> paymentStats(@Param("tenantId") Long tenantId);

    Map<String, Object> overdueStats(@Param("tenantId") Long tenantId);
}
