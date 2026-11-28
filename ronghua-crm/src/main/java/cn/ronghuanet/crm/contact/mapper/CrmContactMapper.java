package cn.ronghuanet.crm.contact.mapper;

import cn.ronghuanet.crm.contact.domain.CrmContact;
import cn.ronghuanet.crm.contact.query.CrmContactQuery;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CrmContactMapper {

    List<CrmContact> selectPage(@Param("q") CrmContactQuery query, @Param("tenantId") Long tenantId);

    long count(@Param("q") CrmContactQuery query, @Param("tenantId") Long tenantId);

    CrmContact selectById(@Param("id") Long id, @Param("tenantId") Long tenantId);

    int insert(CrmContact contact);

    int update(CrmContact contact);

    int clearPrimary(@Param("tenantId") Long tenantId, @Param("customerId") Long customerId,
                     @Param("excludeId") Long excludeId);

    int deleteById(@Param("id") Long id, @Param("tenantId") Long tenantId);
}
