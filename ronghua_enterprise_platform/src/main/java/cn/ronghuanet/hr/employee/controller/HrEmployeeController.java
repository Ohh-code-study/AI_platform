package cn.ronghuanet.hr.employee.controller;

import cn.ronghuanet.hr.employee.domain.HrEmployee;
import cn.ronghuanet.hr.employee.query.HrEmployeeQuery;
import cn.ronghuanet.hr.employee.service.HrEmployeeService;
import cn.ronghuanet.auth.security.annotation.RequiresPermission;
import cn.ronghuanet.basic.PageResult;
import cn.ronghuanet.basic.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "HR-员工")
@RestController
@RequestMapping("/hr/api/employee")
@RequiredArgsConstructor
public class HrEmployeeController {

    private final HrEmployeeService service;

    @Operation(summary = "员工分页")
    @RequiresPermission("hr:employee:list")
    @GetMapping("/page")
    public R<PageResult<HrEmployee>> page(HrEmployeeQuery query) {
        return R.ok(service.page(query));
    }

    @Operation(summary = "员工详情")
    @RequiresPermission("hr:employee:list")
    @GetMapping("/{id}")
    public R<HrEmployee> get(@PathVariable Long id) {
        return R.ok(service.getById(id));
    }

    @Operation(summary = "新增员工")
    @RequiresPermission("hr:employee:create")
    @PostMapping
    public R<Long> create(@RequestBody HrEmployee entity) {
        return R.ok(service.insert(entity));
    }

    @Operation(summary = "修改员工")
    @RequiresPermission("hr:employee:update")
    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @RequestBody HrEmployee entity) {
        entity.setId(id);
        service.update(entity);
        return R.ok();
    }

    @Operation(summary = "删除员工")
    @RequiresPermission("hr:employee:delete")
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        service.deleteById(id);
        return R.ok();
    }
}
