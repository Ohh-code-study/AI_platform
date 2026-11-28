package cn.ronghuanet.org.domain;

import cn.ronghuanet.basic.base.TenantEntity;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 导入任务表实体。
 */
@Data
@Schema(description = "导入任务")
public class OrgImportTask implements TenantEntity {

    /** 主键ID */
    @Schema(description = "主键ID")
    private Long id;

    /** 租户ID */
    @Schema(description = "租户ID")
    private Long tenantId;

    /** employee/role */
    @Schema(description = "employee/role")
    private String taskType;

    /** file_name */
    @Schema(description = "file_name")
    private String fileName;

    /** total_count */
    @Schema(description = "total_count")
    private Integer totalCount;

    /** success_count */
    @Schema(description = "success_count")
    private Integer successCount;

    /** fail_count */
    @Schema(description = "fail_count")
    private Integer failCount;

    /** 0待处理 1处理中 2完成 3失败 */
    @Schema(description = "0待处理 1处理中 2完成 3失败")
    private Integer status;

    /** 失败明细文件地址 */
    @Schema(description = "失败明细文件地址")
    private String errorFile;

    /** create_by */
    @Schema(description = "create_by")
    private Long createBy;

    /** 创建时间 */
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}
