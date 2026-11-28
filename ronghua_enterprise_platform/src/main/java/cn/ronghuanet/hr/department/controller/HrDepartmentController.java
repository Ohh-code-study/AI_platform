package cn.ronghuanet.hr.department.controller;

import cn.ronghuanet.hr.department.domain.HrDepartment;
import cn.ronghuanet.hr.department.query.HrDepartmentQuery;
import cn.ronghuanet.hr.department.service.HrDepartmentService;
import cn.ronghuanet.auth.security.annotation.RequiresPermission;
import cn.ronghuanet.basic.PageResult;
import cn.ronghuanet.basic.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "HR-部门")
@RestController
@RequestMapping("/hr/api/department")
@RequiredArgsConstructor
public class HrDepartmentController {

    private final HrDepartmentService service;

    @Operation(summary = "部门树")
    @RequiresPermission("hr:department:list")
    @GetMapping("/tree")
    public R<List<HrDepartment>> tree() {
        return R.ok(service.tree());
    }

    @Operation(summary = "部门分页")
    @RequiresPermission("hr:department:list")
    @GetMapping("/page")
    public R<PageResult<HrDepartment>> page(HrDepartmentQuery query) {
        return R.ok(service.page(query));
    }

    @Operation(summary = "部门详情")
    @RequiresPermission("hr:department:list")
    @GetMapping("/{id}")
    public R<HrDepartment> get(@PathVariable Long id) {
        return R.ok(service.getById(id));
    }

    @Operation(summary = "新增部门")
    @RequiresPermission("hr:department:create")
    @PostMapping
    public R<Long> create(@RequestBody HrDepartment entity) {
        return R.ok(service.insert(entity));
    }

    @Operation(summary = "修改部门")
    @RequiresPermission("hr:department:update")
    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @RequestBody HrDepartment entity) {
        entity.setId(id);
        service.update(entity);
        return R.ok();
    }

    @Operation(summary = "删除部门")
    @RequiresPermission("hr:department:delete")
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        service.deleteById(id);
        return R.ok();
    }
}
