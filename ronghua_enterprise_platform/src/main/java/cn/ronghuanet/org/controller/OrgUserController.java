package cn.ronghuanet.org.controller;

import cn.ronghuanet.auth.security.annotation.RequiresPermission;
import cn.ronghuanet.basic.R;
import cn.ronghuanet.basic.base.BaseController;
import cn.ronghuanet.org.domain.OrgUser;
import cn.ronghuanet.org.query.OrgUserQuery;
import cn.ronghuanet.org.service.OrgUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "组织-用户")
@RestController
@RequestMapping("/api/org/user")
@RequiredArgsConstructor
public class OrgUserController
        extends BaseController<OrgUser, OrgUserQuery, OrgUser, OrgUserService> {

    private final OrgUserService orgUserService;

    @Override
    protected OrgUserService getService() {
        return orgUserService;
    }

    @Override
    @RequiresPermission("system:user:delete")
    @Operation(summary = "删除用户")
    @DeleteMapping("/{id}")
    public R<Void> delete(@Parameter(description = "用户ID") @PathVariable Long id) {
        return super.delete(id);
    }
}
