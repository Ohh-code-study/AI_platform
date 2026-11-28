package cn.ronghuanet.org.query;

import cn.ronghuanet.basic.PageQuery;
import cn.ronghuanet.basic.base.TenantScopedQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "导入任务分页查询条件")
public class OrgImportTaskQuery extends PageQuery implements TenantScopedQuery {

    /** 租户ID（可选） */
    @Schema(description = "租户ID（可选）")
    private Long tenantId;

    /** employee/role */
    @Schema(description = "employee/role")
    private String taskType;

    /** 0待处理 1处理中 2完成 3失败 */
    @Schema(description = "0待处理 1处理中 2完成 3失败")
    private Integer status;

    /** file_name */
    @Schema(description = "file_name")
    private String fileName;

}
