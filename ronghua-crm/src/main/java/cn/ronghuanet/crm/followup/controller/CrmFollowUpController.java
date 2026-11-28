package cn.ronghuanet.crm.followup.controller;

import cn.ronghuanet.crm.common.R;
import cn.ronghuanet.crm.common.security.annotation.RequiresPermission;
import cn.ronghuanet.crm.followup.domain.CrmFollowUp;
import cn.ronghuanet.crm.followup.service.CrmFollowUpService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "CRM-跟进记录")
@RestController
@RequestMapping("/crm/api/follow-up")
@RequiredArgsConstructor
public class CrmFollowUpController {

    private final CrmFollowUpService followUpService;

    @Operation(summary = "跟进记录列表")
    @RequiresPermission("crm:follow-up:list")
    @GetMapping
    public R<List<CrmFollowUp>> list(@RequestParam String objectType, @RequestParam Long objectId) {
        return R.ok(followUpService.list(objectType, objectId));
    }

    @Operation(summary = "新增跟进记录")
    @RequiresPermission("crm:follow-up:create")
    @PostMapping
    public R<Long> create(@RequestBody CrmFollowUp followUp) {
        return R.ok(followUpService.create(followUp));
    }
}
