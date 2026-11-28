package cn.ronghuanet.hr.contract.domain;

import cn.ronghuanet.basic.base.TenantEntity;
import java.time.LocalDate;
import lombok.Data;

@Data
public class HrContract implements TenantEntity {

    private Long id;
    private Long tenantId;
    private Long employeeId;
    private String contractNo;
    private String contractType;
    private LocalDate startDate;
    private LocalDate endDate;
    private LocalDate signDate;
    private String status;
    private String remark;
}
