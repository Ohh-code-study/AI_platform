package cn.ronghuanet.crm.service.service;

import cn.ronghuanet.crm.common.BusinessException;
import cn.ronghuanet.crm.common.PageResult;
import cn.ronghuanet.crm.common.R;
import cn.ronghuanet.crm.common.context.UserContext;
import cn.ronghuanet.crm.common.util.SnowflakeIdGenerator;
import cn.ronghuanet.crm.lead.mapper.OrgScopeMapper;
import cn.ronghuanet.crm.opportunity.domain.CrmOpportunity;
import cn.ronghuanet.crm.opportunity.service.CrmOpportunityService;
import cn.ronghuanet.crm.service.domain.CrmServiceTicket;
import cn.ronghuanet.crm.service.mapper.CrmServiceTicketMapper;
import cn.ronghuanet.crm.service.query.CrmServiceTicketQuery;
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
public class CrmServiceTicketService {

    private final CrmServiceTicketMapper ticketMapper;
    private final CrmOpportunityService opportunityService;
    private final OrgScopeMapper orgScopeMapper;
    private final SnowflakeIdGenerator idGenerator;

    public PageResult<CrmServiceTicket> page(CrmServiceTicketQuery query) {
        Long tenantId = requireTenant();
        List<CrmServiceTicket> list = ticketMapper.selectPage(query, tenantId);
        long total = ticketMapper.count(query, tenantId);
        return PageResult.of(list, total);
    }

    public CrmServiceTicket get(Long id) {
        CrmServiceTicket ticket = ticketMapper.selectById(id, requireTenant());
        if (ticket == null) {
            throw new BusinessException(R.NOT_FOUND_CODE, "工单不存在");
        }
        return ticket;
    }

    @Transactional(rollbackFor = Exception.class)
    public Long create(CrmServiceTicket ticket) {
        Long tenantId = requireTenant();
        Long userId = UserContext.currentUserId();
        if (ticket.getCustomerId() == null || ticket.getSalesOrderId() == null
                || ticket.getSalesOrderLineId() == null || !StringUtils.hasText(ticket.getTitle())) {
            throw new BusinessException("客户、订单行和工单标题不能为空");
        }
        ticket.setId(idGenerator.nextId());
        ticket.setTenantId(tenantId);
        ticket.setTicketNo("GD-" + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE)
                + "-" + String.valueOf(ticket.getId()).substring(String.valueOf(ticket.getId()).length() - 6));
        ticket.setTicketType(StringUtils.hasText(ticket.getTicketType()) ? ticket.getTicketType() : "COMPLAINT");
        ticket.setPriority(StringUtils.hasText(ticket.getPriority()) ? ticket.getPriority() : "MEDIUM");
        ticket.setStatus("NEW");
        ticket.setInWarranty(ticket.getInWarranty() == null ? 1 : ticket.getInWarranty());
        ticket.setOwnerId(userId);
        ticket.setDeptId(orgScopeMapper.selectUserDeptId(userId, tenantId));
        ticketMapper.insert(ticket);
        return ticket.getId();
    }

    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, CrmServiceTicket ticket) {
        Long tenantId = requireTenant();
        CrmServiceTicket existing = ticketMapper.selectById(id, tenantId);
        if (existing == null) {
            throw new BusinessException(R.NOT_FOUND_CODE, "工单不存在");
        }
        ticket.setId(id);
        ticket.setTenantId(tenantId);
        ticketMapper.update(ticket);
    }

    @Transactional(rollbackFor = Exception.class)
    public Long complete(Long id, Integer satisfactionScore) {
        Long tenantId = requireTenant();
        CrmServiceTicket ticket = ticketMapper.selectById(id, tenantId);
        if (ticket == null) {
            throw new BusinessException(R.NOT_FOUND_CODE, "工单不存在");
        }
        if ("COMPLETED".equals(ticket.getStatus())) {
            return ticket.getReopenOpportunityId();
        }
        CrmOpportunity opportunity = new CrmOpportunity();
        opportunity.setCustomerId(ticket.getCustomerId());
        opportunity.setName("复购-" + ticket.getProductName() + "-" + ticket.getTitle());
        opportunity.setStage("INIT");
        opportunity.setAmount(BigDecimal.ZERO);
        opportunity.setWinRate(0);
        opportunity.setRemark("售后工单完成触发复购商机，工单：" + ticket.getTicketNo());
        Long opportunityId = opportunityService.create(opportunity);
        ticketMapper.complete(id, tenantId, opportunityId, satisfactionScore);
        return opportunityId;
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        int rows = ticketMapper.deleteById(id, requireTenant());
        if (rows == 0) {
            throw new BusinessException(R.NOT_FOUND_CODE, "工单不存在");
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
