package cn.ronghuanet.org.impl;

import cn.ronghuanet.basic.base.BaseServiceImpl;
import cn.ronghuanet.basic.util.SnowflakeIdGenerator;
import cn.ronghuanet.org.domain.OrgCustomer;
import cn.ronghuanet.org.mapper.OrgCustomerMapper;
import cn.ronghuanet.org.query.OrgCustomerQuery;
import cn.ronghuanet.org.service.OrgCustomerService;
import org.springframework.stereotype.Service;

@Service
public class OrgCustomerServiceImpl
        extends BaseServiceImpl<OrgCustomer, OrgCustomerQuery, OrgCustomer, OrgCustomerMapper>
        implements OrgCustomerService {

    public OrgCustomerServiceImpl(OrgCustomerMapper mapper, SnowflakeIdGenerator idGenerator) {
        super(mapper, idGenerator, OrgCustomerQuery::new);
    }

    @Override
    protected String entityName() {
        return "客户";
    }

    @Override
    protected void applyInsertDefaults(OrgCustomer entity) {
        super.applyInsertDefaults(entity);
        if (entity.getMemberLevel() == null) {
            entity.setMemberLevel(0);
        }
        if (entity.getRealNameStatus() == null) {
            entity.setRealNameStatus(0);
        }
        if (entity.getCancelStatus() == null) {
            entity.setCancelStatus(0);
        }
    }
}
