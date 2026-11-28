package cn.ronghuanet.auth.domain;

import cn.ronghuanet.basic.base.TenantEntity;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 租户应用表实体。
 */
@Data
@Schema(description = "租户应用")
public class SysTenantApp implements TenantEntity {

    /** 主键ID */
    @Schema(description = "主键ID")
    private Long id;

    /** 租户ID */
    @Schema(description = "租户ID")
    private Long tenantId;

    /** sys_app.id */
    @Schema(description = "sys_app.id")
    private Long appId;

    /** 0停用 1开通 */
    @Schema(description = "0停用 1开通")
    private Integer status;

    /** PLATFORM/PACKAGE/MANUAL */
    @Schema(description = "PLATFORM/PACKAGE/MANUAL")
    private String grantSource;

    /** 开通到期时间，空为不限 */
    @Schema(description = "开通到期时间，空为不限")
    private LocalDateTime expireTime;

    /** create_by */
    @Schema(description = "create_by")
    private Long createBy;

    /** 创建时间 */
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    /** 更新时间 */
    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

}
