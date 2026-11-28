package cn.ronghuanet.org.mq;

import cn.ronghuanet.org.domain.OrgTenant;
import cn.ronghuanet.org.dto.TenantAuditDTO;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 审核完成后投递通知；投递失败只打日志，绝不抛出导致审核事务回滚。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class TenantAuditNotifier {

    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper;

    @Value("${ronghua.tenant.login-url:http://localhost:5173/login}")
    private String loginUrl;

    public void notifyAudited(OrgTenant tenant, TenantAuditDTO dto) {
        Map<String, Object> message = new LinkedHashMap<>();
        message.put("tenantId", String.valueOf(tenant.getId()));
        message.put("tenantCode", tenant.getTenantCode());
        message.put("tenantName", tenant.getTenantName());
        message.put("contactPhone", tenant.getContactPhone());
        message.put("approved", Boolean.TRUE.equals(dto.getApproved()));
        message.put("remark", dto.getRemark());
        message.put("loginUrl", loginUrl);
        message.put("auditTime", LocalDateTime.now());
        try {
            rabbitTemplate.convertAndSend(
                    RabbitmqConfig.EXCHANGE,
                    "",
                    objectMapper.writeValueAsString(message));
            log.info("租户[{}]审核通知已投递，approved={}", tenant.getId(), dto.getApproved());
        } catch (Exception e) {
            log.warn("租户[{}]审核通知投递失败：{}", tenant.getId(), e.getMessage());
        }
    }
}
