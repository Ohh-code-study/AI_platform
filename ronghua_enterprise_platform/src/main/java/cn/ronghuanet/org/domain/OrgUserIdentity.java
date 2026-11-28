package cn.ronghuanet.org.domain;

import cn.ronghuanet.basic.base.TenantEntity;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 用户身份表实体。
 */
@Data
@Schema(description = "用户身份")
public class OrgUserIdentity implements TenantEntity {

    /** 主键ID */
    @Schema(description = "主键ID")
    private Long id;

    /** 租户ID */
    @Schema(description = "租户ID")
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

    /** 跨应用统一标识（微信 unionid） */
    @Schema(description = "跨应用统一标识（微信 unionid）")
    private String unionId;

    /** 昵称、头像、部门等原始信息 */
    @Schema(description = "昵称、头像、部门等原始信息")
    private String extra;

    /** 创建时间 */
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}
