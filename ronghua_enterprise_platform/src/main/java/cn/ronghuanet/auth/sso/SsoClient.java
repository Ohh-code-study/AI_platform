package cn.ronghuanet.auth.sso;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * SSO 客户端（前端应用）配置。
 */
@Data
public class SsoClient {

    /** 客户端 ID，对应前端 VITE_CLIENT_ID */
    private String clientId;

    /** 登录域：PLATFORM / B / C */
    private String realm;

    /** 对应 sys_app.id，用于菜单与权限过滤 */
    private Long appId;

    /** 该客户端没有会话时，跳转到的登录页 */
    private String loginUrl;

    /** 允许的回调地址，必须完全匹配 */
    private List<String> redirectUris = new ArrayList<>();
}
