package cn.ronghuanet.auth.controller;

import cn.ronghuanet.auth.domain.SysAuditLog;
import cn.ronghuanet.auth.query.SysAuditLogQuery;
import cn.ronghuanet.auth.service.SysAuditLogService;
import cn.ronghuanet.basic.base.BaseController;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "认证-审计日志")
@RestController
@RequestMapping("/api/auth/audit-log")
@RequiredArgsConstructor
public class SysAuditLogController
        extends BaseController<SysAuditLog, SysAuditLogQuery, SysAuditLog, SysAuditLogService> {

    private final SysAuditLogService sysAuditLogService;

    @Override
    protected SysAuditLogService getService() {
        return sysAuditLogService;
    }
}
