package cn.ronghuanet.org.query;

import cn.ronghuanet.basic.PageQuery;
import cn.ronghuanet.basic.base.TenantScopedQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "用户身份分页查询条件")
public class OrgUserIdentityQuery extends PageQuery implements TenantScopedQuery {

    /** 租户ID（可选） */
    @Schema(description = "租户ID（可选）")
    private Long tenantId;

    /** 本地用户ID */
    @Schema(description = "本地用户ID")
    private Long userId;

    /** wecom/dingtalk/feishu/oidc/local */
    @Schema(description = "wecom/dingtalk/feishu/oidc/local")
    private String provider;

    /** 第三方用户唯一标识（企微 userid 等） */
    @Schema(description = "第三方用户唯一标识（企微 userid 等）")
    private String openId;

}
