package cn.ronghuanet.org.query;

import cn.ronghuanet.basic.PageQuery;
import cn.ronghuanet.basic.base.TenantScopedQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "同步配置分页查询条件")
public class OrgSyncConfigQuery extends PageQuery implements TenantScopedQuery {

    /** 租户ID（可选） */
    @Schema(description = "租户ID（可选）")
    private Long tenantId;

    /** wecom/dingtalk/hr */
    @Schema(description = "wecom/dingtalk/hr")
    private String provider;

    /** corp_id */
    @Schema(description = "corp_id")
    private String corpId;

    /** status */
    @Schema(description = "status")
    private Integer status;

}
