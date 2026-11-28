package cn.ronghuanet.crm.product.controller;

import cn.ronghuanet.crm.common.PageResult;
import cn.ronghuanet.crm.common.R;
import cn.ronghuanet.crm.common.security.annotation.RequiresPermission;
import cn.ronghuanet.crm.product.domain.CrmProduct;
import cn.ronghuanet.crm.product.query.CrmProductQuery;
import cn.ronghuanet.crm.product.service.CrmProductService;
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

import java.util.List;

@Tag(name = "CRM-产品")
@RestController
@RequestMapping("/crm/api/product")
@RequiredArgsConstructor
public class CrmProductController {

    private final CrmProductService productService;

    @Operation(summary = "产品分页")
    @RequiresPermission("crm:product:list")
    @GetMapping("/page")
    public R<PageResult<CrmProduct>> page(CrmProductQuery query) {
        return R.ok(productService.page(query));
    }

    @Operation(summary = "产品选项")
    @RequiresPermission("crm:product:list")
    @GetMapping("/options")
    public R<List<CrmProduct>> options() {
        return R.ok(productService.options());
    }

    @Operation(summary = "产品详情")
    @RequiresPermission("crm:product:list")
    @GetMapping("/{id}")
    public R<CrmProduct> get(@PathVariable Long id) {
        return R.ok(productService.get(id));
    }

    @Operation(summary = "新增产品")
    @RequiresPermission("crm:product:create")
    @PostMapping
    public R<Long> create(@RequestBody CrmProduct product) {
        return R.ok(productService.create(product));
    }

    @Operation(summary = "修改产品")
    @RequiresPermission("crm:product:update")
    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @RequestBody CrmProduct product) {
        productService.update(id, product);
        return R.ok();
    }

    @Operation(summary = "删除产品")
    @RequiresPermission("crm:product:delete")
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        productService.delete(id);
        return R.ok();
    }
}
