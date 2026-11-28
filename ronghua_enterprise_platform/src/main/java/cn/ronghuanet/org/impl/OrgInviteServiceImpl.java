package cn.ronghuanet.org.impl;

import cn.ronghuanet.basic.base.BaseServiceImpl;
import cn.ronghuanet.basic.util.SnowflakeIdGenerator;
import cn.ronghuanet.org.domain.OrgInvite;
import cn.ronghuanet.org.mapper.OrgInviteMapper;
import cn.ronghuanet.org.query.OrgInviteQuery;
import cn.ronghuanet.org.service.OrgInviteService;
import org.springframework.stereotype.Service;

@Service
public class OrgInviteServiceImpl
        extends BaseServiceImpl<OrgInvite, OrgInviteQuery, OrgInvite, OrgInviteMapper>
        implements OrgInviteService {

    public OrgInviteServiceImpl(OrgInviteMapper mapper, SnowflakeIdGenerator idGenerator) {
        super(mapper, idGenerator, OrgInviteQuery::new);
    }

    @Override
    protected String entityName() {
        return "邀请";
    }

    @Override
    protected void applyInsertDefaults(OrgInvite entity) {
        super.applyInsertDefaults(entity);
        if (entity.getInviteType() == null) {
            entity.setInviteType(1);
        }
    }
}
