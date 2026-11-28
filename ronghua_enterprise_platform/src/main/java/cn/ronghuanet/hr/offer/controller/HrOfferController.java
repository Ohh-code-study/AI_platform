package cn.ronghuanet.hr.offer.controller;

import cn.ronghuanet.hr.offer.domain.HrOffer;
import cn.ronghuanet.hr.offer.query.HrOfferQuery;
import cn.ronghuanet.hr.offer.service.HrOfferService;
import cn.ronghuanet.auth.security.annotation.RequiresPermission;
import cn.ronghuanet.basic.PageResult;
import cn.ronghuanet.basic.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "HR-Offer")
@RestController
@RequestMapping("/hr/api/recruitment/offer")
@RequiredArgsConstructor
public class HrOfferController {

    private final HrOfferService service;

    @Operation(summary = "Offer分页")
    @RequiresPermission("hr:offer:list")
    @GetMapping("/page")
    public R<PageResult<HrOffer>> page(HrOfferQuery query) {
        return R.ok(service.page(query));
    }

    @Operation(summary = "Offer详情")
    @RequiresPermission("hr:offer:list")
    @GetMapping("/{id}")
    public R<HrOffer> get(@PathVariable Long id) {
        return R.ok(service.getById(id));
    }

    @Operation(summary = "Offer 入职")
    @RequiresPermission("hr:offer:update")
    @PostMapping("/{id}/onboard")
    public R<Long> onboard(@PathVariable Long id) {
        return R.ok(service.onboard(id));
    }

    @Operation(summary = "新增Offer")
    @RequiresPermission("hr:offer:create")
    @PostMapping
    public R<Long> create(@RequestBody HrOffer entity) {
        return R.ok(service.insert(entity));
    }

    @Operation(summary = "修改Offer")
    @RequiresPermission("hr:offer:update")
    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @RequestBody HrOffer entity) {
        entity.setId(id);
        service.update(entity);
        return R.ok();
    }
}
