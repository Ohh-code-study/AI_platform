package cn.ronghuanet.org.query;

import cn.ronghuanet.basic.PageQuery;
import cn.ronghuanet.basic.base.TenantScopedQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "同步日志分页查询条件")
public class OrgSyncLogQuery extends PageQuery implements TenantScopedQuery {

    /** 租户ID（可选） */
    @Schema(description = "租户ID（可选）")
    private Long tenantId;

    /** provider */
    @Schema(description = "provider")
    private String provider;

    /** 1全量 2增量 3手动 */
    @Schema(description = "1全量 2增量 3手动")
    private Integer syncType;

    /** 0进行中 1成功 2部分失败 3失败 */
    @Schema(description = "0进行中 1成功 2部分失败 3失败")
    private Integer status;

}
