package cn.ronghuanet.org.controller;

import cn.ronghuanet.basic.base.BaseController;
import cn.ronghuanet.org.domain.OrgInvite;
import cn.ronghuanet.org.query.OrgInviteQuery;
import cn.ronghuanet.org.service.OrgInviteService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "组织-邀请")
@RestController
@RequestMapping("/api/org/invite")
@RequiredArgsConstructor
public class OrgInviteController
        extends BaseController<OrgInvite, OrgInviteQuery, OrgInvite, OrgInviteService> {

    private final OrgInviteService orgInviteService;

    @Override
    protected OrgInviteService getService() {
        return orgInviteService;
    }
}
