package cn.ronghuanet.crm.customer.service;

import cn.ronghuanet.crm.common.BusinessException;
import cn.ronghuanet.crm.common.PageResult;
import cn.ronghuanet.crm.common.R;
import cn.ronghuanet.crm.common.context.UserContext;
import cn.ronghuanet.crm.common.security.PermissionService;
import cn.ronghuanet.crm.common.util.SnowflakeIdGenerator;
import cn.ronghuanet.crm.customer.domain.CrmCustomer;
import cn.ronghuanet.crm.customer.mapper.CrmCustomerMapper;
import cn.ronghuanet.crm.customer.query.CrmCustomerQuery;
import cn.ronghuanet.crm.lead.mapper.OrgScopeMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CrmCustomerService {

    private final CrmCustomerMapper customerMapper;
    private final OrgScopeMapper orgScopeMapper;
    private final PermissionService permissionService;
    private final SnowflakeIdGenerator idGenerator;

    @Value("${crm.app-id:6}")
    private Long appId;

    public PageResult<CrmCustomer> page(CrmCustomerQuery query) {
        Long tenantId = requireTenant();
        Long userId = UserContext.currentUserId();
        int dataScope = permissionService.getDataScope(userId, appId);
        Long deptId = orgScopeMapper.selectUserDeptId(userId, tenantId);
        List<Long> deptIds = dataScope == 3 && deptId != null
                ? orgScopeMapper.selectDeptAndChildIds(tenantId, deptId)
                : List.of();
        List<CrmCustomer> list = customerMapper.selectPage(query, tenantId, userId, dataScope, deptId, deptIds);
        long total = customerMapper.count(query, tenantId, userId, dataScope, deptId, deptIds);
        return PageResult.of(list, total);
    }

    public CrmCustomer get(Long id) {
        CrmCustomer customer = customerMapper.selectById(id, requireTenant());
        if (customer == null) {
            throw new BusinessException(R.NOT_FOUND_CODE, "客户不存在");
        }
        return customer;
    }

    @Transactional(rollbackFor = Exception.class)
    public Long create(CrmCustomer customer) {
        Long tenantId = requireTenant();
        Long userId = UserContext.currentUserId();
        if (!StringUtils.hasText(customer.getName())) {
            throw new BusinessException("客户名称不能为空");
        }
        Long customerId = idGenerator.nextId();
        Long orgUserId = idGenerator.nextId();
        customerMapper.insertOrgUser(orgUserId, "cust_" + customerId, customer.getName(),
                customer.getPhone(), customer.getEmail());
        customerMapper.insertOrgCustomer(customerId, orgUserId, customer.getGender(), customer.getCity());
        customerMapper.insertExt(idGenerator.nextId(), tenantId, customerId,
                customer.getOwnerId() != null ? customer.getOwnerId() : userId,
                customer.getOwnerId() != null ? customer.getDeptId() : orgScopeMapper.selectUserDeptId(userId, tenantId),
                customer.getTags(), StringUtils.hasText(customer.getPoolStatus()) ? customer.getPoolStatus() : "PRIVATE",
                customer.getCreditLimit(), customer.getPaymentTerms(), customer.getRemark());
        return customerId;
    }

    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, CrmCustomer customer) {
        Long tenantId = requireTenant();
        CrmCustomer existing = customerMapper.selectById(id, tenantId);
        if (existing == null) {
            throw new BusinessException(R.NOT_FOUND_CODE, "客户不存在");
        }
        customerMapper.updateOrgUser(existing.getUserId(), customer.getName(),
                customer.getPhone(), customer.getEmail());
        customerMapper.updateOrgCustomer(id, customer.getGender(), customer.getCity());
        customerMapper.updateExt(id, tenantId, customer.getOwnerId(), customer.getDeptId(),
                customer.getTags(), customer.getCreditLimit(), customer.getPaymentTerms(), customer.getRemark());
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        int rows = customerMapper.deleteExt(id, requireTenant());
        if (rows == 0) {
            throw new BusinessException(R.NOT_FOUND_CODE, "客户不存在");
        }
    }

    public List<CrmCustomer> options() {
        CrmCustomerQuery query = new CrmCustomerQuery();
        query.setPageSize(200);
        return page(query).getList();
    }

    private Long requireTenant() {
        Long tenantId = UserContext.currentTenantId();
        if (tenantId == null || tenantId == 0L) {
            throw new BusinessException(R.FORBIDDEN_CODE, "CRM 只支持企业租户");
        }
        return tenantId;
    }
}
