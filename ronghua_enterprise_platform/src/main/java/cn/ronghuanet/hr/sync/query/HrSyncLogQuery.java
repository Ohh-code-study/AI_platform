package cn.ronghuanet.hr.sync.query;

import cn.ronghuanet.basic.PageQuery;
import cn.ronghuanet.basic.base.TenantScopedQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class HrSyncLogQuery extends PageQuery implements TenantScopedQuery {

    private Long tenantId;
    private String keyword;
    private String status;
    private String syncType;
}
