package cn.ronghuanet.auth.domain;

import cn.ronghuanet.basic.base.TenantEntity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 用户-角色关联表 sys_user_role。
 */
@Data
@Schema(description = "用户角色关联")
public class SysUserRole implements TenantEntity {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "租户ID")
    private Long tenantId;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "角色ID")
    private Long roleId;
}
