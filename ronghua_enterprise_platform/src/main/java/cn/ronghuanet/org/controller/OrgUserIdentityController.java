package cn.ronghuanet.org.controller;

import cn.ronghuanet.basic.base.BaseController;
import cn.ronghuanet.org.domain.OrgUserIdentity;
import cn.ronghuanet.org.query.OrgUserIdentityQuery;
import cn.ronghuanet.org.service.OrgUserIdentityService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "组织-用户身份")
@RestController
@RequestMapping("/api/org/user-identity")
@RequiredArgsConstructor
public class OrgUserIdentityController
        extends BaseController<OrgUserIdentity, OrgUserIdentityQuery, OrgUserIdentity, OrgUserIdentityService> {

    private final OrgUserIdentityService orgUserIdentityService;

    @Override
    protected OrgUserIdentityService getService() {
        return orgUserIdentityService;
    }
}
