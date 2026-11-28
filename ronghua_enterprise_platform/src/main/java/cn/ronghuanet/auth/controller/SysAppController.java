package cn.ronghuanet.auth.controller;

import cn.ronghuanet.auth.domain.SysApp;
import cn.ronghuanet.auth.dto.AppCreateResult;
import cn.ronghuanet.auth.query.SysAppQuery;
import cn.ronghuanet.auth.service.SysAppService;
import cn.ronghuanet.basic.R;
import cn.ronghuanet.basic.base.BaseController;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "认证-应用")
@RestController
@RequestMapping("/api/auth/app")
@RequiredArgsConstructor
public class SysAppController
        extends BaseController<SysApp, SysAppQuery, SysApp, SysAppService> {

    private final SysAppService sysAppService;

    @Override
    protected SysAppService getService() {
        return sysAppService;
    }

    @Operation(summary = "查询应用列表（不分页）")
    @GetMapping("/list")
    public R<List<SysApp>> list(@Valid @ParameterObject SysAppQuery query) {
        return R.ok(sysAppService.list(query));
    }

    @Operation(summary = "创建应用（返回一次性明文密钥）")
    @PostMapping("/create")
    public R<AppCreateResult> create(@Valid @RequestBody SysApp entity) {
        return R.ok(sysAppService.create(entity));
    }
}
