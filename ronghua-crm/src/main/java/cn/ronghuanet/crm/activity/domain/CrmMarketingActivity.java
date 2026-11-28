package cn.ronghuanet.crm.activity.domain;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class CrmMarketingActivity {

    private Long id;
    private Long tenantId;
    private String activityNo;
    private String name;
    private String channel;
    private BigDecimal budgetAmount;
    private LocalDate startDate;
    private LocalDate endDate;
    private String status;
    private Integer targetCount;
    private String remark;
    private LocalDateTime createTime;
}
