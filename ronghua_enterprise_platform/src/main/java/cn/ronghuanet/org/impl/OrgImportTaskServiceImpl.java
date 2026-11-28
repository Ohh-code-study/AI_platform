package cn.ronghuanet.org.impl;

import cn.ronghuanet.basic.base.BaseServiceImpl;
import cn.ronghuanet.basic.util.SnowflakeIdGenerator;
import cn.ronghuanet.org.domain.OrgImportTask;
import cn.ronghuanet.org.mapper.OrgImportTaskMapper;
import cn.ronghuanet.org.query.OrgImportTaskQuery;
import cn.ronghuanet.org.service.OrgImportTaskService;
import org.springframework.stereotype.Service;

@Service
public class OrgImportTaskServiceImpl
        extends BaseServiceImpl<OrgImportTask, OrgImportTaskQuery, OrgImportTask, OrgImportTaskMapper>
        implements OrgImportTaskService {

    public OrgImportTaskServiceImpl(OrgImportTaskMapper mapper, SnowflakeIdGenerator idGenerator) {
        super(mapper, idGenerator, OrgImportTaskQuery::new);
    }

    /** 主键自增，不使用雪花 ID。 */
    @Override
    protected boolean useSnowflakeId() {
        return false;
    }

    @Override
    protected String entityName() {
        return "导入任务";
    }

    @Override
    protected void applyInsertDefaults(OrgImportTask entity) {
        super.applyInsertDefaults(entity);
        if (entity.getTotalCount() == null) {
            entity.setTotalCount(0);
        }
        if (entity.getSuccessCount() == null) {
            entity.setSuccessCount(0);
        }
        if (entity.getFailCount() == null) {
            entity.setFailCount(0);
        }
        if (entity.getStatus() == null) {
            entity.setStatus(0);
        }
    }
}
