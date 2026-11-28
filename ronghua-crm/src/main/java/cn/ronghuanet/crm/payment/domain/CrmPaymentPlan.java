package cn.ronghuanet.crm.payment.domain;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class CrmPaymentPlan {

    private Long id;
    private Long tenantId;
    private Long contractId;
    private String contractNo;
    private String contractName;
    private Integer periodNo;
    private BigDecimal planAmount;
    private LocalDate planDate;
    private Integer status;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
