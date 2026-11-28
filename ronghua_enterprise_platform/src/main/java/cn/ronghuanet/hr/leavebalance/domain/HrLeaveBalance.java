package cn.ronghuanet.hr.leavebalance.domain;

import cn.ronghuanet.basic.base.TenantEntity;
import java.math.BigDecimal;
import lombok.Data;

@Data
public class HrLeaveBalance implements TenantEntity {

    private Long id;
    private Long tenantId;
    private Long employeeId;
    private String leaveType;
    private Integer year;
    private BigDecimal totalDays;
    private BigDecimal usedDays;
    private BigDecimal remainingDays;
}
