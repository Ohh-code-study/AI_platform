package cn.ronghuanet.roghuaapigateway.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

/**
 * 网关鉴权配置：gateway.auth.*
 */
@Data
@ConfigurationProperties(prefix = "gateway.auth")
public class GatewayAuthProperties {

    /** 与业务 auth.jwt.secret 完全一致 */
    private String jwtSecret;

    /** 不校验 Token 的路径，支持 Ant 风格 */
    private List<String> whiteList = new ArrayList<>();

    /** 路径模式 → 要求的登录域 */
    private List<RealmRoute> realmRoutes = new ArrayList<>();

    @Data
    public static class RealmRoute {
        private String pattern;
        private String realm;
    }
}
