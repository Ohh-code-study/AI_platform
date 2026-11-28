package cn.ronghuanet.crm.contract.controller;

import cn.ronghuanet.crm.common.PageResult;
import cn.ronghuanet.crm.common.R;
import cn.ronghuanet.crm.common.security.annotation.RequiresPermission;
import cn.ronghuanet.crm.contract.domain.CrmContract;
import cn.ronghuanet.crm.contract.query.CrmContractQuery;
import cn.ronghuanet.crm.contract.service.CrmContractService;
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

@Tag(name = "CRM-合同")
@RestController
@RequestMapping("/crm/api/contract")
@RequiredArgsConstructor
public class CrmContractController {

    private final CrmContractService contractService;

    @Operation(summary = "合同分页")
    @RequiresPermission("crm:contract:list")
    @GetMapping("/page")
    public R<PageResult<CrmContract>> page(CrmContractQuery query) {
        return R.ok(contractService.page(query));
    }

    @Operation(summary = "合同详情")
    @RequiresPermission("crm:contract:list")
    @GetMapping("/{id}")
    public R<CrmContract> get(@PathVariable Long id) {
        return R.ok(contractService.get(id));
    }

    @Operation(summary = "新增合同")
    @RequiresPermission("crm:contract:create")
    @PostMapping
    public R<Long> create(@RequestBody CrmContract contract) {
        return R.ok(contractService.create(contract));
    }

    @Operation(summary = "修改合同")
    @RequiresPermission("crm:contract:update")
    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @RequestBody CrmContract contract) {
        contractService.update(id, contract);
        return R.ok();
    }

    @Operation(summary = "合同生效，幂等生成销售订单")
    @RequiresPermission("crm:contract:sign")
    @PostMapping("/{id}/sign")
    public R<Long> sign(@PathVariable Long id) {
        return R.ok(contractService.sign(id));
    }

    @Operation(summary = "删除合同")
    @RequiresPermission("crm:contract:delete")
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        contractService.delete(id);
        return R.ok();
    }
}
