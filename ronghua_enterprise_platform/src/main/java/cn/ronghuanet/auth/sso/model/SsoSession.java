package cn.ronghuanet.auth.sso.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashMap;
import java.util.Map;

/**
 * 认证中心全局会话，Redis 键：auth:{realm}:sid:{sid}。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SsoSession {

    private String sid;
    private Long userId;
    private Long tenantId;
    private String username;
    private String clientId;
    private String realm;

    /**
     * 每个客户端各自保存 refreshToken。
     * 同域多应用（如 5173 / 5175）共用 SID，但刷新令牌互不覆盖。
     */
    private Map<String, String> refreshTokens = new HashMap<>();

    /** 最近活跃时间（epoch millis），用于说明 / 排障 */
    private long lastActiveAt;
}
