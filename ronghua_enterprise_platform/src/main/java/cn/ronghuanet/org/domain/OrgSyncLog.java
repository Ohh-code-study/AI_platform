package cn.ronghuanet.org.domain;

import cn.ronghuanet.basic.base.TenantEntity;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 同步日志表实体。
 */
@Data
@Schema(description = "同步日志")
public class OrgSyncLog implements TenantEntity {

    /** 主键ID */
    @Schema(description = "主键ID")
    private Long id;

    /** 租户ID */
    @Schema(description = "租户ID")
    private Long tenantId;

    /** provider */
    @Schema(description = "provider")
    private String provider;

    /** 1全量 2增量 3手动 */
    @Schema(description = "1全量 2增量 3手动")
    private Integer syncType;

    /** total_count */
    @Schema(description = "total_count")
    private Integer totalCount;

    /** create_count */
    @Schema(description = "create_count")
    private Integer createCount;

    /** update_count */
    @Schema(description = "update_count")
    private Integer updateCount;

    /** disable_count */
    @Schema(description = "disable_count")
    private Integer disableCount;

    /** fail_count */
    @Schema(description = "fail_count")
    private Integer failCount;

    /** 0进行中 1成功 2部分失败 3失败 */
    @Schema(description = "0进行中 1成功 2部分失败 3失败")
    private Integer status;

    /** error_msg */
    @Schema(description = "error_msg")
    private String errorMsg;

    /** 失败明细 */
    @Schema(description = "失败明细")
    private String detail;

    /** start_time */
    @Schema(description = "start_time")
    private LocalDateTime startTime;

    /** end_time */
    @Schema(description = "end_time")
    private LocalDateTime endTime;

}
