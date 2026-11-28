package cn.ronghuanet.org.controller;

import cn.ronghuanet.basic.base.BaseController;
import cn.ronghuanet.org.domain.OrgSyncConfig;
import cn.ronghuanet.org.query.OrgSyncConfigQuery;
import cn.ronghuanet.org.service.OrgSyncConfigService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "组织-同步配置")
@RestController
@RequestMapping("/api/org/sync-config")
@RequiredArgsConstructor
public class OrgSyncConfigController
        extends BaseController<OrgSyncConfig, OrgSyncConfigQuery, OrgSyncConfig, OrgSyncConfigService> {

    private final OrgSyncConfigService orgSyncConfigService;

    @Override
    protected OrgSyncConfigService getService() {
        return orgSyncConfigService;
    }
}
