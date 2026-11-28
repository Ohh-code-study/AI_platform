package cn.ronghuanet.org.domain;

import cn.ronghuanet.basic.base.TenantEntity;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 邀请表实体。
 */
@Data
@Schema(description = "邀请")
public class OrgInvite implements TenantEntity {

    /** 主键ID */
    @Schema(description = "主键ID")
    private Long id;

    /** 租户ID */
    @Schema(description = "租户ID")
    private Long tenantId;

    /** 邀请令牌 */
    @Schema(description = "邀请令牌")
    private String token;

    /** dept_id */
    @Schema(description = "dept_id")
    private Long deptId;

    /** 入职后默认角色 */
    @Schema(description = "入职后默认角色")
    private String roleIds;

    /** 1员工 2管理员 */
    @Schema(description = "1员工 2管理员")
    private Integer inviteType;

    /** expire_time */
    @Schema(description = "expire_time")
    private LocalDateTime expireTime;

    /** 使用人 user_id */
    @Schema(description = "使用人 user_id")
    private Long usedBy;

    /** used_time */
    @Schema(description = "used_time")
    private LocalDateTime usedTime;

    /** create_by */
    @Schema(description = "create_by")
    private Long createBy;

    /** 创建时间 */
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}
