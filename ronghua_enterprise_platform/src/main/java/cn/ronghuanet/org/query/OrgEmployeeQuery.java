package cn.ronghuanet.org.query;

import cn.ronghuanet.basic.PageQuery;
import cn.ronghuanet.basic.base.TenantScopedQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "员工分页查询条件")
public class OrgEmployeeQuery extends PageQuery implements TenantScopedQuery {

    /** 租户ID（可选） */
    @Schema(description = "租户ID（可选）")
    private Long tenantId;

    /** 关联 org_user.id */
    @Schema(description = "关联 org_user.id")
    private Long userId;

    /** dept_id */
    @Schema(description = "dept_id")
    private Long deptId;

    /** 工号 */
    @Schema(description = "工号")
    private String empNo;

    /** 岗位 */
    @Schema(description = "岗位")
    private String position;

    /** 1待入职 2在职 3离职 */
    @Schema(description = "1待入职 2在职 3离职")
    private Integer employStatus;

    /** local/wecom/dingtalk/import/invite */
    @Schema(description = "local/wecom/dingtalk/import/invite")
    private String source;

}
