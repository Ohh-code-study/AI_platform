package cn.ronghuanet.crm.service.controller;

import cn.ronghuanet.crm.common.PageResult;
import cn.ronghuanet.crm.common.R;
import cn.ronghuanet.crm.common.security.annotation.RequiresPermission;
import cn.ronghuanet.crm.service.domain.CrmServiceTicket;
import cn.ronghuanet.crm.service.query.CrmServiceTicketQuery;
import cn.ronghuanet.crm.service.service.CrmServiceTicketService;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "CRM-售后工单")
@RestController
@RequestMapping("/crm/api/service-ticket")
@RequiredArgsConstructor
public class CrmServiceTicketController {

    private final CrmServiceTicketService ticketService;

    @Operation(summary = "工单分页")
    @RequiresPermission("crm:service:list")
    @GetMapping("/page")
    public R<PageResult<CrmServiceTicket>> page(CrmServiceTicketQuery query) {
        return R.ok(ticketService.page(query));
    }

    @Operation(summary = "工单详情")
    @RequiresPermission("crm:service:list")
    @GetMapping("/{id}")
    public R<CrmServiceTicket> get(@PathVariable Long id) {
        return R.ok(ticketService.get(id));
    }

    @Operation(summary = "新增工单")
    @RequiresPermission("crm:service:create")
    @PostMapping
    public R<Long> create(@RequestBody CrmServiceTicket ticket) {
        return R.ok(ticketService.create(ticket));
    }

    @Operation(summary = "修改工单")
    @RequiresPermission("crm:service:update")
    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @RequestBody CrmServiceTicket ticket) {
        ticketService.update(id, ticket);
        return R.ok();
    }

    @Operation(summary = "完成工单并触发复购商机")
    @RequiresPermission("crm:service:complete")
    @PostMapping("/{id}/complete")
    public R<Long> complete(@PathVariable Long id,
                            @RequestParam(required = false) Integer satisfactionScore) {
        return R.ok(ticketService.complete(id, satisfactionScore));
    }

    @Operation(summary = "删除工单")
    @RequiresPermission("crm:service:update")
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        ticketService.delete(id);
        return R.ok();
    }
}
