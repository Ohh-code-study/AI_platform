package cn.ronghuanet.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "刷新 Token 参数")
public class RefreshRequest {

    @NotBlank(message = "refreshToken 不能为空")
    @Schema(description = "登录/换票时下发的 refreshToken", requiredMode = Schema.RequiredMode.REQUIRED)
    private String refreshToken;

    @NotBlank(message = "clientId 不能为空")
    @Schema(description = "客户端 ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private String clientId;
}
