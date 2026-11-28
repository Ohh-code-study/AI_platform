package cn.ronghuanet.auth.domain;

import cn.ronghuanet.org.domain.OrgUser;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 用户-角色关联返回对象：关联表字段 + 嵌套查询出的用户、角色信息。
 */
@Data
@Schema(description = "用户角色关联（含用户、角色信息）")
public class SysUserRoleVO {

    @Schema(description = "主键ID")
    private Long id;

    @Schema(description = "租户ID")
    private Long tenantId;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "角色ID")
    private Long roleId;

    @Schema(description = "用户信息（MyBatis 嵌套查询）")
    private OrgUser user;

    @Schema(description = "角色信息（MyBatis 嵌套查询）")
    private SysRole role;
}
