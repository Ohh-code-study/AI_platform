package cn.ronghuanet.crm.followup.domain;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CrmFollowUp {

    private Long id;
    private Long tenantId;
    private String objectType;
    private Long objectId;
    private String followType;
    private String content;
    private LocalDateTime nextTime;
    private Long createBy;
    private String createByName;
    private LocalDateTime createTime;
}
