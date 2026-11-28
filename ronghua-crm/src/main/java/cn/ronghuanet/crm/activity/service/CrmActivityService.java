package cn.ronghuanet.crm.activity.service;

import cn.ronghuanet.crm.activity.domain.CrmMarketingActivity;
import cn.ronghuanet.crm.activity.mapper.CrmActivityMapper;
import cn.ronghuanet.crm.activity.query.CrmActivityQuery;
import cn.ronghuanet.crm.common.BusinessException;
import cn.ronghuanet.crm.common.PageResult;
import cn.ronghuanet.crm.common.R;
import cn.ronghuanet.crm.common.context.UserContext;
import cn.ronghuanet.crm.common.util.SnowflakeIdGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CrmActivityService {

    private final CrmActivityMapper activityMapper;
    private final SnowflakeIdGenerator idGenerator;

    public PageResult<CrmMarketingActivity> page(CrmActivityQuery query) {
        Long tenantId = requireTenant();
        List<CrmMarketingActivity> list = activityMapper.selectPage(query, tenantId);
        long total = activityMapper.count(query, tenantId);
        return PageResult.of(list, total);
    }

    public CrmMarketingActivity get(Long id) {
        CrmMarketingActivity activity = activityMapper.selectById(id, requireTenant());
        if (activity == null) {
            throw new BusinessException(R.NOT_FOUND_CODE, "活动不存在");
        }
        return activity;
    }

    public Long create(CrmMarketingActivity activity) {
        if (!StringUtils.hasText(activity.getName())) {
            throw new BusinessException("活动名称不能为空");
        }
        activity.setId(idGenerator.nextId());
        activity.setTenantId(requireTenant());
        activity.setActivityNo("HD-" + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE)
                + "-" + String.valueOf(activity.getId()).substring(String.valueOf(activity.getId()).length() - 6));
        activity.setBudgetAmount(activity.getBudgetAmount() == null ? BigDecimal.ZERO : activity.getBudgetAmount());
        activity.setStatus(StringUtils.hasText(activity.getStatus()) ? activity.getStatus() : "PLANNED");
        activityMapper.insert(activity);
        return activity.getId();
    }

    public void update(Long id, CrmMarketingActivity activity) {
        Long tenantId = requireTenant();
        if (activityMapper.selectById(id, tenantId) == null) {
            throw new BusinessException(R.NOT_FOUND_CODE, "活动不存在");
        }
        activity.setId(id);
        activity.setTenantId(tenantId);
        activityMapper.update(activity);
    }

    public void delete(Long id) {
        int rows = activityMapper.deleteById(id, requireTenant());
        if (rows == 0) {
            throw new BusinessException(R.NOT_FOUND_CODE, "活动不存在");
        }
    }

    public Map<String, Object> stats(Long id) {
        Long tenantId = requireTenant();
        CrmMarketingActivity activity = get(id);
        Map<String, Object> raw = activityMapper.stats(tenantId, id);
        Map<String, Object> data = new LinkedHashMap<>();
        long leads = toLong(raw.get("leadCount"));
        long converted = toLong(raw.get("convertedCount"));
        BigDecimal budgetSum = toDecimal(raw.get("budgetSum"));
        BigDecimal cost = activity.getBudgetAmount() == null ? BigDecimal.ZERO : activity.getBudgetAmount();
        BigDecimal roi = cost.compareTo(BigDecimal.ZERO) > 0
                ? budgetSum.divide(cost, 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;
        data.put("activityId", id);
        data.put("name", activity.getName());
        data.put("leadCount", leads);
        data.put("convertedCount", converted);
        data.put("conversionRate", leads == 0 ? BigDecimal.ZERO
                : BigDecimal.valueOf(converted * 100.0 / leads).setScale(2, RoundingMode.HALF_UP));
        data.put("budgetAmount", cost);
        data.put("pipelineAmount", budgetSum);
        data.put("roi", roi);
        return data;
    }

    private long toLong(Object value) {
        return value == null ? 0L : ((Number) value).longValue();
    }

    private BigDecimal toDecimal(Object value) {
        return value == null ? BigDecimal.ZERO : new BigDecimal(String.valueOf(value));
    }

    private Long requireTenant() {
        Long tenantId = UserContext.currentTenantId();
        if (tenantId == null || tenantId == 0L) {
            throw new BusinessException(R.FORBIDDEN_CODE, "CRM 只支持企业租户");
        }
        return tenantId;
    }
}
