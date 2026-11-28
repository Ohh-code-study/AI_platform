package cn.ronghuanet.hr.transfer.controller;

import cn.ronghuanet.hr.transfer.domain.HrTransfer;
import cn.ronghuanet.hr.transfer.query.HrTransferQuery;
import cn.ronghuanet.hr.transfer.service.HrTransferService;
import cn.ronghuanet.auth.security.annotation.RequiresPermission;
import cn.ronghuanet.basic.PageResult;
import cn.ronghuanet.basic.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "HR-异动")
@RestController
@RequestMapping("/hr/api/transfer")
@RequiredArgsConstructor
public class HrTransferController {

    private final HrTransferService service;

    @Operation(summary = "异动分页")
    @RequiresPermission("hr:transfer:list")
    @GetMapping("/page")
    public R<PageResult<HrTransfer>> page(HrTransferQuery query) {
        return R.ok(service.page(query));
    }

    @Operation(summary = "异动详情")
    @RequiresPermission("hr:transfer:list")
    @GetMapping("/{id}")
    public R<HrTransfer> get(@PathVariable Long id) {
        return R.ok(service.getById(id));
    }

    @Operation(summary = "新增异动")
    @RequiresPermission("hr:transfer:create")
    @PostMapping
    public R<Long> create(@RequestBody HrTransfer entity) {
        return R.ok(service.insert(entity));
    }

    @Operation(summary = "修改异动")
    @RequiresPermission("hr:transfer:update")
    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @RequestBody HrTransfer entity) {
        entity.setId(id);
        service.update(entity);
        return R.ok();
    }

    @Operation(summary = "审批transfer")
    @RequiresPermission("hr:transfer:approve")
    @PostMapping("/{id}/approve")
    public R<Void> approve(@PathVariable Long id,
                           @RequestParam String status,
                           @RequestParam(required = false) String remark) {
        service.approve(id, status, remark);
        return R.ok();
    }

    @Operation(summary = "删除异动")
    @RequiresPermission("hr:transfer:update")
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        service.deleteById(id);
        return R.ok();
    }
}
