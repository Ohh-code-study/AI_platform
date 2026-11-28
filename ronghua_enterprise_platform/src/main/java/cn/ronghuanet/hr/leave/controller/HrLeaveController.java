package cn.ronghuanet.hr.leave.controller;

import cn.ronghuanet.hr.leave.domain.HrLeave;
import cn.ronghuanet.hr.leave.query.HrLeaveQuery;
import cn.ronghuanet.hr.leave.service.HrLeaveService;
import cn.ronghuanet.auth.security.annotation.RequiresPermission;
import cn.ronghuanet.basic.PageResult;
import cn.ronghuanet.basic.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "HR-请假")
@RestController
@RequestMapping("/hr/api/leave")
@RequiredArgsConstructor
public class HrLeaveController {

    private final HrLeaveService service;

    @Operation(summary = "请假分页")
    @RequiresPermission("hr:leave:list")
    @GetMapping("/page")
    public R<PageResult<HrLeave>> page(HrLeaveQuery query) {
        return R.ok(service.page(query));
    }

    @Operation(summary = "请假详情")
    @RequiresPermission("hr:leave:list")
    @GetMapping("/{id}")
    public R<HrLeave> get(@PathVariable Long id) {
        return R.ok(service.getById(id));
    }

    @Operation(summary = "新增请假")
    @RequiresPermission("hr:leave:create")
    @PostMapping
    public R<Long> create(@RequestBody HrLeave entity) {
        return R.ok(service.insert(entity));
    }

    @Operation(summary = "修改请假")
    @RequiresPermission("hr:leave:update")
    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @RequestBody HrLeave entity) {
        entity.setId(id);
        service.update(entity);
        return R.ok();
    }

    @Operation(summary = "审批请假")
    @RequiresPermission("hr:leave:approve")
    @PostMapping("/{id}/approve")
    public R<Void> approve(@PathVariable Long id,
                           @RequestParam String status,
                           @RequestParam(required = false) String remark) {
        service.approve(id, status, remark);
        return R.ok();
    }

    @Operation(summary = "删除请假")
    @RequiresPermission("hr:leave:update")
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        service.deleteById(id);
        return R.ok();
    }
}
