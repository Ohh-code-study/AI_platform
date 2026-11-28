package cn.ronghuanet.auth.domain;

import cn.ronghuanet.basic.base.TenantEntity;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 应用表实体。
 */
@Data
@Schema(description = "应用")
public class SysApp implements TenantEntity {

    /** 主键ID */
    @Schema(description = "主键ID")
    private Long id;

    /** 所属租户，0 表示平台级应用 */
    @Schema(description = "所属租户，0 表示平台级应用")
    private Long tenantId;

    /** 客户端ID（client_id） */
    @Schema(description = "客户端ID（client_id）")
    private String appKey;

    /** 客户端密钥，存 {bcrypt} 密文，明文只在创建/重置时返回一次 */
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @Schema(description = "客户端密钥，存 {bcrypt} 密文，明文只在创建/重置时返回一次", accessMode = Schema.AccessMode.WRITE_ONLY)
    private String appSecret;

    /** 应用名称 */
    @Schema(description = "应用名称")
    private String appName;

    /** 1 Web 2 App 3 服务端 */
    @Schema(description = "1 Web 2 App 3 服务端")
    private Integer appType;

    /** 回调地址，多个用英文逗号分隔 */
    @Schema(description = "回调地址，多个用英文逗号分隔")
    private String redirectUri;

    /** 授权模式，映射 RegisteredClient */
    @Schema(description = "授权模式，映射 RegisteredClient")
    private String grantTypes;

    /** 允许申请的 scope，多个用英文逗号分隔 */
    @Schema(description = "允许申请的 scope，多个用英文逗号分隔")
    private String scopes;

    /** Access Token 有效期（秒） */
    @Schema(description = "Access Token 有效期（秒）")
    private Integer accessTokenTtl;

    /** Refresh Token 有效期（秒） */
    @Schema(description = "Refresh Token 有效期（秒）")
    private Integer refreshTokenTtl;

    /** 0停用 1启用 */
    @Schema(description = "0停用 1启用")
    private Integer status;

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
