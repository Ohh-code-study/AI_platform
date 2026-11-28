package cn.ronghuanet.auth.domain;

import cn.ronghuanet.basic.base.TenantEntity;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 登录日志表实体。
 */
@Data
@Schema(description = "登录日志")
public class SysLoginLog implements TenantEntity {

    /** 主键ID */
    @Schema(description = "主键ID")
    private Long id;

    /** 租户ID */
    @Schema(description = "租户ID")
    private Long tenantId;

    /** user_id */
    @Schema(description = "user_id")
    private Long userId;

    /** username */
    @Schema(description = "username")
    private String username;

    /** password/sms/wecom/dingtalk/oidc */
    @Schema(description = "password/sms/wecom/dingtalk/oidc")
    private String loginType;

    /** 1成功 0失败 */
    @Schema(description = "1成功 0失败")
    private Integer result;

    /** fail_reason */
    @Schema(description = "fail_reason")
    private String failReason;

    /** ip */
    @Schema(description = "ip")
    private String ip;

    /** user_agent */
    @Schema(description = "user_agent")
    private String userAgent;

    /** 创建时间 */
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}
