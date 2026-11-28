package cn.ronghuanet.auth.query;

import cn.ronghuanet.basic.PageQuery;
import cn.ronghuanet.basic.base.TenantScopedQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "菜单分页查询条件")
public class SysMenuQuery extends PageQuery implements TenantScopedQuery {

    /** 租户ID（可选） */
    @Schema(description = "租户ID（可选）")
    private Long tenantId;

    /** 关键字（菜单名称/权限编码） */
    @Schema(description = "关键字（菜单名称/权限编码）")
    private String keyword;

    /** 所属应用 */
    @Schema(description = "所属应用")
    private Long appId;

    /** parent_id */
    @Schema(description = "parent_id")
    private Long parentId;

    /** 0目录 1菜单 2按钮 */
    @Schema(description = "0目录 1菜单 2按钮")
    private Integer menuType;

    /** 0隐藏 1显示 */
    @Schema(description = "0隐藏 1显示")
    private Integer visible;

    /** status */
    @Schema(description = "status")
    private Integer status;

}
