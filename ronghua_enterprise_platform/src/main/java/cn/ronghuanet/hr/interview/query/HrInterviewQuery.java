package cn.ronghuanet.hr.interview.query;

import cn.ronghuanet.basic.PageQuery;
import cn.ronghuanet.basic.base.TenantScopedQuery;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class HrInterviewQuery extends PageQuery implements TenantScopedQuery {

    private Long tenantId;
    private String keyword;
    private Long candidateId;
    private String status;
    private String result;
}
