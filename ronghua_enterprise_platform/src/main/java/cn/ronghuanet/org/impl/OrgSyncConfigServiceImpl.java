package cn.ronghuanet.org.impl;

import cn.ronghuanet.basic.base.BaseServiceImpl;
import cn.ronghuanet.basic.util.SnowflakeIdGenerator;
import cn.ronghuanet.org.domain.OrgSyncConfig;
import cn.ronghuanet.org.mapper.OrgSyncConfigMapper;
import cn.ronghuanet.org.query.OrgSyncConfigQuery;
import cn.ronghuanet.org.service.OrgSyncConfigService;
import org.springframework.stereotype.Service;

@Service
public class OrgSyncConfigServiceImpl
        extends BaseServiceImpl<OrgSyncConfig, OrgSyncConfigQuery, OrgSyncConfig, OrgSyncConfigMapper>
        implements OrgSyncConfigService {

    public OrgSyncConfigServiceImpl(OrgSyncConfigMapper mapper, SnowflakeIdGenerator idGenerator) {
        super(mapper, idGenerator, OrgSyncConfigQuery::new);
    }

    @Override
    protected String entityName() {
        return "同步配置";
    }

    @Override
    protected void applyInsertDefaults(OrgSyncConfig entity) {
        super.applyInsertDefaults(entity);
        if (entity.getStatus() == null) {
            entity.setStatus(1);
        }
    }
}
