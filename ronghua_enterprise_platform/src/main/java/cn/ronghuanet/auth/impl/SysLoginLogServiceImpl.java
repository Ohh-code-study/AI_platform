package cn.ronghuanet.auth.impl;

import cn.ronghuanet.auth.domain.SysLoginLog;
import cn.ronghuanet.auth.mapper.SysLoginLogMapper;
import cn.ronghuanet.auth.query.SysLoginLogQuery;
import cn.ronghuanet.auth.service.SysLoginLogService;
import cn.ronghuanet.basic.base.BaseServiceImpl;
import cn.ronghuanet.basic.util.SnowflakeIdGenerator;
import org.springframework.stereotype.Service;

@Service
public class SysLoginLogServiceImpl
        extends BaseServiceImpl<SysLoginLog, SysLoginLogQuery, SysLoginLog, SysLoginLogMapper>
        implements SysLoginLogService {

    public SysLoginLogServiceImpl(SysLoginLogMapper mapper, SnowflakeIdGenerator idGenerator) {
        super(mapper, idGenerator, SysLoginLogQuery::new);
    }

    /** 主键自增，不使用雪花 ID。 */
    @Override
    protected boolean useSnowflakeId() {
        return false;
    }

    @Override
    protected String entityName() {
        return "登录日志";
    }
}
