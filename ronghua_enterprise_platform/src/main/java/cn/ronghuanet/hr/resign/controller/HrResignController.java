package cn.ronghuanet.hr.resign.controller;

import cn.ronghuanet.hr.resign.domain.HrResign;
import cn.ronghuanet.hr.resign.query.HrResignQuery;
import cn.ronghuanet.hr.resign.service.HrResignService;
import cn.ronghuanet.auth.security.annotation.RequiresPermission;
import cn.ronghuanet.basic.PageResult;
import cn.ronghuanet.basic.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "HR-离职")
@RestController
@RequestMapping("/hr/api/resign")
@RequiredArgsConstructor
public class HrResignController {

    private final HrResignService service;

    @Operation(summary = "离职分页")
    @RequiresPermission("hr:resign:list")
    @GetMapping("/page")
    public R<PageResult<HrResign>> page(HrResignQuery query) {
        return R.ok(service.page(query));
    }

    @Operation(summary = "离职详情")
    @RequiresPermission("hr:resign:list")
    @GetMapping("/{id}")
    public R<HrResign> get(@PathVariable Long id) {
        return R.ok(service.getById(id));
    }

    @Operation(summary = "新增离职")
    @RequiresPermission("hr:resign:create")
    @PostMapping
    public R<Long> create(@RequestBody HrResign entity) {
        return R.ok(service.insert(entity));
    }

    @Operation(summary = "修改离职")
    @RequiresPermission("hr:resign:update")
    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @RequestBody HrResign entity) {
        entity.setId(id);
        service.update(entity);
        return R.ok();
    }

    @Operation(summary = "审批resign")
    @RequiresPermission("hr:resign:approve")
    @PostMapping("/{id}/approve")
    public R<Void> approve(@PathVariable Long id,
                           @RequestParam String status,
                           @RequestParam(required = false) String remark) {
        service.approve(id, status, remark);
        return R.ok();
    }

    @Operation(summary = "删除离职")
    @RequiresPermission("hr:resign:update")
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        service.deleteById(id);
        return R.ok();
    }
}
