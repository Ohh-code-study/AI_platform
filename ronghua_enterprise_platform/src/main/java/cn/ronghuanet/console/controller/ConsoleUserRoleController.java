package cn.ronghuanet.console.controller;

import cn.ronghuanet.auth.domain.SysUserRole;
import cn.ronghuanet.auth.domain.SysUserRoleVO;
import cn.ronghuanet.auth.query.SysUserRoleQuery;
import cn.ronghuanet.auth.service.SysUserRoleService;
import cn.ronghuanet.basic.base.BaseController;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "企业控制台-员工授权")
@RestController
@RequestMapping("/console/api/user-role")
@RequiredArgsConstructor
public class ConsoleUserRoleController
        extends BaseController<SysUserRole, SysUserRoleQuery, SysUserRoleVO, SysUserRoleService> {

    private final SysUserRoleService userRoleService;

    @Override
    protected SysUserRoleService getService() {
        return userRoleService;
    }
}
