package cn.ronghuanet.console.controller;

import cn.ronghuanet.basic.base.BaseController;
import cn.ronghuanet.org.domain.OrgUser;
import cn.ronghuanet.org.query.OrgUserQuery;
import cn.ronghuanet.org.service.OrgUserService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "企业控制台-员工")
@RestController
@RequestMapping("/console/api/user")
@RequiredArgsConstructor
public class ConsoleUserController
        extends BaseController<OrgUser, OrgUserQuery, OrgUser, OrgUserService> {

    private final OrgUserService userService;

    @Override
    protected OrgUserService getService() {
        return userService;
    }
}
