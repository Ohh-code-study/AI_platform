package cn.ronghuanet.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "SSO 登录参数")
public class LoginRequest {

    @NotBlank(message = "用户名不能为空")
    @Schema(description = "登录名", requiredMode = Schema.RequiredMode.REQUIRED)
    private String username;

    @NotBlank(message = "密码不能为空")
    @Schema(description = "密码", requiredMode = Schema.RequiredMode.REQUIRED)
    private String password;

    @NotBlank(message = "clientId 不能为空")
    @Schema(description = "客户端 ID，如 ronghua-admin", requiredMode = Schema.RequiredMode.REQUIRED)
    private String clientId;

    @Schema(description = "登录域：PLATFORM / B / C；为空时取客户端配置")
    private String realm;
}
