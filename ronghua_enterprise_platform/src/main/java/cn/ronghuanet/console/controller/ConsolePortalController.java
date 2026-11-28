package cn.ronghuanet.console.controller;

import cn.ronghuanet.auth.domain.SysMenu;
import cn.ronghuanet.auth.security.PermissionService;
import cn.ronghuanet.auth.security.annotation.NoPermission;
import cn.ronghuanet.basic.R;
import cn.ronghuanet.basic.context.UserContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "企业控制台-门户")
@RestController
@RequestMapping("/console/api/portal")
@NoPermission
@RequiredArgsConstructor
public class ConsolePortalController {

    private static final Long CONSOLE_APP_ID = 8L;

    private final PermissionService permissionService;

    @Operation(summary = "控制台当前用户菜单")
    @GetMapping("/menu/current")
    public R<List<SysMenu>> menu() {
        return R.ok(permissionService.getUserMenus(UserContext.currentUserId(), CONSOLE_APP_ID));
    }

    @Operation(summary = "控制台当前用户权限码")
    @GetMapping("/my-codes")
    public R<List<String>> codes() {
        return R.ok(permissionService.getUserPermissionCodes(UserContext.currentUserId(), CONSOLE_APP_ID));
    }
}
