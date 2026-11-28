package cn.ronghuanet.auth.impl;

import cn.ronghuanet.auth.domain.SysTenantApp;
import cn.ronghuanet.auth.mapper.SysTenantAppMapper;
import cn.ronghuanet.auth.query.SysTenantAppQuery;
import cn.ronghuanet.auth.service.SysTenantAppService;
import cn.ronghuanet.auth.service.TenantAppProvisionService;
import cn.ronghuanet.basic.base.BaseServiceImpl;
import cn.ronghuanet.basic.util.SnowflakeIdGenerator;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

@Service
public class SysTenantAppServiceImpl
        extends BaseServiceImpl<SysTenantApp, SysTenantAppQuery, SysTenantApp, SysTenantAppMapper>
        implements SysTenantAppService {

    private final TenantAppProvisionService provisionService;

    public SysTenantAppServiceImpl(SysTenantAppMapper mapper, SnowflakeIdGenerator idGenerator,
                                   TenantAppProvisionService provisionService) {
        super(mapper, idGenerator, SysTenantAppQuery::new);
        this.provisionService = provisionService;
    }

    @Override
    protected String entityName() {
        return "租户应用";
    }

    @Override
    protected void applyInsertDefaults(SysTenantApp entity) {
        super.applyInsertDefaults(entity);
        if (entity.getStatus() == null) {
            entity.setStatus(1);
        }
        if (!StringUtils.hasText(entity.getGrantSource())) {
            entity.setGrantSource("PLATFORM");
        }
        // day2 尚无登录上下文，开通人先写死平台管理员
        entity.setCreateBy(1L);
        entity.setCreateTime(LocalDateTime.now());
    }

    @Override
    protected void afterInsert(SysTenantApp entity) {
        provisionService.provisionApp(entity.getTenantId(), entity.getAppId());
    }
}
