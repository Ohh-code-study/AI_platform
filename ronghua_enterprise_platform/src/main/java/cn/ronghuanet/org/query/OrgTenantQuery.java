package cn.ronghuanet.org.query;

import cn.ronghuanet.basic.PageQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "租户分页查询条件")
public class OrgTenantQuery extends PageQuery {

    /** 关键字（租户编码/企业名称/联系人） */
    @Schema(description = "关键字（租户编码/企业名称/联系人）")
    private String keyword;

    /** 0冻结 1正常 2待审核 3已注销 */
    @Schema(description = "0冻结 1正常 2待审核 3已注销")
    private Integer status;

    /** 套餐编码 */
    @Schema(description = "套餐编码")
    private String packageCode;

}
