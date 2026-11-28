package cn.ronghuanet.hr.interview.controller;

import cn.ronghuanet.hr.interview.domain.HrInterview;
import cn.ronghuanet.hr.interview.query.HrInterviewQuery;
import cn.ronghuanet.hr.interview.service.HrInterviewService;
import cn.ronghuanet.auth.security.annotation.RequiresPermission;
import cn.ronghuanet.basic.PageResult;
import cn.ronghuanet.basic.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "HR-面试")
@RestController
@RequestMapping("/hr/api/recruitment/interview")
@RequiredArgsConstructor
public class HrInterviewController {

    private final HrInterviewService service;

    @Operation(summary = "面试分页")
    @RequiresPermission("hr:interview:list")
    @GetMapping("/page")
    public R<PageResult<HrInterview>> page(HrInterviewQuery query) {
        return R.ok(service.page(query));
    }

    @Operation(summary = "面试详情")
    @RequiresPermission("hr:interview:list")
    @GetMapping("/{id}")
    public R<HrInterview> get(@PathVariable Long id) {
        return R.ok(service.getById(id));
    }

    @Operation(summary = "新增面试")
    @RequiresPermission("hr:interview:create")
    @PostMapping
    public R<Long> create(@RequestBody HrInterview entity) {
        return R.ok(service.insert(entity));
    }

    @Operation(summary = "修改面试")
    @RequiresPermission("hr:interview:update")
    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @RequestBody HrInterview entity) {
        entity.setId(id);
        service.update(entity);
        return R.ok();
    }

    @Operation(summary = "删除面试")
    @RequiresPermission("hr:interview:delete")
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        service.deleteById(id);
        return R.ok();
    }
}
