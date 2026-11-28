package cn.ronghuanet.hr.attendance.controller;

import cn.ronghuanet.hr.attendance.domain.HrAttendance;
import cn.ronghuanet.hr.attendance.query.HrAttendanceQuery;
import cn.ronghuanet.hr.attendance.service.HrAttendanceService;
import cn.ronghuanet.auth.security.annotation.RequiresPermission;
import cn.ronghuanet.basic.PageResult;
import cn.ronghuanet.basic.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "HR-考勤")
@RestController
@RequestMapping("/hr/api/attendance")
@RequiredArgsConstructor
public class HrAttendanceController {

    private final HrAttendanceService service;

    @Operation(summary = "考勤分页")
    @RequiresPermission("hr:attendance:list")
    @GetMapping("/page")
    public R<PageResult<HrAttendance>> page(HrAttendanceQuery query) {
        return R.ok(service.page(query));
    }

    @Operation(summary = "考勤详情")
    @RequiresPermission("hr:attendance:list")
    @GetMapping("/{id}")
    public R<HrAttendance> get(@PathVariable Long id) {
        return R.ok(service.getById(id));
    }

    @Operation(summary = "新增考勤")
    @RequiresPermission("hr:attendance:create")
    @PostMapping
    public R<Long> create(@RequestBody HrAttendance entity) {
        return R.ok(service.insert(entity));
    }

    @Operation(summary = "修改考勤")
    @RequiresPermission("hr:attendance:update")
    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @RequestBody HrAttendance entity) {
        entity.setId(id);
        service.update(entity);
        return R.ok();
    }
}
