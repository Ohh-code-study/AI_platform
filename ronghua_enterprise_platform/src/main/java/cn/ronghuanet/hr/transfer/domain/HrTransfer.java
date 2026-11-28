package cn.ronghuanet.hr.transfer.domain;

import cn.ronghuanet.basic.base.TenantEntity;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.Data;

@Data
public class HrTransfer implements TenantEntity {

    private Long id;
    private Long tenantId;
    private Long employeeId;
    private String transferType;
    private Long fromDeptId;
    private Long toDeptId;
    private Long fromPositionId;
    private Long toPositionId;
    private String fromJobLevel;
    private String toJobLevel;
    private LocalDate effectiveDate;
    private String reason;
    private String status;
    private Long approverId;
    private LocalDateTime approveTime;
    private String approveRemark;
}
