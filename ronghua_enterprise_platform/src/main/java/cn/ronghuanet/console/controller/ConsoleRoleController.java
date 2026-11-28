package cn.ronghuanet.console.controller;

import cn.ronghuanet.auth.domain.SysRole;
import cn.ronghuanet.auth.query.SysRoleQuery;
import cn.ronghuanet.auth.service.SysRoleService;
import cn.ronghuanet.basic.base.BaseController;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "企业控制台-角色")
@RestController
@RequestMapping("/console/api/role")
@RequiredArgsConstructor
public class ConsoleRoleController
        extends BaseController<SysRole, SysRoleQuery, SysRole, SysRoleService> {

    private final SysRoleService roleService;

    @Override
    protected SysRoleService getService() {
        return roleService;
    }
}
