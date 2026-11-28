package cn.ronghuanet.crm.auth.domain;

import lombok.Data;

@Data
public class SysRole {

    private Long id;
    private Long tenantId;
    private Long appId;
    private String roleCode;
    private String roleName;
    private Integer roleType;
    private Integer dataScope;
    private Integer sort;
    private Integer status;
}
