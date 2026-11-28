package cn.ronghuanet.auth.query;

import cn.ronghuanet.basic.PageQuery;
import cn.ronghuanet.basic.base.TenantScopedQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "应用分页查询条件")
public class SysAppQuery extends PageQuery implements TenantScopedQuery {

    /** 租户ID（可选） */
    @Schema(description = "租户ID（可选）")
    private Long tenantId;

    /** 关键字（应用 key/应用名称） */
    @Schema(description = "关键字（应用 key/应用名称）")
    private String keyword;

    /** 1 Web 2 App 3 服务端 */
    @Schema(description = "1 Web 2 App 3 服务端")
    private Integer appType;

    /** 0停用 1启用 */
    @Schema(description = "0停用 1启用")
    private Integer status;

}
