package cn.ronghuanet.crm.lead.domain;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class CrmLead {

    private Long id;
    private Long tenantId;
    private String name;
    private String contactName;
    private String decisionMaker;
    private byte[] phoneEnc;
    private String phoneHash;
    private String email;
    private String source;
    private String demandDesc;
    private BigDecimal budgetAmount;
    private String region;
    private Long activityId;
    private String status;
    private Long ownerId;
    private Long deptId;
    private Long customerId;
    private Long opportunityId;
    private LocalDateTime convertedTime;
    private String invalidReason;
    private String remark;
    private Integer deleted;
    private Integer version;
    private Long createBy;
    private LocalDateTime createTime;
    private Long updateBy;
    private LocalDateTime updateTime;
    private Integer score;
    private String grade;
    private String tags;
    private LocalDateTime nextFollowTime;
    private LocalDateTime lastFollowTime;
    private Integer inPool;
    private LocalDateTime protectUntil;
    private Long convertedBy;

    // 非表字段：前端展示
    private String phone;
    private String ownerName;
    private String deptName;
}
