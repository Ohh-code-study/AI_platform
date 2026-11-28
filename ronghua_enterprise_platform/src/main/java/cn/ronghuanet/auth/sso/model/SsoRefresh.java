package cn.ronghuanet.auth.sso.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * refreshToken 索引，Redis 键：auth:{realm}:refresh:{refreshToken}。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SsoRefresh {

    private String sid;
    private Long userId;
    private Long tenantId;
    private String clientId;
    private String realm;
}
