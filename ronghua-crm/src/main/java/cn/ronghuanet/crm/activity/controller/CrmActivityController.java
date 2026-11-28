package cn.ronghuanet.crm.activity.controller;

import cn.ronghuanet.crm.activity.domain.CrmMarketingActivity;
import cn.ronghuanet.crm.activity.query.CrmActivityQuery;
import cn.ronghuanet.crm.activity.service.CrmActivityService;
import cn.ronghuanet.crm.common.PageResult;
import cn.ronghuanet.crm.common.R;
import cn.ronghuanet.crm.common.security.annotation.RequiresPermission;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@Tag(name = "CRM-市场活动")
@RestController
@RequestMapping("/crm/api/activity")
@RequiredArgsConstructor
public class CrmActivityController {

    private final CrmActivityService activityService;

    @Operation(summary = "活动分页")
    @RequiresPermission("crm:activity:list")
    @GetMapping("/page")
    public R<PageResult<CrmMarketingActivity>> page(CrmActivityQuery query) {
        return R.ok(activityService.page(query));
    }

    @Operation(summary = "活动详情")
    @RequiresPermission("crm:activity:list")
    @GetMapping("/{id}")
    public R<CrmMarketingActivity> get(@PathVariable Long id) {
        return R.ok(activityService.get(id));
    }

    @Operation(summary = "新增活动")
    @RequiresPermission("crm:activity:create")
    @PostMapping
    public R<Long> create(@RequestBody CrmMarketingActivity activity) {
        return R.ok(activityService.create(activity));
    }

    @Operation(summary = "修改活动")
    @RequiresPermission("crm:activity:update")
    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @RequestBody CrmMarketingActivity activity) {
        activityService.update(id, activity);
        return R.ok();
    }

    @Operation(summary = "删除活动")
    @RequiresPermission("crm:activity:delete")
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        activityService.delete(id);
        return R.ok();
    }

    @Operation(summary = "活动 ROI 统计")
    @RequiresPermission("crm:activity:stats")
    @GetMapping("/{id}/stats")
    public R<Map<String, Object>> stats(@PathVariable Long id) {
        return R.ok(activityService.stats(id));
    }
}
