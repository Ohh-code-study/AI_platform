package cn.ronghuanet.auth.query;

import cn.ronghuanet.basic.PageQuery;
import cn.ronghuanet.basic.base.TenantScopedQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "租户应用分页查询条件")
public class SysTenantAppQuery extends PageQuery implements TenantScopedQuery {

    /** 租户ID（可选） */
    @Schema(description = "租户ID（可选）")
    private Long tenantId;

    /** sys_app.id */
    @Schema(description = "sys_app.id")
    private Long appId;

    /** 0停用 1开通 */
    @Schema(description = "0停用 1开通")
    private Integer status;

    /** PLATFORM/PACKAGE/MANUAL */
    @Schema(description = "PLATFORM/PACKAGE/MANUAL")
    private String grantSource;

}
