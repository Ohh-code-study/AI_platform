package cn.ronghuanet.hr.position.domain;

import cn.ronghuanet.basic.base.TenantEntity;
import lombok.Data;

@Data
public class HrPosition implements TenantEntity {

    private Long id;
    private Long tenantId;
    private Long deptId;
    private String positionName;
    private String positionCode;
    private String positionLevel;
    private String jobFamily;
    private Integer headcount;
    private Integer status;
    private String description;
}
