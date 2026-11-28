package cn.ronghuanet.org.domain;

import cn.ronghuanet.basic.base.BaseEntity;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 租户表实体。
 */
@Data
@Schema(description = "租户")
public class OrgTenant implements BaseEntity {

    /** 租户ID */
    @Schema(description = "租户ID")
    private Long id;

    /** 租户编码，登录时用于识别租户 */
    @Schema(description = "租户编码，登录时用于识别租户")
    private String tenantCode;

    /** 企业名称 */
    @Schema(description = "企业名称")
    private String tenantName;

    /** 联系人 */
    @Schema(description = "联系人")
    private String contactName;

    /** 联系电话 */
    @Schema(description = "联系电话")
    private String contactPhone;

    /** 企业微信 CorpID，仅用于登录时反查租户，完整凭证在 org_sync_config */
    @Schema(description = "企业微信 CorpID，仅用于登录时反查租户，完整凭证在 org_sync_config")
    private String corpId;

    /** 套餐编码 */
    @Schema(description = "套餐编码")
    private String packageCode;

    /** 账号上限，-1 表示不限 */
    @Schema(description = "账号上限，-1 表示不限")
    private Integer userLimit;

    /** AI 额度总量 */
    @Schema(description = "AI 额度总量")
    private Long aiQuota;

    /** 0冻结 1正常 2待审核 3已注销 */
    @Schema(description = "0冻结 1正常 2待审核 3已注销")
    private Integer status;

    /** 到期时间 */
    @Schema(description = "到期时间")
    private LocalDateTime expireTime;

    /** 创建时间 */
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    /** 更新时间 */
    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

    /** 0未删除 1已删除 */
    @Schema(description = "0未删除 1已删除")
    private Integer deleted;

}
