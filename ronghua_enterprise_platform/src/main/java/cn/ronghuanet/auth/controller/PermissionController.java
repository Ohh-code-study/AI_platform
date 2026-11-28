package cn.ronghuanet.auth.controller;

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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 当前用户的菜单与权限码。
 *
 * <p>只要求登录（@NoPermission），不要求具体权限码；菜单/权限码不进 JWT。</p>
 */
@Tag(name = "认证-权限")
@RestController
@RequestMapping("/api/auth/perm")
@NoPermission
@RequiredArgsConstructor
public class PermissionController {

    private final PermissionService permissionService;

    @Operation(summary = "当前用户菜单（平铺列表，含按钮节点）")
    @GetMapping("/my-menus")
    public R<List<SysMenu>> myMenus(@RequestParam Long appId) {
        return R.ok(permissionService.getUserMenus(UserContext.currentUserId(), appId));
    }

    @Operation(summary = "当前用户权限码")
    @GetMapping("/my-codes")
    public R<List<String>> myCodes(@RequestParam Long appId) {
        return R.ok(permissionService.getUserPermissionCodes(UserContext.currentUserId(), appId));
    }
}
