package cn.ronghuanet.hr.requisition.domain;

import cn.ronghuanet.basic.base.TenantEntity;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Data;

@Data
public class HrRequisition implements TenantEntity {

    private Long id;
    private Long tenantId;
    private String reqNo;
    private String jobTitle;
    private Long deptId;
    private Long positionId;
    private Integer headcount;
    private Integer hiredCount;
    private String jobLevel;
    private BigDecimal salaryMin;
    private BigDecimal salaryMax;
    private String workCity;
    private String workAddress;
    private String jobType;
    private String educationReq;
    private String experienceReq;
    private String jobDesc;
    private String requirement;
    private String urgency;
    private Long channelId;
    private LocalDate publishDate;
    private LocalDate deadline;
    private String status;
    private Long ownerId;
}
