package cn.ronghuanet.auth.query;

import cn.ronghuanet.basic.PageQuery;
import cn.ronghuanet.basic.base.TenantScopedQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "审计日志分页查询条件")
public class SysAuditLogQuery extends PageQuery implements TenantScopedQuery {

    /** 租户ID（可选） */
    @Schema(description = "租户ID（可选）")
    private Long tenantId;

    /** 操作人，系统事件可为空 */
    @Schema(description = "操作人，系统事件可为空")
    private Long userId;

    /** username */
    @Schema(description = "username")
    private String username;

    /** LOGIN/LOGOUT/TOKEN_ISSUE/TOKEN_REVOKE/ROLE_GRANT/ROLE_REVOKE/TENANT_APP_GRANT/... */
    @Schema(description = "LOGIN/LOGOUT/TOKEN_ISSUE/TOKEN_REVOKE/ROLE_GRANT/ROLE_REVOKE/TENANT_APP_GRANT/...")
    private String action;

    /** USER/ROLE/APP/TENANT */
    @Schema(description = "USER/ROLE/APP/TENANT")
    private String resourceType;

    /** SUCCESS/FAIL */
    @Schema(description = "SUCCESS/FAIL")
    private String result;

    /** 链路ID，便于排障 */
    @Schema(description = "链路ID，便于排障")
    private String traceId;

}
