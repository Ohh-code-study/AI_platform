package cn.ronghuanet.hr.department.query;

import cn.ronghuanet.basic.PageQuery;
import cn.ronghuanet.basic.base.TenantScopedQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class HrDepartmentQuery extends PageQuery implements TenantScopedQuery {

    private Long tenantId;
    private String keyword;
    private Integer status;
}
