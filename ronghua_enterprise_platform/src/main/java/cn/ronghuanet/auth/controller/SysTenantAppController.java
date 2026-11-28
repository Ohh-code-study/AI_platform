package cn.ronghuanet.auth.controller;

import cn.ronghuanet.auth.domain.SysTenantApp;
import cn.ronghuanet.auth.query.SysTenantAppQuery;
import cn.ronghuanet.auth.service.SysTenantAppService;
import cn.ronghuanet.basic.base.BaseController;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "认证-租户应用")
@RestController
@RequestMapping("/api/auth/tenant-app")
@RequiredArgsConstructor
public class SysTenantAppController
        extends BaseController<SysTenantApp, SysTenantAppQuery, SysTenantApp, SysTenantAppService> {

    private final SysTenantAppService sysTenantAppService;

    @Override
    protected SysTenantAppService getService() {
        return sysTenantAppService;
    }
}
