package cn.ronghuanet.console.controller;

import cn.ronghuanet.basic.R;
import cn.ronghuanet.basic.base.BaseController;
import cn.ronghuanet.org.domain.OrgDept;
import cn.ronghuanet.org.query.OrgDeptQuery;
import cn.ronghuanet.org.service.OrgDeptService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import java.util.List;

@Tag(name = "企业控制台-部门")
@RestController
@RequestMapping("/console/api/dept")
@RequiredArgsConstructor
public class ConsoleDeptController
        extends BaseController<OrgDept, OrgDeptQuery, OrgDept, OrgDeptService> {

    private final OrgDeptService deptService;

    @Override
    protected OrgDeptService getService() {
        return deptService;
    }

    @Operation(summary = "本企业部门树（平铺列表）")
    @GetMapping("/tree")
    public R<List<OrgDept>> tree(@Valid @ParameterObject OrgDeptQuery query) {
        query.setTenantId(cn.ronghuanet.basic.context.UserContext.currentTenantId());
        return R.ok(deptService.list(query));
    }
}
