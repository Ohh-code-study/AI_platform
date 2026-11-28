package cn.ronghuanet.crm.contact.service;

import cn.ronghuanet.crm.common.BusinessException;
import cn.ronghuanet.crm.common.PageResult;
import cn.ronghuanet.crm.common.R;
import cn.ronghuanet.crm.common.context.UserContext;
import cn.ronghuanet.crm.common.util.SnowflakeIdGenerator;
import cn.ronghuanet.crm.contact.domain.CrmContact;
import cn.ronghuanet.crm.contact.mapper.CrmContactMapper;
import cn.ronghuanet.crm.contact.query.CrmContactQuery;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CrmContactService {

    private final CrmContactMapper contactMapper;
    private final SnowflakeIdGenerator idGenerator;

    public PageResult<CrmContact> page(CrmContactQuery query) {
        Long tenantId = requireTenant();
        List<CrmContact> list = contactMapper.selectPage(query, tenantId);
        list.forEach(this::fillPhone);
        long total = contactMapper.count(query, tenantId);
        return PageResult.of(list, total);
    }

    public CrmContact get(Long id) {
        CrmContact contact = contactMapper.selectById(id, requireTenant());
        if (contact == null) {
            throw new BusinessException(R.NOT_FOUND_CODE, "联系人不存在");
        }
        fillPhone(contact);
        return contact;
    }

    @Transactional(rollbackFor = Exception.class)
    public Long create(CrmContact contact) {
        Long tenantId = requireTenant();
        if (contact.getCustomerId() == null || !StringUtils.hasText(contact.getName())) {
            throw new BusinessException("客户和联系人姓名不能为空");
        }
        contact.setId(idGenerator.nextId());
        contact.setTenantId(tenantId);
        contact.setIsPrimary(contact.getIsPrimary() == null ? 0 : contact.getIsPrimary());
        applyPhone(contact);
        if (contact.getIsPrimary() == 1) {
            contactMapper.clearPrimary(tenantId, contact.getCustomerId(), null);
        }
        contactMapper.insert(contact);
        return contact.getId();
    }

    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, CrmContact contact) {
        Long tenantId = requireTenant();
        CrmContact existing = contactMapper.selectById(id, tenantId);
        if (existing == null) {
            throw new BusinessException(R.NOT_FOUND_CODE, "联系人不存在");
        }
        contact.setId(id);
        contact.setTenantId(tenantId);
        applyPhone(contact);
        if (contact.getIsPrimary() != null && contact.getIsPrimary() == 1) {
            Long customerId = contact.getCustomerId() != null ? contact.getCustomerId() : existing.getCustomerId();
            contactMapper.clearPrimary(tenantId, customerId, id);
        }
        contactMapper.update(contact);
    }

    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        int rows = contactMapper.deleteById(id, requireTenant());
        if (rows == 0) {
            throw new BusinessException(R.NOT_FOUND_CODE, "联系人不存在");
        }
    }

    private void applyPhone(CrmContact contact) {
        if (StringUtils.hasText(contact.getPhone())) {
            contact.setPhoneEnc(contact.getPhone().getBytes(StandardCharsets.UTF_8));
            contact.setPhoneHash(sha256(contact.getPhone()));
        }
        if (StringUtils.hasText(contact.getEmail())) {
            contact.setEmailEnc(contact.getEmail().getBytes(StandardCharsets.UTF_8));
        }
    }

    private void fillPhone(CrmContact contact) {
        if (contact.getPhoneEnc() != null) {
            contact.setPhone(new String(contact.getPhoneEnc(), StandardCharsets.UTF_8));
        }
        if (contact.getEmailEnc() != null) {
            contact.setEmail(new String(contact.getEmailEnc(), StandardCharsets.UTF_8));
        }
    }

    private String sha256(String value) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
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
