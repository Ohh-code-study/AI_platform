package cn.ronghuanet.crm.activity.mapper;

import cn.ronghuanet.crm.activity.domain.CrmMarketingActivity;
import cn.ronghuanet.crm.activity.query.CrmActivityQuery;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

@Mapper
public interface CrmActivityMapper {

    List<CrmMarketingActivity> selectPage(@Param("q") CrmActivityQuery query, @Param("tenantId") Long tenantId);

    long count(@Param("q") CrmActivityQuery query, @Param("tenantId") Long tenantId);

    CrmMarketingActivity selectById(@Param("id") Long id, @Param("tenantId") Long tenantId);

    int insert(CrmMarketingActivity activity);

    int update(CrmMarketingActivity activity);

    int deleteById(@Param("id") Long id, @Param("tenantId") Long tenantId);

    Map<String, Object> stats(@Param("tenantId") Long tenantId, @Param("activityId") Long activityId);
}
