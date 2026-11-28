package cn.ronghuanet.org.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 租户入驻审核入参。
 */
@Data
@Schema(description = "租户入驻审核参数")
public class TenantAuditDTO {

    @NotNull(message = "审核结果不能为空")
    @Schema(description = "true 通过；false 驳回", requiredMode = Schema.RequiredMode.REQUIRED)
    private Boolean approved;

    @Size(max = 500, message = "审核备注不能超过 500 字")
    @Schema(description = "审核备注")
    private String remark;
}
