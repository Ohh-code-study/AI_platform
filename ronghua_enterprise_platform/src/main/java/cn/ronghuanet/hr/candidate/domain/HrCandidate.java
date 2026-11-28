package cn.ronghuanet.hr.candidate.domain;

import cn.ronghuanet.basic.base.TenantEntity;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Data;

@Data
public class HrCandidate implements TenantEntity {

    private Long id;
    private Long tenantId;
    private Long requisitionId;
    private String name;
    private String gender;
    private String phone;
    private String email;
    private LocalDate birthday;
    private String education;
    private String school;
    private String major;
    private Integer workYears;
    private String currentCompany;
    private String currentPosition;
    private BigDecimal expectedSalary;
    private String resumeUrl;
    private String source;
    private Long channelId;
    private String stage;
    private String status;
    private String remark;
}
