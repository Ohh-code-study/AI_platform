package cn.ronghuanet.crm.payment.domain;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class CrmPayment {

    private Long id;
    private Long tenantId;
    private String paymentNo;
    private Long contractId;
    private String contractNo;
    private Long planId;
    private BigDecimal amount;
    private LocalDate paymentDate;
    private String method;
    private String paymentStatus;
    private String remark;
    private LocalDateTime createTime;
}
