package cn.ronghuanet.hr.leavebalance.controller;

import cn.ronghuanet.hr.leavebalance.domain.HrLeaveBalance;
import cn.ronghuanet.hr.leavebalance.query.HrLeaveBalanceQuery;
import cn.ronghuanet.hr.leavebalance.service.HrLeaveBalanceService;
import cn.ronghuanet.auth.security.annotation.RequiresPermission;
import cn.ronghuanet.basic.PageResult;
import cn.ronghuanet.basic.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "HR-假期余额")
@RestController
@RequestMapping("/hr/api/leave/balance")
@RequiredArgsConstructor
public class HrLeaveBalanceController {

    private final HrLeaveBalanceService service;

    @Operation(summary = "假期余额分页")
    @RequiresPermission("hr:leave:list")
    @GetMapping("/page")
    public R<PageResult<HrLeaveBalance>> page(HrLeaveBalanceQuery query) {
        return R.ok(service.page(query));
    }

    @Operation(summary = "假期余额详情")
    @RequiresPermission("hr:leave:list")
    @GetMapping("/{id}")
    public R<HrLeaveBalance> get(@PathVariable Long id) {
        return R.ok(service.getById(id));
    }

    @Operation(summary = "新增假期余额")
    @RequiresPermission("hr:leave:create")
    @PostMapping
    public R<Long> create(@RequestBody HrLeaveBalance entity) {
        return R.ok(service.insert(entity));
    }

    @Operation(summary = "修改假期余额")
    @RequiresPermission("hr:leave:update")
    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @RequestBody HrLeaveBalance entity) {
        entity.setId(id);
        service.update(entity);
        return R.ok();
    }
}
