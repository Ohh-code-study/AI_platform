package cn.ronghuanet.crm.service.mapper;

import cn.ronghuanet.crm.service.domain.CrmServiceTicket;
import cn.ronghuanet.crm.service.query.CrmServiceTicketQuery;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CrmServiceTicketMapper {

    List<CrmServiceTicket> selectPage(@Param("q") CrmServiceTicketQuery query, @Param("tenantId") Long tenantId);

    long count(@Param("q") CrmServiceTicketQuery query, @Param("tenantId") Long tenantId);

    CrmServiceTicket selectById(@Param("id") Long id, @Param("tenantId") Long tenantId);

    int insert(CrmServiceTicket ticket);

    int update(CrmServiceTicket ticket);

    int complete(@Param("id") Long id, @Param("tenantId") Long tenantId,
                 @Param("reopenOpportunityId") Long reopenOpportunityId,
                 @Param("satisfactionScore") Integer satisfactionScore);

    int deleteById(@Param("id") Long id, @Param("tenantId") Long tenantId);
}
