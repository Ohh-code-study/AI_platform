package cn.ronghuanet.hr.employee.query;

import cn.ronghuanet.basic.PageQuery;
import cn.ronghuanet.basic.base.TenantScopedQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class HrEmployeeQuery extends PageQuery implements TenantScopedQuery {

    private Long tenantId;
    private String keyword;
    private Long deptId;
    private String employStatus;
}
