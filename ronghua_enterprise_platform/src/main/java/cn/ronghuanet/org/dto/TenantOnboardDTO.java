package cn.ronghuanet.org.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 租户入驻入参：平台代开 onboard 与企业自助 apply 共用。
 */
@Data
@Schema(description = "租户入驻参数")
public class TenantOnboardDTO {

    @NotBlank(message = "租户编码不能为空")
    @Size(max = 32, message = "租户编码长度不能超过 32")
    @Schema(description = "租户编码，登录时用于识别企业", requiredMode = Schema.RequiredMode.REQUIRED)
    private String tenantCode;

    @NotBlank(message = "企业名称不能为空")
    @Size(max = 64, message = "企业名称长度不能超过 64")
    @Schema(description = "企业名称", requiredMode = Schema.RequiredMode.REQUIRED)
    private String tenantName;

    @Size(max = 32)
    @Schema(description = "联系人")
    private String contactName;

    @Size(max = 20)
    @Schema(description = "联系电话")
    private String contactPhone;

    @Size(max = 32)
    @Schema(description = "套餐编码，默认 basic")
    private String packageCode;

    @Schema(description = "账号上限，-1 表示不限")
    private Integer userLimit;

    @Schema(description = "AI 额度总量")
    private Long aiQuota;

    @Schema(description = "租户到期时间")
    private LocalDateTime expireTime;

    @NotBlank(message = "超管登录名不能为空")
    @Size(max = 64, message = "超管登录名长度不能超过 64")
    @Schema(description = "超级管理员登录名", requiredMode = Schema.RequiredMode.REQUIRED)
    private String adminUsername;

    @Size(min = 6, max = 100, message = "初始密码长度需在 6~100 位之间")
    @Schema(description = "超管初始密码；自助申请必填")
    private String adminPassword;

    @Size(max = 64)
    @Schema(description = "根部门名称，默认使用企业名称")
    private String deptName;

    @Size(max = 64)
    @Schema(description = "超管工号，默认使用登录名")
    private String empNo;

    @Size(max = 64)
    @Schema(description = "超管岗位，默认“超级管理员”")
    private String position;

    @Size(max = 32)
    @Schema(description = "超管职级")
    private String jobLevel;

    @Schema(description = "平台代开时要开通的应用 ID")
    private List<Long> appIds;

    @Schema(description = "超管要绑定的角色 ID")
    private List<Long> roleIds;
}
