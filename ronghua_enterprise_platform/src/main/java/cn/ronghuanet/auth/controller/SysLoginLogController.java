package cn.ronghuanet.auth.controller;

import cn.ronghuanet.auth.domain.SysLoginLog;
import cn.ronghuanet.auth.query.SysLoginLogQuery;
import cn.ronghuanet.auth.service.SysLoginLogService;
import cn.ronghuanet.basic.base.BaseController;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "认证-登录日志")
@RestController
@RequestMapping("/api/auth/login-log")
@RequiredArgsConstructor
public class SysLoginLogController
        extends BaseController<SysLoginLog, SysLoginLogQuery, SysLoginLog, SysLoginLogService> {

    private final SysLoginLogService sysLoginLogService;

    @Override
    protected SysLoginLogService getService() {
        return sysLoginLogService;
    }
}
