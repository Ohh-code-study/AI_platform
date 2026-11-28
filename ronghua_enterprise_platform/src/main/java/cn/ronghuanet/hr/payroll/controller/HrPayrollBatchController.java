package cn.ronghuanet.hr.payroll.controller;

import cn.ronghuanet.hr.payroll.domain.HrPayrollBatch;
import cn.ronghuanet.hr.payroll.query.HrPayrollBatchQuery;
import cn.ronghuanet.hr.payroll.service.HrPayrollBatchService;
import cn.ronghuanet.auth.security.annotation.RequiresPermission;
import cn.ronghuanet.basic.PageResult;
import cn.ronghuanet.basic.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "HR-薪酬批次")
@RestController
@RequestMapping("/hr/api/payroll")
@RequiredArgsConstructor
public class HrPayrollBatchController {

    private final HrPayrollBatchService service;

    @Operation(summary = "薪酬批次分页")
    @RequiresPermission("hr:payroll:list")
    @GetMapping("/page")
    public R<PageResult<HrPayrollBatch>> page(HrPayrollBatchQuery query) {
        return R.ok(service.page(query));
    }

    @Operation(summary = "薪酬批次详情")
    @RequiresPermission("hr:payroll:list")
    @GetMapping("/{id}")
    public R<HrPayrollBatch> get(@PathVariable Long id) {
        return R.ok(service.getById(id));
    }

    @Operation(summary = "确认薪酬批次")
    @RequiresPermission("hr:payroll:confirm")
    @PostMapping("/{id}/confirm")
    public R<Void> confirm(@PathVariable Long id) {
        service.confirm(id);
        return R.ok();
    }

    @Operation(summary = "发放薪酬批次")
    @RequiresPermission("hr:payroll:pay")
    @PostMapping("/{id}/pay")
    public R<Void> pay(@PathVariable Long id) {
        service.pay(id);
        return R.ok();
    }

    @Operation(summary = "新增薪酬批次")
    @RequiresPermission("hr:payroll:create")
    @PostMapping
    public R<Long> create(@RequestBody HrPayrollBatch entity) {
        return R.ok(service.insert(entity));
    }

    @Operation(summary = "修改薪酬批次")
    @RequiresPermission("hr:payroll:update")
    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @RequestBody HrPayrollBatch entity) {
        entity.setId(id);
        service.update(entity);
        return R.ok();
    }
}
