package cn.ronghuanet.org.domain;

import cn.ronghuanet.basic.base.TenantEntity;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * 部门表实体。
 */
@Data
@Schema(description = "部门")
public class OrgDept implements TenantEntity {

    /** 主键ID */
    @Schema(description = "主键ID")
    private Long id;

    /** 租户ID */
    @Schema(description = "租户ID")
    private Long tenantId;

    /** 上级部门，0 为根 */
    @Schema(description = "上级部门，0 为根")
    private Long parentId;

    /** 祖级路径，如 0,1,5 */
    @Schema(description = "祖级路径，如 0,1,5")
    private String ancestors;

    /** dept_name */
    @Schema(description = "dept_name")
    private String deptName;

    /** 部门编码（HR/企微） */
    @Schema(description = "部门编码（HR/企微）")
    private String deptCode;

    /** 负责人用户ID */
    @Schema(description = "负责人用户ID")
    private Long leaderId;

    /** local/wecom/dingtalk */
    @Schema(description = "local/wecom/dingtalk")
    private String source;

    /** 外部部门ID */
    @Schema(description = "外部部门ID")
    private String sourceId;

    /** sort */
    @Schema(description = "sort")
    private Integer sort;

    /** 0停用 1正常 */
    @Schema(description = "0停用 1正常")
    private Integer status;

    /** 创建时间 */
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    /** 更新时间 */
    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

    /** 逻辑删除标记：0未删除 1已删除 */
    @Schema(description = "逻辑删除标记：0未删除 1已删除")
    private Integer deleted;

}
