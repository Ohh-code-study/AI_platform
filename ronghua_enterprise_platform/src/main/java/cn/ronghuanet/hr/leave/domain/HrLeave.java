package cn.ronghuanet.hr.leave.domain;

import cn.ronghuanet.basic.base.TenantEntity;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

@Data
public class HrLeave implements TenantEntity {

    private Long id;
    private Long tenantId;
    private Long employeeId;
    private String leaveType;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private BigDecimal duration;
    private String reason;
    private String status;
    private Long approverId;
    private LocalDateTime approveTime;
    private String approveRemark;
}
