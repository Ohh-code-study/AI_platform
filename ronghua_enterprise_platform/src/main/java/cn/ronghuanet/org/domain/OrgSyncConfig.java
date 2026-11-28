package cn.ronghuanet.org.domain;

import cn.ronghuanet.basic.base.TenantEntity;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 同步配置表实体。
 */
@Data
@Schema(description = "同步配置")
public class OrgSyncConfig implements TenantEntity {

    /** 主键ID */
    @Schema(description = "主键ID")
    private Long id;

    /** 租户ID */
    @Schema(description = "租户ID")
    private Long tenantId;

    /** wecom/dingtalk/hr */
    @Schema(description = "wecom/dingtalk/hr")
    private String provider;

    /** corp_id */
    @Schema(description = "corp_id")
    private String corpId;

    /** agent_id */
    @Schema(description = "agent_id")
    private String agentId;

    /** 加密后的应用 Secret */
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @Schema(description = "加密后的应用 Secret", accessMode = Schema.AccessMode.WRITE_ONLY)
    private String secretCipher;

    /** 同步范围（部门ID列表），空为全量 */
    @Schema(description = "同步范围（部门ID列表），空为全量")
    private String syncScope;

    /** 定时表达式 */
    @Schema(description = "定时表达式")
    private String syncCron;

    /** status */
    @Schema(description = "status")
    private Integer status;

    /** last_sync_time */
    @Schema(description = "last_sync_time")
    private LocalDateTime lastSyncTime;

    /** 创建时间 */
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    /** 更新时间 */
    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

}
