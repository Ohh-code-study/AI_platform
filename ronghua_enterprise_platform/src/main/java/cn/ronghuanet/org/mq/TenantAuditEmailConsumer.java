package cn.ronghuanet.org.mq;

import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * 租户审核通知 - 邮件消费者。课堂先打日志，真实 SMTP 可后续替换。
 */
@Slf4j
@Component
public class TenantAuditEmailConsumer {

    @RabbitListener(queues = RabbitmqConfig.EMAIL_QUEUE)
    public void onMessage(String message) {
        log.info("[租户审核-邮件] 收到通知：{}", message);
    }
}
