package cn.ronghuanet.org.query;

import cn.ronghuanet.basic.PageQuery;
import cn.ronghuanet.basic.base.TenantScopedQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "邀请分页查询条件")
public class OrgInviteQuery extends PageQuery implements TenantScopedQuery {

    /** 租户ID（可选） */
    @Schema(description = "租户ID（可选）")
    private Long tenantId;

    /** 邀请令牌 */
    @Schema(description = "邀请令牌")
    private String token;

    /** 1员工 2管理员 */
    @Schema(description = "1员工 2管理员")
    private Integer inviteType;

    /** 使用人 user_id */
    @Schema(description = "使用人 user_id")
    private Long usedBy;

}
