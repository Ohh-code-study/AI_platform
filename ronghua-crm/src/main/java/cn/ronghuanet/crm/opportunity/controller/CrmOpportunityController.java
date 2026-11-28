package cn.ronghuanet.crm.opportunity.controller;

import cn.ronghuanet.crm.common.PageResult;
import cn.ronghuanet.crm.common.R;
import cn.ronghuanet.crm.common.security.annotation.RequiresPermission;
import cn.ronghuanet.crm.opportunity.domain.CrmOpportunity;
import cn.ronghuanet.crm.opportunity.query.CrmOpportunityQuery;
import cn.ronghuanet.crm.opportunity.service.CrmOpportunityService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "CRM-商机")
@RestController
@RequestMapping("/crm/api/opportunity")
@RequiredArgsConstructor
public class CrmOpportunityController {

    private final CrmOpportunityService opportunityService;

    @Operation(summary = "商机分页")
    @RequiresPermission("crm:opportunity:list")
    @GetMapping("/page")
    public R<PageResult<CrmOpportunity>> page(CrmOpportunityQuery query) {
        return R.ok(opportunityService.page(query));
    }

    @Operation(summary = "商机详情")
    @RequiresPermission("crm:opportunity:list")
    @GetMapping("/{id}")
    public R<CrmOpportunity> get(@PathVariable Long id) {
        return R.ok(opportunityService.get(id));
    }

    @Operation(summary = "新增商机")
    @RequiresPermission("crm:opportunity:create")
    @PostMapping
    public R<Long> create(@RequestBody CrmOpportunity opportunity) {
        return R.ok(opportunityService.create(opportunity));
    }

    @Operation(summary = "修改商机")
    @RequiresPermission("crm:opportunity:update")
    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @RequestBody CrmOpportunity opportunity) {
        opportunityService.update(id, opportunity);
        return R.ok();
    }

    @Operation(summary = "商机赢单，生成合同与回款计划")
    @RequiresPermission("crm:opportunity:win")
    @PostMapping("/{id}/win")
    public R<Long> win(@PathVariable Long id) {
        return R.ok(opportunityService.win(id));
    }

    @Operation(summary = "删除商机")
    @RequiresPermission("crm:opportunity:delete")
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        opportunityService.delete(id);
        return R.ok();
    }
}
