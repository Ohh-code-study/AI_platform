package cn.ronghuanet.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 应用创建结果：客户端标识 + 仅此一次返回的明文密钥。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "应用创建结果（密钥仅返回一次）")
public class AppCreateResult {

    @Schema(description = "应用主键")
    private Long id;

    @Schema(description = "客户端 ID（app_key）")
    private String appKey;

    @Schema(description = "客户端密钥明文，仅创建时返回一次")
    private String appSecret;
}
