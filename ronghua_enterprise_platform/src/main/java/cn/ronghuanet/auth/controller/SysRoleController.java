package cn.ronghuanet.auth.controller;

import cn.ronghuanet.auth.domain.SysRole;
import cn.ronghuanet.auth.query.SysRoleQuery;
import cn.ronghuanet.auth.service.SysRoleService;
import cn.ronghuanet.basic.R;
import cn.ronghuanet.basic.base.BaseController;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "认证-角色")
@RestController
@RequestMapping("/api/auth/role")
@RequiredArgsConstructor
public class SysRoleController
        extends BaseController<SysRole, SysRoleQuery, SysRole, SysRoleService> {

    private final SysRoleService sysRoleService;

    @Override
    protected SysRoleService getService() {
        return sysRoleService;
    }

    @Operation(summary = "查询角色列表（不分页）")
    @GetMapping("/list")
    public R<List<SysRole>> list(@Valid @ParameterObject SysRoleQuery query) {
        return R.ok(sysRoleService.list(query));
    }
}
