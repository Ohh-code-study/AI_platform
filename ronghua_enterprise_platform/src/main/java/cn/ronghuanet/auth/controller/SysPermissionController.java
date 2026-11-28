package cn.ronghuanet.auth.controller;

import cn.ronghuanet.auth.domain.SysPermission;
import cn.ronghuanet.auth.query.SysPermissionQuery;
import cn.ronghuanet.auth.service.SysPermissionService;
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

@Tag(name = "认证-权限")
@RestController
@RequestMapping("/api/auth/permission")
@RequiredArgsConstructor
public class SysPermissionController
        extends BaseController<SysPermission, SysPermissionQuery, SysPermission, SysPermissionService> {

    private final SysPermissionService sysPermissionService;

    @Override
    protected SysPermissionService getService() {
        return sysPermissionService;
    }

    @Operation(summary = "查询权限列表（不分页）")
    @GetMapping("/list")
    public R<List<SysPermission>> list(@Valid @ParameterObject SysPermissionQuery query) {
        return R.ok(sysPermissionService.list(query));
    }
}
