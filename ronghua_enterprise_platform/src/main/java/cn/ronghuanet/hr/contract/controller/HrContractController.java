package cn.ronghuanet.hr.contract.controller;

import cn.ronghuanet.hr.contract.domain.HrContract;
import cn.ronghuanet.hr.contract.query.HrContractQuery;
import cn.ronghuanet.hr.contract.service.HrContractService;
import cn.ronghuanet.auth.security.annotation.RequiresPermission;
import cn.ronghuanet.basic.PageResult;
import cn.ronghuanet.basic.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "HR-合同")
@RestController
@RequestMapping("/hr/api/contract")
@RequiredArgsConstructor
public class HrContractController {

    private final HrContractService service;

    @Operation(summary = "合同分页")
    @RequiresPermission("hr:contract:list")
    @GetMapping("/page")
    public R<PageResult<HrContract>> page(HrContractQuery query) {
        return R.ok(service.page(query));
    }

    @Operation(summary = "合同详情")
    @RequiresPermission("hr:contract:list")
    @GetMapping("/{id}")
    public R<HrContract> get(@PathVariable Long id) {
        return R.ok(service.getById(id));
    }

    @Operation(summary = "新增合同")
    @RequiresPermission("hr:contract:create")
    @PostMapping
    public R<Long> create(@RequestBody HrContract entity) {
        return R.ok(service.insert(entity));
    }

    @Operation(summary = "修改合同")
    @RequiresPermission("hr:contract:update")
    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @RequestBody HrContract entity) {
        entity.setId(id);
        service.update(entity);
        return R.ok();
    }

    @Operation(summary = "删除合同")
    @RequiresPermission("hr:contract:delete")
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        service.deleteById(id);
        return R.ok();
    }
}
