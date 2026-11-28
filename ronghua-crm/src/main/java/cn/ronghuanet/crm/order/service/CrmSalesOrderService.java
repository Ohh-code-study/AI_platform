package cn.ronghuanet.crm.order.service;

import cn.ronghuanet.crm.common.BusinessException;
import cn.ronghuanet.crm.common.PageResult;
import cn.ronghuanet.crm.common.R;
import cn.ronghuanet.crm.common.context.UserContext;
import cn.ronghuanet.crm.order.domain.CrmSalesOrder;
import cn.ronghuanet.crm.order.domain.CrmSalesOrderLine;
import cn.ronghuanet.crm.order.mapper.CrmSalesOrderLineMapper;
import cn.ronghuanet.crm.order.mapper.CrmSalesOrderMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CrmSalesOrderService {

    private final CrmSalesOrderMapper orderMapper;
    private final CrmSalesOrderLineMapper lineMapper;

    public PageResult<CrmSalesOrder> page(int pageNum, int pageSize, String keyword, String status) {
        Long tenantId = requireTenant();
        int size = Math.min(Math.max(pageSize, 1), 200);
        int offset = (Math.max(pageNum, 1) - 1) * size;
        List<CrmSalesOrder> list = orderMapper.selectPage(tenantId, keyword, status, offset, size);
        long total = orderMapper.count(tenantId, keyword, status);
        return PageResult.of(list, total);
    }

    public CrmSalesOrder get(Long id) {
        CrmSalesOrder order = orderMapper.selectById(id, requireTenant());
        if (order == null) {
            throw new BusinessException(R.NOT_FOUND_CODE, "订单不存在");
        }
        return order;
    }

    public List<CrmSalesOrderLine> lines(Long id) {
        return lineMapper.selectByOrder(requireTenant(), id);
    }

    private Long requireTenant() {
        Long tenantId = UserContext.currentTenantId();
        if (tenantId == null || tenantId == 0L) {
            throw new BusinessException(R.FORBIDDEN_CODE, "CRM 只支持企业租户");
        }
        return tenantId;
    }
}
