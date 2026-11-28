package cn.ronghuanet.crm.analysis.service;

import cn.ronghuanet.crm.analysis.mapper.CrmAnalysisMapper;
import cn.ronghuanet.crm.common.BusinessException;
import cn.ronghuanet.crm.common.R;
import cn.ronghuanet.crm.common.context.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CrmAnalysisService {

    private final CrmAnalysisMapper analysisMapper;

    public Map<String, Object> overview() {
        Long tenantId = UserContext.currentTenantId();
        if (tenantId == null || tenantId == 0L) {
            throw new BusinessException(R.FORBIDDEN_CODE, "CRM 只支持企业租户");
        }
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("leads", analysisMapper.leadStats(tenantId));
        data.put("opportunities", analysisMapper.opportunityStats(tenantId));
        data.put("contracts", analysisMapper.contractStats(tenantId));
        data.put("orders", analysisMapper.orderStats(tenantId));
        data.put("payments", analysisMapper.paymentStats(tenantId));
        data.put("overdue", analysisMapper.overdueStats(tenantId));
        return data;
    }
}
