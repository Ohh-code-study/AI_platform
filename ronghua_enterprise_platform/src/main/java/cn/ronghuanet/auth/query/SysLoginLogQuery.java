package cn.ronghuanet.auth.query;

import cn.ronghuanet.basic.PageQuery;
import cn.ronghuanet.basic.base.TenantScopedQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "登录日志分页查询条件")
public class SysLoginLogQuery extends PageQuery implements TenantScopedQuery {

    /** 租户ID（可选） */
    @Schema(description = "租户ID（可选）")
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

}
