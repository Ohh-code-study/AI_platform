package cn.ronghuanet.console.controller;

import cn.ronghuanet.basic.R;
import cn.ronghuanet.basic.context.UserContext;
import cn.ronghuanet.org.domain.OrgTenant;
import cn.ronghuanet.org.mapper.OrgTenantMapper;
import cn.ronghuanet.org.service.OrgTenantService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "企业控制台-企业信息")
@RestController
@RequestMapping("/console/api/tenant")
@RequiredArgsConstructor
public class ConsoleTenantController {

    private final OrgTenantService tenantService;
    private final OrgTenantMapper tenantMapper;

    @Operation(summary = "本企业信息")
    @GetMapping("/current")
    public R<OrgTenant> current() {
        return R.ok(tenantMapper.selectById(UserContext.currentTenantId()));
    }

    @Operation(summary = "修改本企业信息")
    @PutMapping("/current")
    public R<Void> update(@RequestBody OrgTenant tenant) {
        tenant.setId(UserContext.currentTenantId());
        tenantService.update(tenant);
        return R.ok();
    }
}
