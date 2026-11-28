package cn.ronghuanet.auth.controller;

import cn.ronghuanet.auth.domain.SysMenu;
import cn.ronghuanet.auth.query.SysMenuQuery;
import cn.ronghuanet.auth.service.SysMenuService;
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

@Tag(name = "认证-菜单")
@RestController
@RequestMapping("/api/auth/menu")
@RequiredArgsConstructor
public class SysMenuController
        extends BaseController<SysMenu, SysMenuQuery, SysMenu, SysMenuService> {

    private final SysMenuService sysMenuService;

    @Override
    protected SysMenuService getService() {
        return sysMenuService;
    }

    @Operation(summary = "查询菜单树（平铺列表，前端建树）")
    @GetMapping("/tree")
    public R<List<SysMenu>> tree(@Valid @ParameterObject SysMenuQuery query) {
        return R.ok(sysMenuService.list(query));
    }
}
