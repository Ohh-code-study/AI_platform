package cn.ronghuanet.crm.order.controller;

import cn.ronghuanet.crm.common.PageResult;
import cn.ronghuanet.crm.common.R;
import cn.ronghuanet.crm.common.security.annotation.RequiresPermission;
import cn.ronghuanet.crm.order.domain.CrmSalesOrder;
import cn.ronghuanet.crm.order.domain.CrmSalesOrderLine;
import cn.ronghuanet.crm.order.service.CrmSalesOrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "CRM-订单")
@RestController
@RequestMapping("/crm/api/order")
@RequiredArgsConstructor
public class CrmSalesOrderController {

    private final CrmSalesOrderService orderService;

    @Operation(summary = "订单分页")
    @RequiresPermission("crm:order:list")
    @GetMapping("/page")
    public R<PageResult<CrmSalesOrder>> page(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status) {
        return R.ok(orderService.page(pageNum, pageSize, keyword, status));
    }

    @Operation(summary = "订单详情")
    @RequiresPermission("crm:order:list")
    @GetMapping("/{id}")
    public R<CrmSalesOrder> get(@PathVariable Long id) {
        return R.ok(orderService.get(id));
    }

    @Operation(summary = "订单行（产品快照）")
    @RequiresPermission("crm:order:list")
    @GetMapping("/{id}/lines")
    public R<List<CrmSalesOrderLine>> lines(@PathVariable Long id) {
        return R.ok(orderService.lines(id));
    }
}
