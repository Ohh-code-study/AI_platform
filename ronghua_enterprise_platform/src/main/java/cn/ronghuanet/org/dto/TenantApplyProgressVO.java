package cn.ronghuanet.org.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 自助入驻申请进度。
 */
@Data
@Schema(description = "自助入驻申请进度")
public class TenantApplyProgressVO {

    @Schema(description = "租户编码")
    private String tenantCode;

    @Schema(description = "企业名称")
    private String tenantName;

    @Schema(description = "状态：1 启用 2 待审核 4 驳回")
    private Integer status;

    @Schema(description = "状态说明")
    private String statusText;

    @Schema(description = "申请时间")
    private LocalDateTime createTime;
}
