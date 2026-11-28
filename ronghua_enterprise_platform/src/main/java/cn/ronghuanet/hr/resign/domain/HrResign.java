package cn.ronghuanet.hr.resign.domain;

import cn.ronghuanet.basic.base.TenantEntity;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.Data;

@Data
public class HrResign implements TenantEntity {

    private Long id;
    private Long tenantId;
    private Long employeeId;
    private String resignType;
    private LocalDate applyDate;
    private LocalDate lastWorkDate;
    private String reason;
    private Long handoverId;
    private String status;
    private Long approverId;
    private LocalDateTime approveTime;
    private String approveRemark;
}
