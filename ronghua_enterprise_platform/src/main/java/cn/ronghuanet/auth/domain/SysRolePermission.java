package cn.ronghuanet.auth.domain;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 角色-权限关联表 sys_role_permission（复合主键）。
 */
@Data
@Schema(description = "角色权限关联")
public class SysRolePermission {

    @Schema(description = "角色ID")
    private Long roleId;

    @Schema(description = "权限ID")
    private Long permissionId;
}
