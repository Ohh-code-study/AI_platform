package cn.ronghuanet.hr.leavebalance.query;

import cn.ronghuanet.basic.PageQuery;
import cn.ronghuanet.basic.base.TenantScopedQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class HrLeaveBalanceQuery extends PageQuery implements TenantScopedQuery {

    private Long tenantId;
    private Long employeeId;
    private String leaveType;
    private Integer year;
}
