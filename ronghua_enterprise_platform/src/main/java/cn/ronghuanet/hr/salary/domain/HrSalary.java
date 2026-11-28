package cn.ronghuanet.hr.salary.domain;

import cn.ronghuanet.basic.base.TenantEntity;
import java.math.BigDecimal;
import lombok.Data;

@Data
public class HrSalary implements TenantEntity {

    private Long id;
    private Long tenantId;
    private Long employeeId;
    private Long batchId;
    private String salaryMonth;
    private BigDecimal baseSalary;
    private BigDecimal performanceSalary;
    private BigDecimal allowance;
    private BigDecimal overtimePay;
    private BigDecimal deduction;
    private BigDecimal socialInsurance;
    private BigDecimal housingFund;
    private BigDecimal tax;
    private BigDecimal netSalary;
    private String status;
    private String remark;
}
