package cn.ronghuanet.hr.leave.query;

import cn.ronghuanet.basic.PageQuery;
import cn.ronghuanet.basic.base.TenantScopedQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class HrLeaveQuery extends PageQuery implements TenantScopedQuery {

    private Long tenantId;
    private String keyword;
    private Long employeeId;
    private String status;
}
