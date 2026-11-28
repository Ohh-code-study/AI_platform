package cn.ronghuanet.auth.controller;

import cn.ronghuanet.auth.domain.SysPermission;
import cn.ronghuanet.auth.security.PermissionScanService;
import cn.ronghuanet.auth.security.annotation.NoLogin;
import cn.ronghuanet.basic.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 内网权限登记工具。
 *
 * <p>@NoLogin 仅用于本地/内网演示；该路径必须在网关 white-list，生产不能对公网裸奔。</p>
 */
@Tag(name = "认证-权限登记工具")
@RestController
@RequestMapping("/api/auth/tool")
@NoLogin
@RequiredArgsConstructor
public class ToolController {

    private final PermissionScanService permissionScanService;

    @Operation(summary = "扫描 @RequiresPermission 并 upsert 权限码")
    @PostMapping("/permission/scan")
    public R<Integer> scan(@RequestParam(defaultValue = "1") Long appId) {
        return R.ok(permissionScanService.scan(appId));
    }

    @Operation(summary = "扫描 @NoLogin 免登路径")
    @GetMapping("/whitelist")
    public R<List<String>> whitelist() {
        return R.ok(permissionScanService.scanNoLoginPaths());
    }

    @Operation(summary = "批量 upsert 权限码")
    @PostMapping("/permission/batch")
    public R<Integer> batch(@RequestBody List<SysPermission> permissions) {
        return R.ok(permissionScanService.batchUpsert(permissions));
    }
}
