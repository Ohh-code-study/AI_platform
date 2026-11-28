package cn.ronghuanet.auth.domain;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 角色-菜单关联返回对象：关联表字段 + 嵌套查询出的角色、菜单信息。
 */
@Data
@Schema(description = "角色菜单关联（含角色、菜单信息）")
public class SysRoleMenuVO {

    @Schema(description = "角色ID")
    private Long roleId;

    @Schema(description = "菜单ID")
    private Long menuId;

    @Schema(description = "角色信息（MyBatis 嵌套查询）")
    private SysRole role;

    @Schema(description = "菜单信息（MyBatis 嵌套查询）")
    private SysMenu menu;
}
