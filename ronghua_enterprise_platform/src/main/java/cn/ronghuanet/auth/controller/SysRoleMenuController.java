package cn.ronghuanet.auth.controller;

import cn.ronghuanet.auth.domain.SysRoleMenu;
import cn.ronghuanet.auth.domain.SysRoleMenuVO;
import cn.ronghuanet.auth.query.SysRoleMenuQuery;
import cn.ronghuanet.auth.service.SysRoleMenuService;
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
 * 角色-菜单关联。复合主键表，路径使用 /{roleId}/{menuId}。
 */
@Tag(name = "认证-角色菜单")
@RestController
@RequestMapping("/api/auth/role-menu")
@RequiredArgsConstructor
public class SysRoleMenuController {

    private final SysRoleMenuService sysRoleMenuService;

    @Operation(summary = "分页查询角色菜单关联")
    @GetMapping("/page")
    public R<PageResult<SysRoleMenuVO>> page(@Valid @ParameterObject SysRoleMenuQuery query) {
        return R.ok(sysRoleMenuService.page(query));
    }

    @Operation(summary = "查询角色菜单关联详情")
    @GetMapping("/{roleId}/{menuId}")
    public R<SysRoleMenuVO> getByKey(
            @Parameter(description = "角色ID") @PathVariable Long roleId,
            @Parameter(description = "菜单ID") @PathVariable Long menuId) {
        return R.ok(sysRoleMenuService.getByKey(roleId, menuId));
    }

    @Operation(summary = "新增角色菜单关联")
    @PostMapping
    public R<Void> insert(@Valid @RequestBody SysRoleMenu entity) {
        sysRoleMenuService.insert(entity);
        return R.ok();
    }

    @Operation(summary = "重新绑定角色菜单关联（幂等）")
    @PutMapping
    public R<Void> update(@Valid @RequestBody SysRoleMenu entity) {
        sysRoleMenuService.update(entity);
        return R.ok();
    }

    @Operation(summary = "删除角色菜单关联")
    @DeleteMapping("/{roleId}/{menuId}")
    public R<Void> delete(
            @Parameter(description = "角色ID") @PathVariable Long roleId,
            @Parameter(description = "菜单ID") @PathVariable Long menuId) {
        sysRoleMenuService.deleteByKey(roleId, menuId);
        return R.ok();
    }
}
