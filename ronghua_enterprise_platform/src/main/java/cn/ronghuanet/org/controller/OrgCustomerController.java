package cn.ronghuanet.org.controller;

import cn.ronghuanet.basic.base.BaseController;
import cn.ronghuanet.org.domain.OrgCustomer;
import cn.ronghuanet.org.query.OrgCustomerQuery;
import cn.ronghuanet.org.service.OrgCustomerService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "组织-客户")
@RestController
@RequestMapping("/api/org/customer")
@RequiredArgsConstructor
public class OrgCustomerController
        extends BaseController<OrgCustomer, OrgCustomerQuery, OrgCustomer, OrgCustomerService> {

    private final OrgCustomerService orgCustomerService;

    @Override
    protected OrgCustomerService getService() {
        return orgCustomerService;
    }
}
