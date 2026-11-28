package cn.ronghuanet.crm.customer.controller;

import cn.ronghuanet.crm.common.PageResult;
import cn.ronghuanet.crm.common.R;
import cn.ronghuanet.crm.common.security.annotation.RequiresPermission;
import cn.ronghuanet.crm.customer.domain.CrmCustomer;
import cn.ronghuanet.crm.customer.query.CrmCustomerQuery;
import cn.ronghuanet.crm.customer.service.CrmCustomerService;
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

@Tag(name = "CRM-客户")
@RestController
@RequestMapping("/crm/api/customer")
@RequiredArgsConstructor
public class CrmCustomerController {

    private final CrmCustomerService customerService;

    @Operation(summary = "客户分页")
    @RequiresPermission("crm:customer:list")
    @GetMapping("/page")
    public R<PageResult<CrmCustomer>> page(CrmCustomerQuery query) {
        return R.ok(customerService.page(query));
    }

    @Operation(summary = "客户选项")
    @RequiresPermission("crm:customer:list")
    @GetMapping("/options")
    public R<List<CrmCustomer>> options() {
        return R.ok(customerService.options());
    }

    @Operation(summary = "客户详情")
    @RequiresPermission("crm:customer:list")
    @GetMapping("/{id}")
    public R<CrmCustomer> get(@PathVariable Long id) {
        return R.ok(customerService.get(id));
    }

    @Operation(summary = "新增客户")
    @RequiresPermission("crm:customer:create")
    @PostMapping
    public R<Long> create(@RequestBody CrmCustomer customer) {
        return R.ok(customerService.create(customer));
    }

    @Operation(summary = "修改客户")
    @RequiresPermission("crm:customer:update")
    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @RequestBody CrmCustomer customer) {
        customerService.update(id, customer);
        return R.ok();
    }

    @Operation(summary = "删除客户")
    @RequiresPermission("crm:customer:delete")
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        customerService.delete(id);
        return R.ok();
    }
}
