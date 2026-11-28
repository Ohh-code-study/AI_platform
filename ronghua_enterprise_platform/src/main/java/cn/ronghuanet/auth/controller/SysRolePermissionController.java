package cn.ronghuanet.auth.controller;

import cn.ronghuanet.auth.domain.SysRolePermission;
import cn.ronghuanet.auth.domain.SysRolePermissionVO;
import cn.ronghuanet.auth.query.SysRolePermissionQuery;
import cn.ronghuanet.auth.service.SysRolePermissionService;
import cn.ronghuanet.basic.PageResult;
import cn.ronghuanet.basic.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 角色-权限关联。复合主键表，路径使用 /{roleId}/{permissionId}。
 */
@Tag(name = "认证-角色权限")
@RestController
@RequestMapping("/api/auth/role-permission")
@RequiredArgsConstructor
public class SysRolePermissionController {

    private final SysRolePermissionService sysRolePermissionService;

    @Operation(summary = "分页查询角色权限关联")
    @GetMapping("/page")
    public R<PageResult<SysRolePermissionVO>> page(@Valid @ParameterObject SysRolePermissionQuery query) {
        return R.ok(sysRolePermissionService.page(query));
    }

    @Operation(summary = "查询角色权限关联详情")
    @GetMapping("/{roleId}/{permissionId}")
    public R<SysRolePermissionVO> getByKey(
            @Parameter(description = "角色ID") @PathVariable Long roleId,
            @Parameter(description = "权限ID") @PathVariable Long permissionId) {
        return R.ok(sysRolePermissionService.getByKey(roleId, permissionId));
    }

    @Operation(summary = "新增角色权限关联")
    @PostMapping
    public R<Void> insert(@Valid @RequestBody SysRolePermission entity) {
        sysRolePermissionService.insert(entity);
        return R.ok();
    }

    @Operation(summary = "重新绑定角色权限关联（幂等）")
    @PutMapping
    public R<Void> update(@Valid @RequestBody SysRolePermission entity) {
        sysRolePermissionService.update(entity);
        return R.ok();
    }

    @Operation(summary = "删除角色权限关联")
    @DeleteMapping("/{roleId}/{permissionId}")
    public R<Void> delete(
            @Parameter(description = "角色ID") @PathVariable Long roleId,
            @Parameter(description = "权限ID") @PathVariable Long permissionId) {
        sysRolePermissionService.deleteByKey(roleId, permissionId);
        return R.ok();
    }
}
