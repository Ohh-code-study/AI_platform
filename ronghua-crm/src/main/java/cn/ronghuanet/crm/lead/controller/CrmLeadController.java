package cn.ronghuanet.crm.lead.controller;

import cn.ronghuanet.crm.common.PageResult;
import cn.ronghuanet.crm.common.R;
import cn.ronghuanet.crm.common.security.annotation.RequiresPermission;
import cn.ronghuanet.crm.lead.domain.CrmLead;
import cn.ronghuanet.crm.lead.query.CrmLeadQuery;
import cn.ronghuanet.crm.lead.service.CrmLeadService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "CRM-线索")
@RestController
@RequestMapping("/crm/api/lead")
@RequiredArgsConstructor
public class CrmLeadController {

    private final CrmLeadService leadService;

    @Operation(summary = "线索分页（scope=my/pool/unassigned/all）")
    @RequiresPermission("crm:lead:list")
    @GetMapping("/page")
    public R<PageResult<CrmLead>> page(CrmLeadQuery query) {
        return R.ok(leadService.page(query));
    }

    @Operation(summary = "线索详情")
    @RequiresPermission("crm:lead:list")
    @GetMapping("/{id}")
    public R<CrmLead> get(@PathVariable Long id) {
        return R.ok(leadService.get(id));
    }

    @Operation(summary = "新增线索")
    @RequiresPermission("crm:lead:create")
    @PostMapping
    public R<Long> create(@RequestBody CrmLead lead) {
        return R.ok(leadService.create(lead));
    }

    @Operation(summary = "修改线索")
    @RequiresPermission("crm:lead:update")
    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @RequestBody CrmLead lead) {
        leadService.update(id, lead);
        return R.ok();
    }

    @Operation(summary = "删除线索")
    @RequiresPermission("crm:lead:delete")
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        leadService.delete(id);
        return R.ok();
    }

    @Operation(summary = "指派线索")
    @RequiresPermission("crm:lead:assign")
    @PostMapping("/{id}/assign")
    public R<Void> assign(@PathVariable Long id, @RequestBody LeadAssignDTO dto) {
        leadService.assign(id, dto.getOwnerId());
        return R.ok();
    }

    @Operation(summary = "退回公海")
    @RequiresPermission("crm:lead:update")
    @PostMapping("/{id}/to-pool")
    public R<Void> toPool(@PathVariable Long id) {
        leadService.toPool(id);
        return R.ok();
    }

    @Operation(summary = "线索转化，生成客户与商机")
    @RequiresPermission("crm:lead:convert")
    @PostMapping("/{id}/convert")
    public R<Long> convert(@PathVariable Long id) {
        return R.ok(leadService.convert(id));
    }

    @Operation(summary = "领取公海线索")
    @RequiresPermission("crm:lead:claim")
    @PostMapping("/{id}/claim")
    public R<Void> claim(@PathVariable Long id) {
        leadService.claim(id);
        return R.ok();
    }

    @Data
    public static class LeadAssignDTO {
        private Long ownerId;
    }
}
