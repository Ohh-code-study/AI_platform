package cn.ronghuanet.org.mapper;

import cn.ronghuanet.basic.base.BaseMapper;
import cn.ronghuanet.org.domain.OrgCustomer;
import cn.ronghuanet.org.query.OrgCustomerQuery;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OrgCustomerMapper extends BaseMapper<OrgCustomer, OrgCustomerQuery, OrgCustomer> {
}
