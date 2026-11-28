package cn.ronghuanet.auth.domain;

import cn.ronghuanet.basic.base.TenantEntity;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Data;

/**
 * 角色表实体。
 */
@Data
@Schema(description = "角色")
public class SysRole implements TenantEntity {

    /** 主键ID */
    @Schema(description = "主键ID")
    private Long id;

    /** 0 表示平台级角色 */
    @Schema(description = "0 表示平台级角色")
    private Long tenantId;

    /** 0 表示租户内所有应用通用 */
    @Schema(description = "0 表示租户内所有应用通用")
    private Long appId;

    /** 角色编码，如 HR */
    @Schema(description = "角色编码，如 HR")
    private String roleCode;

    /** 角色名称 */
    @Schema(description = "角色名称")
    private String roleName;

    /** 1平台内置 2租户自定义 */
    @Schema(description = "1平台内置 2租户自定义")
    private Integer roleType;

    /** 1全部 2本部门 3本部门及以下 4仅本人 5自定义 */
    @Schema(description = "1全部 2本部门 3本部门及以下 4仅本人 5自定义")
    private Integer dataScope;

    /** sort */
    @Schema(description = "sort")
    private Integer sort;

    /** status */
    @Schema(description = "status")
    private Integer status;

    /** 创建时间 */
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    /** 更新时间 */
    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

    /** 逻辑删除标记：0未删除 1已删除 */
    @Schema(description = "逻辑删除标记：0未删除 1已删除")
    private Integer deleted;

    /** 关联菜单ID列表（非表字段，前端授权提交/回显用） */
    @Schema(description = "关联菜单ID列表（非表字段）")
    private List<Long> menuIds;

    /** 关联权限ID列表（非表字段，前端授权提交/回显用） */
    @Schema(description = "关联权限ID列表（非表字段）")
    private List<Long> permissionIds;

}
