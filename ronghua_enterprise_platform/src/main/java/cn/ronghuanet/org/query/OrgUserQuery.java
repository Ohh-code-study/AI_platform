package cn.ronghuanet.org.query;

import cn.ronghuanet.basic.PageQuery;
import cn.ronghuanet.basic.base.TenantScopedQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "用户分页查询条件")
public class OrgUserQuery extends PageQuery implements TenantScopedQuery {

    /** 租户ID（可选） */
    @Schema(description = "租户ID（可选）")
    private Long tenantId;

    /** 关键字（用户名/姓名/手机号/邮箱） */
    @Schema(description = "关键字（用户名/姓名/手机号/邮箱）")
    private String keyword;

    /** 所属部门，2C 为空 */
    @Schema(description = "所属部门，2C 为空")
    private Long deptId;

    /** 1企业员工 2C端用户 3平台运营 */
    @Schema(description = "1企业员工 2C端用户 3平台运营")
    private Integer userType;

    /** 0停用 1正常 2待激活 3已离职 4注销中/已注销 */
    @Schema(description = "0停用 1正常 2待激活 3已离职 4注销中/已注销")
    private Integer status;

}
