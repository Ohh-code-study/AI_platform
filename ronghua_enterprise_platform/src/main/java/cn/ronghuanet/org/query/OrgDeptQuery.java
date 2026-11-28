package cn.ronghuanet.org.query;

import cn.ronghuanet.basic.PageQuery;
import cn.ronghuanet.basic.base.TenantScopedQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "部门分页查询条件")
public class OrgDeptQuery extends PageQuery implements TenantScopedQuery {

    /** 租户ID（可选） */
    @Schema(description = "租户ID（可选）")
    private Long tenantId;

    /** 关键字（部门名称/部门编码） */
    @Schema(description = "关键字（部门名称/部门编码）")
    private String keyword;

    /** 上级部门，0 为根 */
    @Schema(description = "上级部门，0 为根")
    private Long parentId;

    /** 0停用 1正常 */
    @Schema(description = "0停用 1正常")
    private Integer status;

}
