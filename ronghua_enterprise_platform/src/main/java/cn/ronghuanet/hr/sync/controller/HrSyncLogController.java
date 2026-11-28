package cn.ronghuanet.hr.sync.controller;

import cn.ronghuanet.hr.sync.domain.HrSyncLog;
import cn.ronghuanet.hr.sync.query.HrSyncLogQuery;
import cn.ronghuanet.hr.sync.service.HrSyncLogService;
import cn.ronghuanet.auth.security.annotation.RequiresPermission;
import cn.ronghuanet.basic.PageResult;
import cn.ronghuanet.basic.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "HR-同步日志")
@RestController
@RequestMapping("/hr/api/sync")
@RequiredArgsConstructor
public class HrSyncLogController {

    private final HrSyncLogService service;

    @Operation(summary = "同步日志分页")
    @RequiresPermission("hr:sync:list")
    @GetMapping("/page")
    public R<PageResult<HrSyncLog>> page(HrSyncLogQuery query) {
        return R.ok(service.page(query));
    }

    @Operation(summary = "同步日志详情")
    @RequiresPermission("hr:sync:list")
    @GetMapping("/{id}")
    public R<HrSyncLog> get(@PathVariable Long id) {
        return R.ok(service.getById(id));
    }

    @Operation(summary = "手动全量同步")
    @RequiresPermission("hr:sync:retry")
    @PostMapping("/full")
    public R<HrSyncLog> fullSync() {
        return R.ok(service.fullSync());
    }

    @Operation(summary = "新增同步日志")
    @RequiresPermission("hr:sync:create")
    @PostMapping
    public R<Long> create(@RequestBody HrSyncLog entity) {
        return R.ok(service.insert(entity));
    }

    @Operation(summary = "修改同步日志")
    @RequiresPermission("hr:sync:update")
    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @RequestBody HrSyncLog entity) {
        entity.setId(id);
        service.update(entity);
        return R.ok();
    }
}
