package cn.ronghuanet.auth.sso;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * 自研 SSO 配置，对应 application.yml 的 auth.sso.*。
 */
@Data
@Component
@ConfigurationProperties(prefix = "auth.sso")
public class SsoProperties {

    /** accessToken 有效期（秒） */
    private long accessTokenTtl = 900;

    /** refreshToken 有效期（秒） */
    private long refreshTokenTtl = 604800;

    /** SID 的空闲有效期（秒），每次 sso/refresh 滑动续期 */
    private long sidTtl = 900;

    /** 一次性 code 有效期（秒） */
    private long codeTtl = 30;

    /** Cookie 名前缀，最终名称为 SID_PLATFORM / SID_B / SID_C */
    private String cookiePrefix = "SID_";

    /** Cookie 域，本地留空即可 */
    private String cookieDomain = "";

    /** 已登记的客户端 */
    private List<SsoClient> clients = new ArrayList<>();

    public SsoClient findClient(String clientId) {
        if (!StringUtils.hasText(clientId)) {
            return null;
        }
        return clients.stream()
                .filter(client -> clientId.equals(client.getClientId()))
                .findFirst()
                .orElse(null);
    }
}
