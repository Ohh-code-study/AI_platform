package cn.ronghuanet.hr.position.controller;

import cn.ronghuanet.hr.position.domain.HrPosition;
import cn.ronghuanet.hr.position.query.HrPositionQuery;
import cn.ronghuanet.hr.position.service.HrPositionService;
import cn.ronghuanet.auth.security.annotation.RequiresPermission;
import cn.ronghuanet.basic.PageResult;
import cn.ronghuanet.basic.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "HR-岗位")
@RestController
@RequestMapping("/hr/api/position")
@RequiredArgsConstructor
public class HrPositionController {

    private final HrPositionService service;

    @Operation(summary = "岗位分页")
    @RequiresPermission("hr:position:list")
    @GetMapping("/page")
    public R<PageResult<HrPosition>> page(HrPositionQuery query) {
        return R.ok(service.page(query));
    }

    @Operation(summary = "岗位详情")
    @RequiresPermission("hr:position:list")
    @GetMapping("/{id}")
    public R<HrPosition> get(@PathVariable Long id) {
        return R.ok(service.getById(id));
    }

    @Operation(summary = "新增岗位")
    @RequiresPermission("hr:position:create")
    @PostMapping
    public R<Long> create(@RequestBody HrPosition entity) {
        return R.ok(service.insert(entity));
    }

    @Operation(summary = "修改岗位")
    @RequiresPermission("hr:position:update")
    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @RequestBody HrPosition entity) {
        entity.setId(id);
        service.update(entity);
        return R.ok();
    }

    @Operation(summary = "删除岗位")
    @RequiresPermission("hr:position:delete")
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        service.deleteById(id);
        return R.ok();
    }
}
