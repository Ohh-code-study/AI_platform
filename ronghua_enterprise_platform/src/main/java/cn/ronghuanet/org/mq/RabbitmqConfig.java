package cn.ronghuanet.org.mq;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.FanoutExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 租户审核通知：Fanout 交换机广播到邮件队列与短信队列。
 */
@Configuration
@EnableRabbit
public class RabbitmqConfig {

    public static final String EXCHANGE = "sms.fanout.exchange";
    public static final String EMAIL_QUEUE = "sms.fanout.email.queue";
    public static final String SMS_QUEUE = "sms.fanout.sms.queue";

    @Bean
    public FanoutExchange tenantAuditFanoutExchange() {
        return new FanoutExchange(EXCHANGE, true, false);
    }

    @Bean
    public Queue tenantAuditEmailQueue() {
        return new Queue(EMAIL_QUEUE, true, false, false);
    }

    @Bean
    public Queue tenantAuditSmsQueue() {
        return new Queue(SMS_QUEUE, true, false, false);
    }

    @Bean
    public Binding tenantAuditEmailBinding(Queue tenantAuditEmailQueue,
                                           FanoutExchange tenantAuditFanoutExchange) {
        return BindingBuilder.bind(tenantAuditEmailQueue).to(tenantAuditFanoutExchange);
    }

    @Bean
    public Binding tenantAuditSmsBinding(Queue tenantAuditSmsQueue,
                                         FanoutExchange tenantAuditFanoutExchange) {
        return BindingBuilder.bind(tenantAuditSmsQueue).to(tenantAuditFanoutExchange);
    }
}
