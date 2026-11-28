package cn.ronghuanet.crm.opportunity.service;

import cn.ronghuanet.crm.common.BusinessException;
import cn.ronghuanet.crm.common.PageResult;
import cn.ronghuanet.crm.common.R;
import cn.ronghuanet.crm.common.context.UserContext;
import cn.ronghuanet.crm.common.util.SnowflakeIdGenerator;
import cn.ronghuanet.crm.contract.domain.CrmContract;
import cn.ronghuanet.crm.contract.mapper.CrmContractMapper;
import cn.ronghuanet.crm.lead.mapper.OrgScopeMapper;
import cn.ronghuanet.crm.opportunity.domain.CrmOpportunity;
import cn.ronghuanet.crm.opportunity.mapper.CrmOpportunityMapper;
import cn.ronghuanet.crm.opportunity.query.CrmOpportunityQuery;
import cn.ronghuanet.crm.payment.domain.CrmPaymentPlan;
import cn.ronghuanet.crm.payment.mapper.CrmPaymentPlanMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CrmOpportunityService {

    private final CrmOpportunityMapper opportunityMapper;
    private final CrmContractMapper contractMapper;
    private final CrmPaymentPlanMapper planMapper;
    private final OrgScopeMapper orgScopeMapper;
    private final SnowflakeIdGenerator idGenerator;

    public PageResult<CrmOpportunity> page(CrmOpportunityQuery query) {
        Long tenantId = requireTenant();
        List<CrmOpportunity> list = opportunityMapper.selectPage(query, tenantId);
        long total = opportunityMapper.count(query, tenantId);
        return PageResult.of(list, total);
    }

    public CrmOpportunity get(Long id) {
        CrmOpportunity opportunity = opportunityMapper.selectById(id, requireTenant());
        if (opportunity == null) {
            throw new BusinessException(R.NOT_FOUND_CODE, "商机不存在");
        }
        return opportunity;
    }

    @Transactional(rollbackFor = Exception.class)
    public Long create(CrmOpportunity opportunity) {
        Long tenantId = requireTenant();
        Long userId = UserContext.currentUserId();
        if (opportunity.getCustomerId() == null || !StringUtils.hasText(opportunity.getName())) {
            throw new BusinessException("客户和商机名称不能为空");
        }
        opportunity.setId(idGenerator.nextId());
        opportunity.setTenantId(tenantId);
        opportunity.setOwnerId(userId);
        opportunity.setDeptId(orgScopeMapper.selectUserDeptId(userId, tenantId));
        opportunity.setStage(StringUtils.hasText(opportunity.getStage()) ? opportunity.getStage() : "INIT");
        opportunity.setAmount(opportunity.getAmount() == null ? BigDecimal.ZERO : opportunity.getAmount());
        opportunity.setCurrency(StringUtils.hasText(opportunity.getCurrency()) ? opportunity.getCurrency() : "CNY");
        opportunity.setWinRate(opportunity.getWinRate() == null ? 0 : opportunity.getWinRate());
        opportunityMapper.insert(opportunity);
        return opportunity.getId();
    }

    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, CrmOpportunity opportunity) {
        Long tenantId = requireTenant();
        CrmOpportunity existing = opportunityMapper.selectById(id, tenantId);
        if (existing == null) {
            throw new BusinessException(R.NOT_FOUND_CODE, "商机不存在");
        }
        opportunity.setId(id);
        opportunity.setTenantId(tenantId);
        opportunityMapper.update(opportunity);
    }

    @Transactional(rollbackFor = Exception.class)
    public Long win(Long id) {
        Long tenantId = requireTenant();
        CrmOpportunity opportunity = opportunityMapper.selectById(id, tenantId);
        if (opportunity == null) {
            throw new BusinessException(R.NOT_FOUND_CODE, "商机不存在");
        }
        if ("WON".equals(opportunity.getStage()) && opportunity.getContractId() != null) {
            return opportunity.getContractId();
        }
        Long userId = UserContext.currentUserId();
        String suffix = String.valueOf(id).substring(Math.max(0, String.valueOf(id).length() - 6));
        String day = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);

        CrmContract contract = new CrmContract();
        contract.setId(idGenerator.nextId());
        contract.setTenantId(tenantId);
        contract.setContractNo("HT-" + day + "-" + suffix);
        contract.setName(opportunity.getName() + "合同");
        contract.setCustomerId(opportunity.getCustomerId());
        contract.setOpportunityId(opportunity.getId());
        contract.setAmount(opportunity.getAmount() == null ? BigDecimal.ZERO : opportunity.getAmount());
        contract.setCurrency(opportunity.getCurrency());
        contract.setStatus("DRAFT");
        contract.setOwnerId(userId);
        contract.setDeptId(orgScopeMapper.selectUserDeptId(userId, tenantId));
        contract.setRemark("由商机赢单自动生成");
        contractMapper.insert(contract);

        CrmPaymentPlan plan = new CrmPaymentPlan();
        plan.setId(idGenerator.nextId());
        plan.setTenantId(tenantId);
        plan.setContractId(contract.getId());
        plan.setPeriodNo(1);
        plan.setPlanAmount(contract.getAmount());
        plan.setPlanDate(LocalDate.now().plusDays(30));
        plan.setStatus(0);
        plan.setRemark("签约后 30 天一次性回款");
        planMapper.insert(plan);

        opportunityMapper.win(id, tenantId, contract.getId());
        return contract.getId();
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        int rows = opportunityMapper.deleteById(id, requireTenant());
        if (rows == 0) {
            throw new BusinessException(R.NOT_FOUND_CODE, "商机不存在");
        }
    }

    private Long requireTenant() {
        Long tenantId = UserContext.currentTenantId();
        if (tenantId == null || tenantId == 0L) {
            throw new BusinessException(R.FORBIDDEN_CODE, "CRM 只支持企业租户");
        }
        return tenantId;
    }
}
