package cn.ronghuanet.crm.dashboard.controller;

import cn.ronghuanet.crm.common.R;
import cn.ronghuanet.crm.common.context.UserContext;
import cn.ronghuanet.crm.common.security.PermissionService;
import cn.ronghuanet.crm.common.security.annotation.RequiresPermission;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * CRM 工作台示例接口：用来验证网关、登录态、租户上下文和权限码。
 * 真实统计在业务模块里补。
 */
@Tag(name = "CRM-工作台")
@RestController
@RequestMapping("/crm/api/dashboard")
@RequiredArgsConstructor
public class CrmDashboardController {

    private final PermissionService permissionService;

    @Value("${crm.app-id:6}")
    private Long appId;

    @Operation(summary = "工作台摘要")
    @RequiresPermission("crm:dashboard:view")
    @GetMapping("/summary")
    public R<Map<String, Object>> summary() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("userId", UserContext.currentUserId());
        data.put("tenantId", UserContext.currentTenantId());
        data.put("dataScope", permissionService.getDataScope(UserContext.currentUserId(), appId));
        data.put("leadCount", 0);
        data.put("opportunityCount", 0);
        data.put("contractCount", 0);
        data.put("paymentAmount", 0);
        return R.ok(data);
    }
}
