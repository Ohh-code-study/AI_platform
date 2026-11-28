package cn.ronghuanet.auth.domain;

import cn.ronghuanet.basic.base.TenantEntity;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 权限表实体。
 */
@Data
@Schema(description = "权限")
public class SysPermission implements TenantEntity {

    /** 主键ID */
    @Schema(description = "主键ID")
    private Long id;

    /** 租户ID */
    @Schema(description = "租户ID")
    private Long tenantId;

    /** app_id */
    @Schema(description = "app_id")
    private Long appId;

    /** 权限标识，如 system:user:add */
    @Schema(description = "权限标识，如 system:user:add")
    private String permCode;

    /** perm_name */
    @Schema(description = "perm_name")
    private String permName;

    /** 1接口 2操作 3数据 */
    @Schema(description = "1接口 2操作 3数据")
    private Integer resourceType;

    /** http_method */
    @Schema(description = "http_method")
    private String httpMethod;

    /** api_path */
    @Schema(description = "api_path")
    private String apiPath;

    /** status */
    @Schema(description = "status")
    private Integer status;

    /** 创建时间 */
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}
