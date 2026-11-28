package cn.ronghuanet.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "一次性 code 换 Token 参数")
public class TokenRequest {

    @NotBlank(message = "code 不能为空")
    @Schema(description = "SSO 回调带回的一次性 code", requiredMode = Schema.RequiredMode.REQUIRED)
    private String code;

    @NotBlank(message = "clientId 不能为空")
    @Schema(description = "客户端 ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private String clientId;

    @NotBlank(message = "redirectUri 不能为空")
    @Schema(description = "与授权时完全一致的回调地址", requiredMode = Schema.RequiredMode.REQUIRED)
    private String redirectUri;
}
