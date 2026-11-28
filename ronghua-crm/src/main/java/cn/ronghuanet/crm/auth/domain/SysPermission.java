package cn.ronghuanet.crm.auth.domain;

import lombok.Data;

@Data
public class SysPermission {

    private Long id;
    private Long tenantId;
    private Long appId;
    private String permCode;
    private String permName;
    private Integer resourceType;
    private String httpMethod;
    private String apiPath;
    private Integer status;
}
