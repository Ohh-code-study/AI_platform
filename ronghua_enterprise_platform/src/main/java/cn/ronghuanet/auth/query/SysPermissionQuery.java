package cn.ronghuanet.auth.query;

import cn.ronghuanet.basic.PageQuery;
import cn.ronghuanet.basic.base.TenantScopedQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "权限分页查询条件")
public class SysPermissionQuery extends PageQuery implements TenantScopedQuery {

    /** 租户ID（可选） */
    @Schema(description = "租户ID（可选）")
    private Long tenantId;

    /** 关键字（权限编码/权限名称） */
    @Schema(description = "关键字（权限编码/权限名称）")
    private String keyword;

    /** app_id */
    @Schema(description = "app_id")
    private Long appId;

    /** 1接口 2操作 3数据 */
    @Schema(description = "1接口 2操作 3数据")
    private Integer resourceType;

    /** status */
    @Schema(description = "status")
    private Integer status;

}
