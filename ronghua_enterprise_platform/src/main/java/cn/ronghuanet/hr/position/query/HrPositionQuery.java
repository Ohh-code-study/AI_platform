package cn.ronghuanet.hr.position.query;

import cn.ronghuanet.basic.PageQuery;
import cn.ronghuanet.basic.base.TenantScopedQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class HrPositionQuery extends PageQuery implements TenantScopedQuery {

    private Long tenantId;
    private String keyword;
    private Long deptId;
    private Integer status;
}
