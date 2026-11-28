package cn.ronghuanet.auth.impl;

import cn.ronghuanet.auth.domain.SysApp;
import cn.ronghuanet.auth.domain.SysTenantApp;
import cn.ronghuanet.auth.dto.AppCreateResult;
import cn.ronghuanet.auth.mapper.SysAppMapper;
import cn.ronghuanet.auth.query.SysAppQuery;
import cn.ronghuanet.auth.service.SysAppService;
import cn.ronghuanet.auth.service.SysTenantAppService;
import cn.ronghuanet.basic.base.BaseServiceImpl;
import cn.ronghuanet.basic.util.PasswordUtil;
import cn.ronghuanet.basic.util.SecureTokenUtil;
import cn.ronghuanet.basic.util.SnowflakeIdGenerator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
public class SysAppServiceImpl
        extends BaseServiceImpl<SysApp, SysAppQuery, SysApp, SysAppMapper>
        implements SysAppService {

    private final SysTenantAppService sysTenantAppService;

    @Value("${auth.app.key-prefix:app_}")
    private String keyPrefix;

    @Value("${auth.app.secret-length:32}")
    private int secretLength;

    public SysAppServiceImpl(SysAppMapper mapper,
                             SnowflakeIdGenerator idGenerator,
                             SysTenantAppService sysTenantAppService) {
        super(mapper, idGenerator, SysAppQuery::new);
        this.sysTenantAppService = sysTenantAppService;
    }

    @Override
    protected String entityName() {
        return "应用";
    }

    @Override
    public List<SysApp> list(SysAppQuery query) {
        return mapper.selectList(query == null ? new SysAppQuery() : query);
    }

    /**
     * 创建应用：明文 secret 仅在此返回一次，库中只保存 BCrypt 密文。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public AppCreateResult create(SysApp app) {
        String plainSecret = SecureTokenUtil.urlSafe(secretLength);
        app.setAppKey(keyPrefix + SecureTokenUtil.urlSafe(12));
        app.setAppSecret(PasswordUtil.encode(plainSecret));
        Long id = insert(app);
        return new AppCreateResult(id, app.getAppKey(), plainSecret);
    }

    @Override
    protected void applyInsertDefaults(SysApp entity) {
        super.applyInsertDefaults(entity);
        if (!StringUtils.hasText(entity.getAppKey())) {
            entity.setAppKey(keyPrefix + SecureTokenUtil.urlSafe(12));
        }
        if (!StringUtils.hasText(entity.getAppSecret())) {
            entity.setAppSecret(PasswordUtil.encode(SecureTokenUtil.urlSafe(secretLength)));
        }
        if (entity.getAppType() == null) {
            entity.setAppType(1);
        }
        if (!StringUtils.hasText(entity.getGrantTypes())) {
            entity.setGrantTypes("authorization_code,refresh_token");
        }
        if (!StringUtils.hasText(entity.getScopes())) {
            entity.setScopes("openid,profile");
        }
        if (entity.getAccessTokenTtl() == null) {
            entity.setAccessTokenTtl(1800);
        }
        if (entity.getRefreshTokenTtl() == null) {
            entity.setRefreshTokenTtl(604800);
        }
        // 新建一律启用；停用走修改接口
        entity.setStatus(1);
    }

    /**
     * 创建时如果硬选了某个租户，顺带写一条准入（可选捷径）。
     * 主路径 tenant_id=0，准入由「租户应用」或入住勾选完成。
     */
    @Override
    protected void afterInsert(SysApp entity) {
        if (entity.getTenantId() == null || entity.getTenantId() <= 0) {
            return;
        }
        SysTenantApp tenantApp = new SysTenantApp();
        tenantApp.setTenantId(entity.getTenantId());
        tenantApp.setAppId(entity.getId());
        tenantApp.setStatus(1);
        tenantApp.setGrantSource("PLATFORM");
        tenantApp.setCreateBy(1L);
        tenantApp.setExpireTime(
                LocalDateTime.now().plusDays(15).toLocalDate().atTime(LocalTime.MAX));
        sysTenantAppService.insert(tenantApp);
    }
}
