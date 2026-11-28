package cn.ronghuanet.crm.opportunity.domain;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class CrmOpportunity {

    private Long id;
    private Long tenantId;
    private Long customerId;
    private String customerName;
    private String name;
    private String stage;
    private BigDecimal amount;
    private String currency;
    private Integer winRate;
    private LocalDate expectedCloseDate;
    private Long ownerId;
    private Long deptId;
    private String ownerName;
    private String deptName;
    private String lostReason;
    private Long contractId;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
