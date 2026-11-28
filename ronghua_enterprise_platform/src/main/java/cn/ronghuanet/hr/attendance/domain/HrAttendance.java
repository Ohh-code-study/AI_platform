package cn.ronghuanet.hr.attendance.domain;

import cn.ronghuanet.basic.base.TenantEntity;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.Data;

@Data
public class HrAttendance implements TenantEntity {

    private Long id;
    private Long tenantId;
    private Long employeeId;
    private LocalDate attendanceDate;
    private LocalDateTime checkInTime;
    private LocalDateTime checkOutTime;
    private BigDecimal workHours;
    private String status;
    private String remark;
}
