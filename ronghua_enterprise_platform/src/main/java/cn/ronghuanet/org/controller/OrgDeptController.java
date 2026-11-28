package cn.ronghuanet.org.controller;

import cn.ronghuanet.basic.R;
import cn.ronghuanet.basic.base.BaseController;
import cn.ronghuanet.org.domain.OrgDept;
import cn.ronghuanet.org.query.OrgDeptQuery;
import cn.ronghuanet.org.service.OrgDeptService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "组织-部门")
@RestController
@RequestMapping("/api/org/dept")
@RequiredArgsConstructor
public class OrgDeptController
        extends BaseController<OrgDept, OrgDeptQuery, OrgDept, OrgDeptService> {

    private final OrgDeptService orgDeptService;

    @Override
    protected OrgDeptService getService() {
        return orgDeptService;
    }

    @Operation(summary = "查询部门树（平铺列表，前端建树）")
    @GetMapping("/tree")
    public R<List<OrgDept>> tree(@Valid @ParameterObject OrgDeptQuery query) {
        return R.ok(orgDeptService.list(query));
    }
}
