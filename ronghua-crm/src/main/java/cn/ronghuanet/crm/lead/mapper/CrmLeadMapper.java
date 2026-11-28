package cn.ronghuanet.crm.lead.mapper;

import cn.ronghuanet.crm.lead.domain.CrmLead;
import cn.ronghuanet.crm.lead.query.CrmLeadQuery;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface CrmLeadMapper {

    List<CrmLead> selectPage(@Param("q") CrmLeadQuery query,
                             @Param("tenantId") Long tenantId,
                             @Param("userId") Long userId,
                             @Param("dataScope") int dataScope,
                             @Param("deptId") Long deptId,
                             @Param("deptIds") List<Long> deptIds);

    long count(@Param("q") CrmLeadQuery query,
               @Param("tenantId") Long tenantId,
               @Param("userId") Long userId,
               @Param("dataScope") int dataScope,
               @Param("deptId") Long deptId,
               @Param("deptIds") List<Long> deptIds);

    CrmLead selectById(@Param("id") Long id, @Param("tenantId") Long tenantId);

    int insert(CrmLead lead);

    int update(CrmLead lead);

    int deleteById(@Param("id") Long id, @Param("tenantId") Long tenantId);

    int assign(@Param("id") Long id, @Param("tenantId") Long tenantId,
               @Param("ownerId") Long ownerId, @Param("deptId") Long deptId,
               @Param("operatorId") Long operatorId);

    int toPool(@Param("id") Long id, @Param("tenantId") Long tenantId,
               @Param("operatorId") Long operatorId);

    int convert(@Param("id") Long id, @Param("tenantId") Long tenantId,
                @Param("customerId") Long customerId, @Param("opportunityId") Long opportunityId,
                @Param("operatorId") Long operatorId);

    int claim(@Param("id") Long id, @Param("tenantId") Long tenantId,
              @Param("ownerId") Long ownerId, @Param("deptId") Long deptId,
              @Param("protectUntil") LocalDateTime protectUntil);
}
