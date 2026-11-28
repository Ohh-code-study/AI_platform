package cn.ronghuanet.hr.payroll.domain;

import cn.ronghuanet.basic.base.TenantEntity;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

@Data
public class HrPayrollBatch implements TenantEntity {

    private Long id;
    private Long tenantId;
    private String batchNo;
    private String salaryMonth;
    private String status;
    private BigDecimal totalAmount;
    private Integer employeeCount;
    private LocalDateTime confirmTime;
    private LocalDateTime payTime;
}
