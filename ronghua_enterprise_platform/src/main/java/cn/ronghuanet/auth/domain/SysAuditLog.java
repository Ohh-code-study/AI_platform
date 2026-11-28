package cn.ronghuanet.auth.domain;

import cn.ronghuanet.basic.base.TenantEntity;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 审计日志表实体。
 */
@Data
@Schema(description = "审计日志")
public class SysAuditLog implements TenantEntity {

    /** 主键ID */
    @Schema(description = "主键ID")
    private Long id;

    /** 租户ID */
    @Schema(description = "租户ID")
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

    /** resource_id */
    @Schema(description = "resource_id")
    private String resourceId;

    /** client_id */
    @Schema(description = "client_id")
    private String clientId;

    /** ip */
    @Schema(description = "ip")
    private String ip;

    /** user_agent */
    @Schema(description = "user_agent")
    private String userAgent;

    /** SUCCESS/FAIL */
    @Schema(description = "SUCCESS/FAIL")
    private String result;

    /** 链路ID，便于排障 */
    @Schema(description = "链路ID，便于排障")
    private String traceId;

    /** 关键参数与变更前后值（脱敏） */
    @Schema(description = "关键参数与变更前后值（脱敏）")
    private String detail;

    /** 创建时间 */
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}
