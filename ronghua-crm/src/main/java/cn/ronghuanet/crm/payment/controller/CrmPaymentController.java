package cn.ronghuanet.crm.payment.controller;

import cn.ronghuanet.crm.common.PageResult;
import cn.ronghuanet.crm.common.R;
import cn.ronghuanet.crm.common.security.annotation.RequiresPermission;
import cn.ronghuanet.crm.payment.domain.CrmPayment;
import cn.ronghuanet.crm.payment.domain.CrmPaymentPlan;
import cn.ronghuanet.crm.payment.service.CrmPaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@Tag(name = "CRM-回款")
@RestController
@RequestMapping("/crm/api/payment")
@RequiredArgsConstructor
public class CrmPaymentController {

    private final CrmPaymentService paymentService;

    @Operation(summary = "合同回款计划")
    @RequiresPermission("crm:payment:list")
    @GetMapping("/plans")
    public R<List<CrmPaymentPlan>> plans(@RequestParam Long contractId) {
        return R.ok(paymentService.plans(contractId));
    }

    @Operation(summary = "逾期回款计划")
    @RequiresPermission("crm:payment:list")
    @GetMapping("/overdue")
    public R<List<CrmPaymentPlan>> overdue() {
        return R.ok(paymentService.overdue());
    }

    @Operation(summary = "回款记录分页")
    @RequiresPermission("crm:payment:list")
    @GetMapping("/page")
    public R<PageResult<CrmPayment>> page(
            @RequestParam(required = false) Long contractId,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        return R.ok(paymentService.page(contractId, pageNum, pageSize));
    }

    @Operation(summary = "登记回款")
    @RequiresPermission("crm:payment:create")
    @PostMapping("/register")
    public R<Long> register(@RequestBody CrmPayment payment) {
        return R.ok(paymentService.register(payment));
    }

    @Operation(summary = "合同回款汇总")
    @RequiresPermission("crm:payment:list")
    @GetMapping("/summary")
    public R<Map<String, Object>> summary(@RequestParam Long contractId) {
        return R.ok(paymentService.summary(contractId));
    }
}
