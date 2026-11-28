package cn.ronghuanet.hr.department.domain;

import cn.ronghuanet.basic.base.TenantEntity;
import lombok.Data;

import java.util.List;

@Data
public class HrDepartment implements TenantEntity {

    private Long id;
    private Long tenantId;
    private Long parentId;
    private String ancestors;
    private String deptName;
    private String deptCode;
    private Long leaderId;
    private Integer sort;
    private Integer status;
    private List<HrDepartment> children;
}
