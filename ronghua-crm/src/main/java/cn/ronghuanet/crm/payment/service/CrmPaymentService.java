package cn.ronghuanet.crm.payment.service;

import cn.ronghuanet.crm.common.BusinessException;
import cn.ronghuanet.crm.common.PageResult;
import cn.ronghuanet.crm.common.R;
import cn.ronghuanet.crm.common.context.UserContext;
import cn.ronghuanet.crm.common.util.SnowflakeIdGenerator;
import cn.ronghuanet.crm.contract.domain.CrmContract;
import cn.ronghuanet.crm.contract.mapper.CrmContractMapper;
import cn.ronghuanet.crm.payment.domain.CrmPayment;
import cn.ronghuanet.crm.payment.domain.CrmPaymentPlan;
import cn.ronghuanet.crm.payment.mapper.CrmPaymentMapper;
import cn.ronghuanet.crm.payment.mapper.CrmPaymentPlanMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CrmPaymentService {

    private final CrmPaymentPlanMapper planMapper;
    private final CrmPaymentMapper paymentMapper;
    private final CrmContractMapper contractMapper;
    private final SnowflakeIdGenerator idGenerator;

    public List<CrmPaymentPlan> plans(Long contractId) {
        return planMapper.selectByContract(requireTenant(), contractId);
    }

    public List<CrmPaymentPlan> overdue() {
        return planMapper.selectOverdue(requireTenant(), LocalDate.now());
    }

    public PageResult<CrmPayment> page(Long contractId, int pageNum, int pageSize) {
        Long tenantId = requireTenant();
        int size = Math.min(Math.max(pageSize, 1), 200);
        int offset = (Math.max(pageNum, 1) - 1) * size;
        List<CrmPayment> list = paymentMapper.selectPage(tenantId, contractId, offset, size);
        long total = paymentMapper.count(tenantId, contractId);
        return PageResult.of(list, total);
    }

    @Transactional(rollbackFor = Exception.class)
    public Long register(CrmPayment payment) {
        Long tenantId = requireTenant();
        if (payment.getContractId() == null || payment.getAmount() == null
                || payment.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("合同和回款金额不能为空");
        }
        String suffix = String.valueOf(idGenerator.nextId());
        payment.setId(Long.valueOf(suffix));
        payment.setTenantId(tenantId);
        payment.setPaymentNo("HK-" + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE)
                + "-" + suffix.substring(Math.max(0, suffix.length() - 6)));
        payment.setPaymentDate(payment.getPaymentDate() == null ? LocalDate.now() : payment.getPaymentDate());
        payment.setPaymentStatus("ALL_PAID");
        paymentMapper.insert(payment);

        if (payment.getPlanId() != null) {
            CrmPaymentPlan plan = planMapper.selectById(payment.getPlanId(), tenantId);
            if (plan != null) {
                BigDecimal paid = paymentMapper.sumByContract(tenantId, payment.getContractId());
                if (paid.compareTo(plan.getPlanAmount()) >= 0) {
                    planMapper.updateStatus(plan.getId(), tenantId, 2);
                }
            }
        }
        return payment.getId();
    }

    public Map<String, Object> summary(Long contractId) {
        Long tenantId = requireTenant();
        CrmContract contract = contractMapper.selectById(contractId, tenantId);
        BigDecimal total = contract == null || contract.getAmount() == null
                ? BigDecimal.ZERO : contract.getAmount();
        BigDecimal paid = paymentMapper.sumByContract(tenantId, contractId);
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("contractId", contractId);
        data.put("contractAmount", total);
        data.put("paidAmount", paid);
        data.put("remainingAmount", total.subtract(paid));
        data.put("plans", planMapper.selectByContract(tenantId, contractId));
        return data;
    }

    private Long requireTenant() {
        Long tenantId = UserContext.currentTenantId();
        if (tenantId == null || tenantId == 0L) {
            throw new BusinessException(R.FORBIDDEN_CODE, "CRM 只支持企业租户");
        }
        return tenantId;
    }
}
