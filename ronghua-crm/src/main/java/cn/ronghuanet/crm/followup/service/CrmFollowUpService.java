package cn.ronghuanet.crm.followup.service;

import cn.ronghuanet.crm.common.BusinessException;
import cn.ronghuanet.crm.common.R;
import cn.ronghuanet.crm.common.context.UserContext;
import cn.ronghuanet.crm.common.util.SnowflakeIdGenerator;
import cn.ronghuanet.crm.followup.domain.CrmFollowUp;
import cn.ronghuanet.crm.followup.mapper.CrmFollowUpMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CrmFollowUpService {

    private final CrmFollowUpMapper followUpMapper;
    private final SnowflakeIdGenerator idGenerator;

    public List<CrmFollowUp> list(String objectType, Long objectId) {
        if (!StringUtils.hasText(objectType) || objectId == null) {
            throw new BusinessException("对象类型和对象 ID 不能为空");
        }
        return followUpMapper.selectByObject(requireTenant(), objectType, objectId);
    }

    public Long create(CrmFollowUp followUp) {
        if (!StringUtils.hasText(followUp.getObjectType()) || followUp.getObjectId() == null
                || !StringUtils.hasText(followUp.getContent())) {
            throw new BusinessException("对象和跟进内容不能为空");
        }
        followUp.setId(idGenerator.nextId());
        followUp.setTenantId(requireTenant());
        followUp.setCreateBy(UserContext.currentUserId());
        followUp.setFollowType(StringUtils.hasText(followUp.getFollowType()) ? followUp.getFollowType() : "PHONE");
        followUpMapper.insert(followUp);
        return followUp.getId();
    }

    private Long requireTenant() {
        Long tenantId = UserContext.currentTenantId();
        if (tenantId == null || tenantId == 0L) {
            throw new BusinessException(R.FORBIDDEN_CODE, "CRM 只支持企业租户");
        }
        return tenantId;
    }
}
