package cn.ronghuanet.org.controller;

import cn.ronghuanet.basic.R;
import cn.ronghuanet.auth.security.annotation.NoLogin;
import cn.ronghuanet.auth.security.annotation.RequiresPermission;
import cn.ronghuanet.basic.base.BaseController;
import cn.ronghuanet.basic.util.IpUtil;
import cn.ronghuanet.org.domain.OrgTenant;
import cn.ronghuanet.org.dto.TenantApplyProgressVO;
import cn.ronghuanet.org.dto.TenantAuditDTO;
import cn.ronghuanet.org.dto.TenantOnboardDTO;
import cn.ronghuanet.org.query.OrgTenantQuery;
import cn.ronghuanet.org.service.OrgTenantService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "组织-租户")
@RestController
@RequestMapping("/api/org/tenant")
@RequiredArgsConstructor
public class OrgTenantController
        extends BaseController<OrgTenant, OrgTenantQuery, OrgTenant, OrgTenantService> {

    private final OrgTenantService orgTenantService;

    @Override
    protected OrgTenantService getService() {
        return orgTenantService;
    }

    @Operation(summary = "平台代开租户（组织+账号+授权）")
    @PostMapping("/onboard")
    public R<OrgTenant> onboard(@Valid @RequestBody TenantOnboardDTO dto) {
        return R.ok(orgTenantService.onboard(dto));
    }

    @NoLogin
    @Operation(summary = "企业自助申请入驻（免登录）")
    @PostMapping("/apply")
    public R<OrgTenant> apply(@Valid @RequestBody TenantOnboardDTO dto,
                              HttpServletRequest request) {
        return R.ok(orgTenantService.apply(dto, IpUtil.getClientIp(request)));
    }

    @RequiresPermission("system:tenant:audit")
    @Operation(summary = "审核租户入驻")
    @PutMapping("/{id}/audit")
    public R<OrgTenant> audit(
            @Parameter(description = "租户ID") @PathVariable Long id,
            @Valid @RequestBody TenantAuditDTO dto) {
        return R.ok(orgTenantService.audit(id, dto));
    }

    @NoLogin
    @Operation(summary = "查询自助申请进度（免登录）")
    @GetMapping("/apply/progress")
    public R<TenantApplyProgressVO> applyProgress(
            @Parameter(description = "租户编码") @RequestParam String tenantCode) {
        return R.ok(orgTenantService.applyProgress(tenantCode));
    }

    @Override
    @RequiresPermission("system:tenant:delete")
    @Operation(summary = "删除租户")
    @DeleteMapping("/{id}")
    public R<Void> delete(@Parameter(description = "租户ID") @PathVariable Long id) {
        return super.delete(id);
    }
}
