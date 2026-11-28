package cn.ronghuanet.org.query;

import cn.ronghuanet.basic.PageQuery;
import cn.ronghuanet.basic.base.TenantScopedQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "客户分页查询条件")
public class OrgCustomerQuery extends PageQuery implements TenantScopedQuery {

    /** 租户ID（可选） */
    @Schema(description = "租户ID（可选）")
    private Long tenantId;

    /** user_id */
    @Schema(description = "user_id")
    private Long userId;

    /** city */
    @Schema(description = "city")
    private String city;

    /** h5/app/miniapp/wechat */
    @Schema(description = "h5/app/miniapp/wechat")
    private String registerChannel;

    /** member_level */
    @Schema(description = "member_level")
    private Integer memberLevel;

    /** 0未实名 1已实名 */
    @Schema(description = "0未实名 1已实名")
    private Integer realNameStatus;

    /** 0正常 1注销中 2已注销 */
    @Schema(description = "0正常 1注销中 2已注销")
    private Integer cancelStatus;

}
