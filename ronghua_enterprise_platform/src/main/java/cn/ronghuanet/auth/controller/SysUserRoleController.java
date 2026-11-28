package cn.ronghuanet.auth.controller;

import cn.ronghuanet.auth.domain.SysUserRole;
import cn.ronghuanet.auth.domain.SysUserRoleVO;
import cn.ronghuanet.auth.query.SysUserRoleQuery;
import cn.ronghuanet.auth.service.SysUserRoleService;
import cn.ronghuanet.basic.base.BaseController;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "认证-用户角色")
@RestController
@RequestMapping("/api/auth/user-role")
@RequiredArgsConstructor
public class SysUserRoleController
        extends BaseController<SysUserRole, SysUserRoleQuery, SysUserRoleVO, SysUserRoleService> {

    private final SysUserRoleService sysUserRoleService;

    @Override
    protected SysUserRoleService getService() {
        return sysUserRoleService;
    }
}
