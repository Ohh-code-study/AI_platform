package cn.ronghuanet.auth.domain;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 角色-菜单关联表 sys_role_menu（复合主键）。
 */
@Data
@Schema(description = "角色菜单关联")
public class SysRoleMenu {

    @Schema(description = "角色ID")
    private Long roleId;

    @Schema(description = "菜单ID")
    private Long menuId;
}
