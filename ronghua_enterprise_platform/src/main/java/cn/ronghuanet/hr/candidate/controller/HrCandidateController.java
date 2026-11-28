package cn.ronghuanet.hr.candidate.controller;

import cn.ronghuanet.hr.candidate.domain.HrCandidate;
import cn.ronghuanet.hr.candidate.query.HrCandidateQuery;
import cn.ronghuanet.hr.candidate.service.HrCandidateService;
import cn.ronghuanet.auth.security.annotation.RequiresPermission;
import cn.ronghuanet.basic.PageResult;
import cn.ronghuanet.basic.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDate;

@Tag(name = "HR-候选人")
@RestController
@RequestMapping("/hr/api/recruitment/candidate")
@RequiredArgsConstructor
public class HrCandidateController {

    private final HrCandidateService service;

    @Operation(summary = "候选人分页")
    @RequiresPermission("hr:candidate:list")
    @GetMapping("/page")
    public R<PageResult<HrCandidate>> page(HrCandidateQuery query) {
        return R.ok(service.page(query));
    }

    @Operation(summary = "候选人详情")
    @RequiresPermission("hr:candidate:list")
    @GetMapping("/{id}")
    public R<HrCandidate> get(@PathVariable Long id) {
        return R.ok(service.getById(id));
    }

    @Operation(summary = "候选人入职")
    @RequiresPermission("hr:candidate:update")
    @PostMapping("/{id}/onboard")
    public R<Long> onboard(@PathVariable Long id,
                           @RequestParam(required = false) Long deptId,
                           @RequestParam(required = false) Long positionId,
                           @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate entryDate,
                           @RequestParam(required = false) BigDecimal salary) {
        return R.ok(service.onboard(id, deptId, positionId, entryDate, salary));
    }

    @Operation(summary = "新增候选人")
    @RequiresPermission("hr:candidate:create")
    @PostMapping
    public R<Long> create(@RequestBody HrCandidate entity) {
        return R.ok(service.insert(entity));
    }

    @Operation(summary = "修改候选人")
    @RequiresPermission("hr:candidate:update")
    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @RequestBody HrCandidate entity) {
        entity.setId(id);
        service.update(entity);
        return R.ok();
    }

    @Operation(summary = "删除候选人")
    @RequiresPermission("hr:candidate:delete")
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        service.deleteById(id);
        return R.ok();
    }
}
