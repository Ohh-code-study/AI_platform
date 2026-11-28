package cn.ronghuanet.hr.offer.domain;

import cn.ronghuanet.basic.base.TenantEntity;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Data;

@Data
public class HrOffer implements TenantEntity {

    private Long id;
    private Long tenantId;
    private Long candidateId;
    private Long requisitionId;
    private String offerNo;
    private Long positionId;
    private Long deptId;
    private BigDecimal salary;
    private BigDecimal probationSalary;
    private Integer probationMonths;
    private LocalDate entryDate;
    private LocalDate validDate;
    private String status;
    private String remark;
}
