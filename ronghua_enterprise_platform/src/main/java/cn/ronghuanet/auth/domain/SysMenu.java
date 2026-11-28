package cn.ronghuanet.auth.domain;

import cn.ronghuanet.basic.base.TenantEntity;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 菜单表实体。
 */
@Data
@Schema(description = "菜单")
public class SysMenu implements TenantEntity {

    /** 主键ID */
    @Schema(description = "主键ID")
    private Long id;

    /** 租户ID */
    @Schema(description = "租户ID")
    private Long tenantId;

    /** 所属应用 */
    @Schema(description = "所属应用")
    private Long appId;

    /** parent_id */
    @Schema(description = "parent_id")
    private Long parentId;

    /** 菜单名称 */
    @Schema(description = "菜单名称")
    private String menuName;

    /** 0目录 1菜单 2按钮 */
    @Schema(description = "0目录 1菜单 2按钮")
    private Integer menuType;

    /** 路由地址 */
    @Schema(description = "路由地址")
    private String path;

    /** 前端组件路径 */
    @Schema(description = "前端组件路径")
    private String component;

    /** icon */
    @Schema(description = "icon")
    private String icon;

    /** 对应权限码，按钮必填 */
    @Schema(description = "对应权限码，按钮必填")
    private String permCode;

    /** sort */
    @Schema(description = "sort")
    private Integer sort;

    /** 0隐藏 1显示 */
    @Schema(description = "0隐藏 1显示")
    private Integer visible;

    /** status */
    @Schema(description = "status")
    private Integer status;

    /** 创建时间 */
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}
