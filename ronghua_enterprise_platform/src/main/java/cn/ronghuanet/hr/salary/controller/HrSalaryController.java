package cn.ronghuanet.hr.salary.controller;

import cn.ronghuanet.hr.salary.domain.HrSalary;
import cn.ronghuanet.hr.salary.query.HrSalaryQuery;
import cn.ronghuanet.hr.salary.service.HrSalaryService;
import cn.ronghuanet.auth.security.annotation.RequiresPermission;
import cn.ronghuanet.basic.PageResult;
import cn.ronghuanet.basic.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "HR-工资单")
@RestController
@RequestMapping("/hr/api/salary")
@RequiredArgsConstructor
public class HrSalaryController {

    private final HrSalaryService service;

    @Operation(summary = "工资单分页")
    @RequiresPermission("hr:salary:list")
    @GetMapping("/page")
    public R<PageResult<HrSalary>> page(HrSalaryQuery query) {
        return R.ok(service.page(query));
    }

    @Operation(summary = "工资单详情")
    @RequiresPermission("hr:salary:list")
    @GetMapping("/{id}")
    public R<HrSalary> get(@PathVariable Long id) {
        return R.ok(service.getById(id));
    }

    @Operation(summary = "发放工资")
    @RequiresPermission("hr:salary:pay")
    @PostMapping("/{id}/pay")
    public R<Void> pay(@PathVariable Long id) {
        service.pay(id);
        return R.ok();
    }

    @Operation(summary = "新增工资单")
    @RequiresPermission("hr:salary:create")
    @PostMapping
    public R<Long> create(@RequestBody HrSalary entity) {
        return R.ok(service.insert(entity));
    }

    @Operation(summary = "修改工资单")
    @RequiresPermission("hr:salary:update")
    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @RequestBody HrSalary entity) {
        entity.setId(id);
        service.update(entity);
        return R.ok();
    }
}
