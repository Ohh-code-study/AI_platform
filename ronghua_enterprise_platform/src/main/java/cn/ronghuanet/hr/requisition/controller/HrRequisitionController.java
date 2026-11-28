package cn.ronghuanet.hr.requisition.controller;

import cn.ronghuanet.hr.requisition.domain.HrRequisition;
import cn.ronghuanet.hr.requisition.query.HrRequisitionQuery;
import cn.ronghuanet.hr.requisition.service.HrRequisitionService;
import cn.ronghuanet.auth.security.annotation.RequiresPermission;
import cn.ronghuanet.basic.PageResult;
import cn.ronghuanet.basic.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "HR-招聘需求")
@RestController
@RequestMapping("/hr/api/recruitment/demand")
@RequiredArgsConstructor
public class HrRequisitionController {

    private final HrRequisitionService service;

    @Operation(summary = "招聘需求分页")
    @RequiresPermission("hr:recruitment:list")
    @GetMapping("/page")
    public R<PageResult<HrRequisition>> page(HrRequisitionQuery query) {
        return R.ok(service.page(query));
    }

    @Operation(summary = "招聘需求详情")
    @RequiresPermission("hr:recruitment:list")
    @GetMapping("/{id}")
    public R<HrRequisition> get(@PathVariable Long id) {
        return R.ok(service.getById(id));
    }

    @Operation(summary = "新增招聘需求")
    @RequiresPermission("hr:recruitment:create")
    @PostMapping
    public R<Long> create(@RequestBody HrRequisition entity) {
        return R.ok(service.insert(entity));
    }

    @Operation(summary = "修改招聘需求")
    @RequiresPermission("hr:recruitment:update")
    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @RequestBody HrRequisition entity) {
        entity.setId(id);
        service.update(entity);
        return R.ok();
    }

    @Operation(summary = "删除招聘需求")
    @RequiresPermission("hr:recruitment:delete")
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        service.deleteById(id);
        return R.ok();
    }
}
