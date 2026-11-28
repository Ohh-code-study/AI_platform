package cn.ronghuanet.hr.interview.domain;

import cn.ronghuanet.basic.base.TenantEntity;
import java.time.LocalDateTime;
import lombok.Data;

@Data
public class HrInterview implements TenantEntity {

    private Long id;
    private Long tenantId;
    private Long candidateId;
    private Long requisitionId;
    private Integer round;
    private String interviewType;
    private LocalDateTime interviewTime;
    private Integer duration;
    private Long interviewerId;
    private String interviewerName;
    private String location;
    private String result;
    private Integer score;
    private String feedback;
    private String status;
}
