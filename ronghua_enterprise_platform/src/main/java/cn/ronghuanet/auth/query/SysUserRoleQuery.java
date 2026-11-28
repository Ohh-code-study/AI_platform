package cn.ronghuanet.auth.query;

import cn.ronghuanet.basic.PageQuery;
import cn.ronghuanet.basic.base.TenantScopedQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "用户角色关联分页查询条件")
public class SysUserRoleQuery extends PageQuery implements TenantScopedQuery {

    @Schema(description = "租户ID（可选）")
    private Long tenantId;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "角色ID")
    private Long roleId;
}
