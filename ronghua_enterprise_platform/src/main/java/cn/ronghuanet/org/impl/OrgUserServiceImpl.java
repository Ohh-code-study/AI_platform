package cn.ronghuanet.org.impl;

import cn.ronghuanet.auth.api.ITenantAuthApi;
import cn.ronghuanet.basic.base.BaseServiceImpl;
import cn.ronghuanet.basic.util.PasswordUtil;
import cn.ronghuanet.basic.util.SnowflakeIdGenerator;
import cn.ronghuanet.org.domain.OrgUser;
import cn.ronghuanet.org.mapper.OrgUserMapper;
import cn.ronghuanet.org.query.OrgUserQuery;
import cn.ronghuanet.org.service.OrgUserService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrgUserServiceImpl
        extends BaseServiceImpl<OrgUser, OrgUserQuery, OrgUser, OrgUserMapper>
        implements OrgUserService {

    private final ITenantAuthApi tenantAuthApi;

    public OrgUserServiceImpl(OrgUserMapper mapper,
                              ITenantAuthApi tenantAuthApi,
                              SnowflakeIdGenerator idGenerator) {
        super(mapper, idGenerator, OrgUserQuery::new);
        this.tenantAuthApi = tenantAuthApi;
    }

    @Override
    protected String entityName() {
        return "用户";
    }

    @Override
    protected void applyInsertDefaults(OrgUser entity) {
        super.applyInsertDefaults(entity);
        if (entity.getUserType() == null) {
            entity.setUserType(1);
        }
        if (entity.getStatus() == null) {
            entity.setStatus(1);
        }
    }

    @Override
    protected void beforeInsert(OrgUser entity) {
        encodePassword(entity);
    }

    @Override
    protected void beforeUpdate(OrgUser entity) {
        encodePassword(entity);
    }

    @Override
    protected void afterPage(List<OrgUser> list) {
        for (OrgUser user : list) {
            user.setRoleIds(tenantAuthApi.listRoleIds(user.getId()));
        }
    }

    @Override
    protected void afterGet(OrgUser view) {
        view.setRoleIds(tenantAuthApi.listRoleIds(view.getId()));
    }

    @Override
    protected void afterInsert(OrgUser entity) {
        saveRoles(entity);
    }

    @Override
    protected void afterUpdate(OrgUser entity) {
        saveRoles(entity);
    }

    @Override
    protected void afterDeleteById(Long id) {
        tenantAuthApi.deleteUserRoles(id);
    }

    @Override
    protected void beforeDeleteBatch(List<Long> ids) {
        for (Long id : ids) {
            tenantAuthApi.deleteUserRoles(id);
        }
    }

    /**
     * 前端用户表单会携带 roleIds：
     * 字段为 null 表示本次不改角色；空数组表示清空角色。
     */
    private void saveRoles(OrgUser user) {
        if (user.getRoleIds() == null) {
            return;
        }
        Long tenantId = user.getTenantId();
        if (tenantId == null) {
            OrgUser current = mapper.selectById(user.getId());
            tenantId = current != null ? current.getTenantId() : defaultTenantId;
        }
        tenantAuthApi.replaceRoles(tenantId, user.getId(), user.getRoleIds());
    }

    private void encodePassword(OrgUser entity) {
        String password = entity.getPassword();
        if (!StringUtils.hasText(password) || isEncoded(password)) {
            return;
        }
        entity.setPassword(PasswordUtil.encode(password));
        if (entity.getPwdUpdateTime() == null) {
            entity.setPwdUpdateTime(LocalDateTime.now());
        }
    }

    private boolean isEncoded(String password) {
        return password.startsWith("{")
                || password.startsWith("$2a$")
                || password.startsWith("$2b$")
                || password.startsWith("$2y$");
    }
}
