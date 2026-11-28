package cn.ronghuanet.org.domain;

import cn.ronghuanet.basic.base.TenantEntity;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 员工表实体。
 */
@Data
@Schema(description = "员工")
public class OrgEmployee implements TenantEntity {

    /** 主键ID */
    @Schema(description = "主键ID")
    private Long id;

    /** 租户ID */
    @Schema(description = "租户ID")
    private Long tenantId;

    /** 关联 org_user.id */
    @Schema(description = "关联 org_user.id")
    private Long userId;

    /** 工号 */
    @Schema(description = "工号")
    private String empNo;

    /** dept_id */
    @Schema(description = "dept_id")
    private Long deptId;

    /** 岗位 */
    @Schema(description = "岗位")
    private String position;

    /** 职级 */
    @Schema(description = "职级")
    private String jobLevel;

    /** 直属上级 user_id */
    @Schema(description = "直属上级 user_id")
    private Long leaderId;

    /** 入职日期 */
    @Schema(description = "入职日期")
    private LocalDate hireDate;

    /** 离职日期 */
    @Schema(description = "离职日期")
    private LocalDate leaveDate;

    /** 1待入职 2在职 3离职 */
    @Schema(description = "1待入职 2在职 3离职")
    private Integer employStatus;

    /** local/wecom/dingtalk/import/invite */
    @Schema(description = "local/wecom/dingtalk/import/invite")
    private String source;

    /** 外部成员ID */
    @Schema(description = "外部成员ID")
    private String sourceId;

    /** 创建时间 */
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    /** 更新时间 */
    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

    /** 逻辑删除标记：0未删除 1已删除 */
    @Schema(description = "逻辑删除标记：0未删除 1已删除")
    private Integer deleted;

}
