package cn.ronghuanet.org.impl;

import cn.ronghuanet.basic.base.BaseServiceImpl;
import cn.ronghuanet.basic.util.SnowflakeIdGenerator;
import cn.ronghuanet.org.domain.OrgUserIdentity;
import cn.ronghuanet.org.mapper.OrgUserIdentityMapper;
import cn.ronghuanet.org.query.OrgUserIdentityQuery;
import cn.ronghuanet.org.service.OrgUserIdentityService;
import org.springframework.stereotype.Service;

@Service
public class OrgUserIdentityServiceImpl
        extends BaseServiceImpl<OrgUserIdentity, OrgUserIdentityQuery, OrgUserIdentity, OrgUserIdentityMapper>
        implements OrgUserIdentityService {

    public OrgUserIdentityServiceImpl(OrgUserIdentityMapper mapper, SnowflakeIdGenerator idGenerator) {
        super(mapper, idGenerator, OrgUserIdentityQuery::new);
    }

    @Override
    protected String entityName() {
        return "用户身份";
    }
}
