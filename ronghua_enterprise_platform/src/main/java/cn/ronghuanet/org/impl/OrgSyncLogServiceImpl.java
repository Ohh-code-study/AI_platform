package cn.ronghuanet.org.impl;

import cn.ronghuanet.basic.base.BaseServiceImpl;
import cn.ronghuanet.basic.util.SnowflakeIdGenerator;
import cn.ronghuanet.org.domain.OrgSyncLog;
import cn.ronghuanet.org.mapper.OrgSyncLogMapper;
import cn.ronghuanet.org.query.OrgSyncLogQuery;
import cn.ronghuanet.org.service.OrgSyncLogService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class OrgSyncLogServiceImpl
        extends BaseServiceImpl<OrgSyncLog, OrgSyncLogQuery, OrgSyncLog, OrgSyncLogMapper>
        implements OrgSyncLogService {

    public OrgSyncLogServiceImpl(OrgSyncLogMapper mapper, SnowflakeIdGenerator idGenerator) {
        super(mapper, idGenerator, OrgSyncLogQuery::new);
    }

    /** 主键自增，不使用雪花 ID。 */
    @Override
    protected boolean useSnowflakeId() {
        return false;
    }

    @Override
    protected String entityName() {
        return "同步日志";
    }

    @Override
    protected void applyInsertDefaults(OrgSyncLog entity) {
        super.applyInsertDefaults(entity);
        if (entity.getTotalCount() == null) {
            entity.setTotalCount(0);
        }
        if (entity.getCreateCount() == null) {
            entity.setCreateCount(0);
        }
        if (entity.getUpdateCount() == null) {
            entity.setUpdateCount(0);
        }
        if (entity.getDisableCount() == null) {
            entity.setDisableCount(0);
        }
        if (entity.getFailCount() == null) {
            entity.setFailCount(0);
        }
        if (entity.getStatus() == null) {
            entity.setStatus(0);
        }
        if (entity.getStartTime() == null) {
            entity.setStartTime(LocalDateTime.now());
        }
    }
}
