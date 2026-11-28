package cn.ronghuanet.crm.auth.domain;

import lombok.Data;

@Data
public class SysMenu {

    private Long id;
    private Long tenantId;
    private Long appId;
    private Long parentId;
    private String menuName;
    private Integer menuType;
    private String path;
    private String component;
    private String icon;
    private String permCode;
    private Integer sort;
    private Integer visible;
    private Integer status;
}
