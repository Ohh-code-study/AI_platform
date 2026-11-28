package cn.ronghuanet.org.domain;

import cn.ronghuanet.basic.base.TenantEntity;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 客户表实体。
 */
@Data
@Schema(description = "客户")
public class OrgCustomer implements TenantEntity {

    /** 主键ID */
    @Schema(description = "主键ID")
    private Long id;

    /** 固定为平台租户 0 */
    @Schema(description = "固定为平台租户 0")
    private Long tenantId;

    /** user_id */
    @Schema(description = "user_id")
    private Long userId;

    /** 0未知 1男 2女 */
    @Schema(description = "0未知 1男 2女")
    private Integer gender;

    /** birthday */
    @Schema(description = "birthday")
    private LocalDate birthday;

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

    /** cancel_apply_time */
    @Schema(description = "cancel_apply_time")
    private LocalDateTime cancelApplyTime;

    /** 创建时间 */
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    /** 更新时间 */
    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

}
