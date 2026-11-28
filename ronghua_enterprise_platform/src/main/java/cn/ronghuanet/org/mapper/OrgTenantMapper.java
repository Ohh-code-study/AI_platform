package cn.ronghuanet.org.mapper;

import cn.ronghuanet.basic.base.BaseMapper;
import cn.ronghuanet.org.domain.OrgTenant;
import cn.ronghuanet.org.query.OrgTenantQuery;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface OrgTenantMapper extends BaseMapper<OrgTenant, OrgTenantQuery, OrgTenant> {

    OrgTenant selectByTenantCode(@Param("tenantCode") String tenantCode);
}
