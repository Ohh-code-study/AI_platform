package cn.ronghuanet.crm.followup.mapper;

import cn.ronghuanet.crm.followup.domain.CrmFollowUp;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CrmFollowUpMapper {

    List<CrmFollowUp> selectByObject(@Param("tenantId") Long tenantId,
                                     @Param("objectType") String objectType,
                                     @Param("objectId") Long objectId);

    int insert(CrmFollowUp followUp);
}
