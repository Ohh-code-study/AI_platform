package cn.ronghuanet.auth.query;

import cn.ronghuanet.basic.PageQuery;
import cn.ronghuanet.basic.base.TenantScopedQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "角色分页查询条件")
public class SysRoleQuery extends PageQuery implements TenantScopedQuery {

    /** 租户ID（可选） */
    @Schema(description = "租户ID（可选）")
    private Long tenantId;

    /** 关键字（角色编码/角色名称） */
    @Schema(description = "关键字（角色编码/角色名称）")
    private String keyword;

    /** 0 表示租户内所有应用通用 */
    @Schema(description = "0 表示租户内所有应用通用")
    private Long appId;

    /** 1平台内置 2租户自定义 */
    @Schema(description = "1平台内置 2租户自定义")
    private Integer roleType;

    /** status */
    @Schema(description = "status")
    private Integer status;

}
