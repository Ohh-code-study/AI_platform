package cn.ronghuanet.org.domain;

import cn.ronghuanet.basic.base.TenantEntity;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Data;

/**
 * 用户表实体。
 */
@Data
@Schema(description = "用户")
public class OrgUser implements TenantEntity {

    /** 主键ID */
    @Schema(description = "主键ID")
    private Long id;

    /** 2C 用户固定为平台租户 0 */
    @Schema(description = "2C 用户固定为平台租户 0")
    private Long tenantId;

    /** 登录名/工号 */
    @Schema(description = "登录名/工号")
    private String username;

    /** 姓名/昵称 */
    @Schema(description = "姓名/昵称")
    private String nickname;

    /** 手机号 */
    @Schema(description = "手机号")
    private String phone;

    /** email */
    @Schema(description = "email")
    private String email;

    /** BCrypt 密文，企业SSO用户为空 */
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @Schema(description = "BCrypt 密文，企业SSO用户为空", accessMode = Schema.AccessMode.WRITE_ONLY)
    private String password;

    /** avatar */
    @Schema(description = "avatar")
    private String avatar;

    /** 所属部门，2C 为空 */
    @Schema(description = "所属部门，2C 为空")
    private Long deptId;

    /** 1企业员工 2C端用户 3平台运营 */
    @Schema(description = "1企业员工 2C端用户 3平台运营")
    private Integer userType;

    /** 0停用 1正常 2待激活 3已离职 4注销中/已注销 */
    @Schema(description = "0停用 1正常 2待激活 3已离职 4注销中/已注销")
    private Integer status;

    /** 密码最后修改时间，用于强制改密 */
    @Schema(description = "密码最后修改时间，用于强制改密")
    private LocalDateTime pwdUpdateTime;

    /** last_login_time */
    @Schema(description = "last_login_time")
    private LocalDateTime lastLoginTime;

    /** 创建时间 */
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    /** 更新时间 */
    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

    /** 逻辑删除标记：0未删除 1已删除 */
    @Schema(description = "逻辑删除标记：0未删除 1已删除")
    private Integer deleted;

    /** 关联角色ID列表（非表字段，前端分配角色用） */
    @Schema(description = "关联角色ID列表（非表字段）")
    private List<Long> roleIds;

}
