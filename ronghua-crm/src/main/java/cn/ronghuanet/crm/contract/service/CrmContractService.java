package cn.ronghuanet.crm.contract.service;

import cn.ronghuanet.crm.common.BusinessException;
import cn.ronghuanet.crm.common.PageResult;
import cn.ronghuanet.crm.common.R;
import cn.ronghuanet.crm.common.context.UserContext;
import cn.ronghuanet.crm.common.util.SnowflakeIdGenerator;
import cn.ronghuanet.crm.contract.domain.CrmContract;
import cn.ronghuanet.crm.contract.mapper.CrmContractMapper;
import cn.ronghuanet.crm.contract.query.CrmContractQuery;
import cn.ronghuanet.crm.lead.mapper.OrgScopeMapper;
import cn.ronghuanet.crm.order.domain.CrmSalesOrder;
import cn.ronghuanet.crm.order.domain.CrmSalesOrderLine;
import cn.ronghuanet.crm.order.mapper.CrmSalesOrderLineMapper;
import cn.ronghuanet.crm.order.mapper.CrmSalesOrderMapper;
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
public class CrmContractService {

    private final CrmContractMapper contractMapper;
    private final CrmSalesOrderMapper orderMapper;
    private final CrmSalesOrderLineMapper orderLineMapper;
    private final OrgScopeMapper orgScopeMapper;
    private final SnowflakeIdGenerator idGenerator;

    public PageResult<CrmContract> page(CrmContractQuery query) {
        Long tenantId = requireTenant();
        List<CrmContract> list = contractMapper.selectPage(query, tenantId);
        long total = contractMapper.count(query, tenantId);
        return PageResult.of(list, total);
    }

    public CrmContract get(Long id) {
        CrmContract contract = contractMapper.selectById(id, requireTenant());
        if (contract == null) {
            throw new BusinessException(R.NOT_FOUND_CODE, "合同不存在");
        }
        return contract;
    }

    @Transactional(rollbackFor = Exception.class)
    public Long create(CrmContract contract) {
        Long tenantId = requireTenant();
        Long userId = UserContext.currentUserId();
        if (contract.getCustomerId() == null || !StringUtils.hasText(contract.getName())) {
            throw new BusinessException("客户和合同名称不能为空");
        }
        contract.setId(idGenerator.nextId());
        contract.setTenantId(tenantId);
        String suffix = String.valueOf(contract.getId()).substring(Math.max(0, String.valueOf(contract.getId()).length() - 6));
        contract.setContractNo(StringUtils.hasText(contract.getContractNo())
                ? contract.getContractNo()
                : "HT-" + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE) + "-" + suffix);
        contract.setAmount(contract.getAmount() == null ? BigDecimal.ZERO : contract.getAmount());
        contract.setCurrency(StringUtils.hasText(contract.getCurrency()) ? contract.getCurrency() : "CNY");
        contract.setStatus("DRAFT");
        contract.setOwnerId(userId);
        contract.setDeptId(orgScopeMapper.selectUserDeptId(userId, tenantId));
        contractMapper.insert(contract);
        return contract.getId();
    }

    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, CrmContract contract) {
        Long tenantId = requireTenant();
        CrmContract existing = contractMapper.selectById(id, tenantId);
        if (existing == null) {
            throw new BusinessException(R.NOT_FOUND_CODE, "合同不存在");
        }
        contract.setId(id);
        contract.setTenantId(tenantId);
        contractMapper.update(contract);
    }

    @Transactional(rollbackFor = Exception.class)
    public Long sign(Long id) {
        Long tenantId = requireTenant();
        CrmContract contract = contractMapper.selectById(id, tenantId);
        if (contract == null) {
            throw new BusinessException(R.NOT_FOUND_CODE, "合同不存在");
        }
        CrmSalesOrder existing = orderMapper.selectByContract(tenantId, id);
        if (existing != null) {
            return existing.getId();
        }
        Long userId = UserContext.currentUserId();
        CrmSalesOrder order = new CrmSalesOrder();
        order.setId(idGenerator.nextId());
        order.setTenantId(tenantId);
        String suffix = String.valueOf(order.getId()).substring(Math.max(0, String.valueOf(order.getId()).length() - 6));
        order.setOrderNo("SO-" + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE) + "-" + suffix);
        order.setContractId(contract.getId());
        order.setCustomerId(contract.getCustomerId());
        order.setOrderDate(LocalDate.now());
        order.setTotalAmount(contract.getAmount());
        order.setCurrency(contract.getCurrency());
        order.setStatus("CREATED");
        order.setOwnerId(userId);
        order.setDeptId(orgScopeMapper.selectUserDeptId(userId, tenantId));
        order.setRemark("合同生效自动生成");
        orderMapper.insert(order);

        CrmSalesOrderLine line = new CrmSalesOrderLine();
        line.setId(idGenerator.nextId());
        line.setTenantId(tenantId);
        line.setOrderId(order.getId());
        line.setProductId(0L);
        line.setProductCode("CONTRACT");
        line.setProductName(contract.getName());
        line.setQuantity(BigDecimal.ONE);
        line.setUnitPrice(contract.getAmount());
        line.setDiscount(BigDecimal.ZERO);
        line.setTaxRate(BigDecimal.ZERO);
        line.setAmount(contract.getAmount());
        line.setCostPriceSnapshot(BigDecimal.ZERO);
        line.setDeliveredQty(BigDecimal.ZERO);
        line.setUndeliveredQty(BigDecimal.ONE);
        line.setReturnedQty(BigDecimal.ZERO);
        line.setReceivedAmount(BigDecimal.ZERO);
        line.setRemainingAmount(contract.getAmount());
        line.setSort(1);
        orderLineMapper.insert(line);

        contractMapper.sign(id, tenantId);
        return order.getId();
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        int rows = contractMapper.deleteById(id, requireTenant());
        if (rows == 0) {
            throw new BusinessException(R.NOT_FOUND_CODE, "合同不存在");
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
