package cn.ronghuanet.auth.impl;

import cn.ronghuanet.auth.domain.SysAuditLog;
import cn.ronghuanet.auth.mapper.SysAuditLogMapper;
import cn.ronghuanet.auth.query.SysAuditLogQuery;
import cn.ronghuanet.auth.service.SysAuditLogService;
import cn.ronghuanet.basic.base.BaseServiceImpl;
import cn.ronghuanet.basic.util.SnowflakeIdGenerator;
import org.springframework.stereotype.Service;

@Service
public class SysAuditLogServiceImpl
        extends BaseServiceImpl<SysAuditLog, SysAuditLogQuery, SysAuditLog, SysAuditLogMapper>
        implements SysAuditLogService {

    public SysAuditLogServiceImpl(SysAuditLogMapper mapper, SnowflakeIdGenerator idGenerator) {
        super(mapper, idGenerator, SysAuditLogQuery::new);
    }

    /** 主键自增，不使用雪花 ID。 */
    @Override
    protected boolean useSnowflakeId() {
        return false;
    }

    @Override
    protected String entityName() {
        return "审计日志";
    }
}
