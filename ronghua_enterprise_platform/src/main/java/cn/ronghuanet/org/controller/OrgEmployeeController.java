package cn.ronghuanet.org.controller;

import cn.ronghuanet.basic.base.BaseController;
import cn.ronghuanet.org.domain.OrgEmployee;
import cn.ronghuanet.org.query.OrgEmployeeQuery;
import cn.ronghuanet.org.service.OrgEmployeeService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "组织-员工")
@RestController
@RequestMapping("/api/org/employee")
@RequiredArgsConstructor
public class OrgEmployeeController
        extends BaseController<OrgEmployee, OrgEmployeeQuery, OrgEmployee, OrgEmployeeService> {

    private final OrgEmployeeService orgEmployeeService;

    @Override
    protected OrgEmployeeService getService() {
        return orgEmployeeService;
    }
}
