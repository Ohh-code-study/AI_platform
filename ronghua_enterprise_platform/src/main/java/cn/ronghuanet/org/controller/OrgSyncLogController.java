package cn.ronghuanet.org.controller;

import cn.ronghuanet.basic.base.BaseController;
import cn.ronghuanet.org.domain.OrgSyncLog;
import cn.ronghuanet.org.query.OrgSyncLogQuery;
import cn.ronghuanet.org.service.OrgSyncLogService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "组织-同步日志")
@RestController
@RequestMapping("/api/org/sync-log")
@RequiredArgsConstructor
public class OrgSyncLogController
        extends BaseController<OrgSyncLog, OrgSyncLogQuery, OrgSyncLog, OrgSyncLogService> {

    private final OrgSyncLogService orgSyncLogService;

    @Override
    protected OrgSyncLogService getService() {
        return orgSyncLogService;
    }
}
