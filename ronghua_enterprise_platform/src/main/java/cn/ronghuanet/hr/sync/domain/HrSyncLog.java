package cn.ronghuanet.hr.sync.domain;

import cn.ronghuanet.basic.base.TenantEntity;
import java.time.LocalDateTime;
import lombok.Data;

@Data
public class HrSyncLog implements TenantEntity {

    private Long id;
    private Long tenantId;
    private String syncType;
    private String bizType;
    private Long bizId;
    private String status;
    private String message;
    private Integer retryCount;
    private LocalDateTime syncTime;
}
