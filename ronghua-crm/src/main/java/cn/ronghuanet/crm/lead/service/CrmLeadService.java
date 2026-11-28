package cn.ronghuanet.crm.lead.service;

import cn.ronghuanet.crm.common.BusinessException;
import cn.ronghuanet.crm.common.PageResult;
import cn.ronghuanet.crm.common.R;
import cn.ronghuanet.crm.common.context.UserContext;
import cn.ronghuanet.crm.common.security.PermissionService;
import cn.ronghuanet.crm.common.util.SnowflakeIdGenerator;
import cn.ronghuanet.crm.customer.domain.CrmCustomer;
import cn.ronghuanet.crm.customer.service.CrmCustomerService;
import cn.ronghuanet.crm.opportunity.domain.CrmOpportunity;
import cn.ronghuanet.crm.opportunity.service.CrmOpportunityService;
import cn.ronghuanet.crm.lead.domain.CrmLead;
import cn.ronghuanet.crm.lead.mapper.CrmLeadMapper;
import cn.ronghuanet.crm.lead.mapper.OrgScopeMapper;
import cn.ronghuanet.crm.lead.query.CrmLeadQuery;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CrmLeadService {

    private final CrmLeadMapper leadMapper;
    private final OrgScopeMapper orgScopeMapper;
    private final PermissionService permissionService;
    private final SnowflakeIdGenerator idGenerator;
    private final CrmCustomerService customerService;
    private final CrmOpportunityService opportunityService;

    @Value("${crm.app-id:6}")
    private Long appId;

    public PageResult<CrmLead> page(CrmLeadQuery query) {
        Long tenantId = requireTenant();
        Long userId = UserContext.currentUserId();
        int dataScope = permissionService.getDataScope(userId, appId);
        Long deptId = orgScopeMapper.selectUserDeptId(userId, tenantId);
        List<Long> deptIds = dataScope == 3 && deptId != null
                ? orgScopeMapper.selectDeptAndChildIds(tenantId, deptId)
                : List.of();

        String scope = query.getScope();
        if (!List.of("my", "pool", "unassigned", "all").contains(scope)) {
            query.setScope("my");
        }
        List<CrmLead> list = leadMapper.selectPage(query, tenantId, userId, dataScope, deptId, deptIds);
        list.forEach(this::fillPhone);
        long total = leadMapper.count(query, tenantId, userId, dataScope, deptId, deptIds);
        return PageResult.of(list, total);
    }

    public CrmLead get(Long id) {
        CrmLead lead = leadMapper.selectById(id, requireTenant());
        if (lead == null) {
            throw new BusinessException(R.NOT_FOUND_CODE, "线索不存在");
        }
        fillPhone(lead);
        return lead;
    }

    @Transactional(rollbackFor = Exception.class)
    public Long create(CrmLead lead) {
        Long tenantId = requireTenant();
        Long userId = UserContext.currentUserId();
        if (!StringUtils.hasText(lead.getName())) {
            throw new BusinessException("线索名称不能为空");
        }
        lead.setId(idGenerator.nextId());
        lead.setTenantId(tenantId);
        lead.setOwnerId(userId);
        lead.setDeptId(orgScopeMapper.selectUserDeptId(userId, tenantId));
        lead.setStatus(StringUtils.hasText(lead.getStatus()) ? lead.getStatus() : "NEW");
        lead.setSource(StringUtils.hasText(lead.getSource()) ? lead.getSource() : "MANUAL");
        lead.setInPool(0);
        lead.setScore(lead.getScore() == null ? 0 : lead.getScore());
        lead.setCreateBy(userId);
        lead.setUpdateBy(userId);
        applyPhone(lead);
        leadMapper.insert(lead);
        return lead.getId();
    }

    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, CrmLead lead) {
        Long tenantId = requireTenant();
        CrmLead existing = leadMapper.selectById(id, tenantId);
        if (existing == null) {
            throw new BusinessException(R.NOT_FOUND_CODE, "线索不存在");
        }
        lead.setId(id);
        lead.setTenantId(tenantId);
        lead.setUpdateBy(UserContext.currentUserId());
        applyPhone(lead);
        int rows = leadMapper.update(lead);
        if (rows == 0) {
            throw new BusinessException("线索更新失败");
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        int rows = leadMapper.deleteById(id, requireTenant());
        if (rows == 0) {
            throw new BusinessException(R.NOT_FOUND_CODE, "线索不存在");
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void assign(Long id, Long ownerId) {
        if (ownerId == null) {
            throw new BusinessException("请选择负责人");
        }
        Long tenantId = requireTenant();
        Long deptId = orgScopeMapper.selectUserDeptId(ownerId, tenantId);
        int rows = leadMapper.assign(id, tenantId, ownerId, deptId, UserContext.currentUserId());
        if (rows == 0) {
            throw new BusinessException(R.NOT_FOUND_CODE, "线索不存在");
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public void toPool(Long id) {
        int rows = leadMapper.toPool(id, requireTenant(), UserContext.currentUserId());
        if (rows == 0) {
            throw new BusinessException(R.NOT_FOUND_CODE, "线索不存在");
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public Long convert(Long id) {
        Long tenantId = requireTenant();
        Long userId = UserContext.currentUserId();
        CrmLead lead = leadMapper.selectById(id, tenantId);
        if (lead == null) {
            throw new BusinessException(R.NOT_FOUND_CODE, "线索不存在");
        }
        if ("CONVERTED".equals(lead.getStatus()) && lead.getOpportunityId() != null) {
            return lead.getOpportunityId();
        }
        CrmCustomer customer = new CrmCustomer();
        customer.setName(lead.getName());
        customer.setPhone(lead.getPhone());
        customer.setEmail(lead.getEmail());
        customer.setOwnerId(userId);
        customer.setRemark("由线索转化生成");
        Long customerId = customerService.create(customer);

        CrmOpportunity opportunity = new CrmOpportunity();
        opportunity.setCustomerId(customerId);
        opportunity.setName(lead.getName() + "商机");
        opportunity.setStage("INIT");
        opportunity.setAmount(lead.getBudgetAmount() == null ? java.math.BigDecimal.ZERO : lead.getBudgetAmount());
        opportunity.setWinRate(0);
        opportunity.setRemark("由线索转化生成，线索：" + lead.getName());
        Long opportunityId = opportunityService.create(opportunity);

        leadMapper.convert(id, tenantId, customerId, opportunityId, userId);
        return opportunityId;
    }

    @Transactional(rollbackFor = Exception.class)
    public void claim(Long id) {
        Long tenantId = requireTenant();
        Long userId = UserContext.currentUserId();
        Long deptId = orgScopeMapper.selectUserDeptId(userId, tenantId);
        int rows = leadMapper.claim(id, tenantId, userId, deptId, LocalDateTime.now().plusDays(7));
        if (rows == 0) {
            throw new BusinessException("线索已被领取或不在公海");
        }
    }

    private void applyPhone(CrmLead lead) {
        if (StringUtils.hasText(lead.getPhone())) {
            lead.setPhoneEnc(lead.getPhone().getBytes(StandardCharsets.UTF_8));
            lead.setPhoneHash(sha256(lead.getPhone()));
        }
    }

    private void fillPhone(CrmLead lead) {
        if (lead.getPhoneEnc() != null) {
            lead.setPhone(new String(lead.getPhoneEnc(), StandardCharsets.UTF_8));
        }
    }

    private String sha256(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(value.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            return null;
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
