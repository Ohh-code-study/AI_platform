package cn.ronghuanet.crm.portal.controller;

import cn.ronghuanet.crm.auth.domain.SysMenu;
import cn.ronghuanet.crm.common.R;
import cn.ronghuanet.crm.common.context.LoginUser;
import cn.ronghuanet.crm.common.context.UserContext;
import cn.ronghuanet.crm.common.security.PermissionService;
import cn.ronghuanet.crm.lead.mapper.OrgScopeMapper;
import cn.ronghuanet.crm.common.security.annotation.NoPermission;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * CRM 门户：当前用户、菜单、权限码。只要求登录，不要求具体权限码。
 */
@Tag(name = "CRM-门户")
@RestController
@RequestMapping("/crm/api/portal")
@NoPermission
@RequiredArgsConstructor
public class CrmPortalController {

    private final PermissionService permissionService;
    private final OrgScopeMapper orgScopeMapper;

    @Value("${crm.app-id:6}")
    private Long appId;

    @Operation(summary = "当前用户 CRM 菜单（平铺列表，含按钮节点）")
    @GetMapping("/menu/current")
    public R<List<SysMenu>> menu() {
        return R.ok(permissionService.getUserMenus(UserContext.currentUserId(), appId));
    }

    @Operation(summary = "当前用户 CRM 权限码")
    @GetMapping("/my-codes")
    public R<List<String>> codes() {
        return R.ok(permissionService.getUserPermissionCodes(UserContext.currentUserId(), appId));
    }

    @Operation(summary = "当前租户用户（线索指派用）")
    @GetMapping("/users")
    public R<List<Map<String, Object>>> users() {
        return R.ok(orgScopeMapper.selectTenantUsers(UserContext.currentTenantId()));
    }

    @Operation(summary = "当前用户与数据范围")
    @GetMapping("/profile")
    public R<Map<String, Object>> profile() {
        LoginUser user = UserContext.get();
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("userId", user.getUserId());
        data.put("tenantId", user.getTenantId());
        data.put("username", user.getUsername());
        data.put("realm", user.getRealm());
        data.put("appId", appId);
        data.put("dataScope", permissionService.getDataScope(user.getUserId(), appId));
        return R.ok(data);
    }
}
