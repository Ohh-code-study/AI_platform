package cn.ronghuanet.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "SSO Token 响应")
public class TokenResponse {

    @Schema(description = "JWT accessToken")
    private String accessToken;

    @Schema(description = "refreshToken，用于续期")
    private String refreshToken;

    @Schema(description = "令牌类型，固定 Bearer")
    private String tokenType;

    @Schema(description = "accessToken 有效期（秒）")
    private long expiresIn;

    @Schema(description = "登录域")
    private String realm;

    @Schema(description = "客户端 ID")
    private String clientId;

    @Schema(description = "用户 ID")
    private Long userId;

    @Schema(description = "租户 ID")
    private Long tenantId;

    @Schema(description = "登录名")
    private String username;
}
