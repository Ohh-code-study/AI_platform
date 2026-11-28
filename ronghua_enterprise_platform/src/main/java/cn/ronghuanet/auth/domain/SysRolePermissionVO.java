package cn.ronghuanet.auth.domain;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 角色-权限关联返回对象：关联表字段 + 嵌套查询出的角色、权限信息。
 */
@Data
@Schema(description = "角色权限关联（含角色、权限信息）")
public class SysRolePermissionVO {

    @Schema(description = "角色ID")
    private Long roleId;

    @Schema(description = "权限ID")
    private Long permissionId;

    @Schema(description = "角色信息（MyBatis 嵌套查询）")
    private SysRole role;

    @Schema(description = "权限信息（MyBatis 嵌套查询）")
    private SysPermission permission;
}
