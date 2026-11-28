package cn.ronghuanet.hr.candidate.query;

import cn.ronghuanet.basic.PageQuery;
import cn.ronghuanet.basic.base.TenantScopedQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class HrCandidateQuery extends PageQuery implements TenantScopedQuery {

    private Long tenantId;
    private String keyword;
    private Long requisitionId;
    private String stage;
    private String status;
}
