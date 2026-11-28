package cn.ronghuanet.auth.sso.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 一次性授权码，Redis 键：auth:{realm}:code:{code}。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SsoCode {

    private String sid;
    private Long userId;
    private Long tenantId;
    private String username;
    private String clientId;
    private String realm;
    private String redirectUri;
}
