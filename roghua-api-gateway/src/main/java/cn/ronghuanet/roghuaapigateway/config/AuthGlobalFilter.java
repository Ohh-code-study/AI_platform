package cn.ronghuanet.roghuaapigateway.config;

import cn.ronghuanet.roghuaapigateway.properties.GatewayAuthProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;

/**
 * 网关全局鉴权过滤器。
 *
 * <p>顺序：白名单放行 → 取 Bearer → 验签 → 校验 realm → 透传 X-User-*（先删防伪造）。</p>
 */
@Component
public class AuthGlobalFilter implements GlobalFilter, Ordered {

    private final GatewayAuthProperties properties;
    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    public AuthGlobalFilter(GatewayAuthProperties properties) {
        this.properties = properties;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();

        // 预检与白名单：不验 Token，直接转下游
        if (HttpMethod.OPTIONS.equals(request.getMethod()) || isWhiteList(path)) {
            return chain.filter(exchange);
        }

        String authorization = request.getHeaders().getFirst("Authorization");
        if (!StringUtils.hasText(authorization) || !authorization.startsWith("Bearer ")) {
            return reject(exchange, HttpStatus.UNAUTHORIZED, "缺少认证 Token，请先登录");
        }

        Claims claims;
        try {
            claims = Jwts.parserBuilder()
                    .setSigningKey(properties.getJwtSecret().getBytes(StandardCharsets.UTF_8))
                    .build()
                    .parseClaimsJws(authorization.substring(7))
                    .getBody();
        } catch (Exception e) {
            return reject(exchange, HttpStatus.UNAUTHORIZED, "Token 无效或已过期，请重新登录");
        }

        String tokenRealm = String.valueOf(claims.get("realm"));
        String requiredRealm = requiredRealm(path);
        if (requiredRealm != null && !requiredRealm.equalsIgnoreCase(tokenRealm)) {
            return reject(exchange, HttpStatus.FORBIDDEN, "该令牌不属于当前端的访问范围");
        }

        // 先删客户端可能伪造的同名头，再写入网关解析出的真实身份
        ServerHttpRequest mutated = request.mutate()
                .headers(headers -> {
                    headers.remove("X-User-Id");
                    headers.remove("X-Tenant-Id");
                    headers.remove("X-Username");
                    headers.remove("X-Realm");
                    headers.remove("X-Client-Id");
                    headers.remove("X-Sid");
                    headers.set("X-User-Id", String.valueOf(claims.get("userId")));
                    headers.set("X-Tenant-Id", String.valueOf(claims.get("tenantId")));
                    headers.set("X-Username", String.valueOf(claims.get("username")));
                    headers.set("X-Realm", tokenRealm);
                    headers.set("X-Client-Id", String.valueOf(claims.get("aud")));
                    headers.set("X-Sid", String.valueOf(claims.get("sid")));
                })
                .build();
        return chain.filter(exchange.mutate().request(mutated).build());
    }

    @Override
    public int getOrder() {
        return 1;
    }

    private boolean isWhiteList(String path) {
        for (String pattern : properties.getWhiteList()) {
            if (StringUtils.hasText(pattern) && pathMatcher.match(pattern, path)) {
                return true;
            }
        }
        return false;
    }

    private String requiredRealm(String path) {
        for (GatewayAuthProperties.RealmRoute route : properties.getRealmRoutes()) {
            if (route != null
                    && StringUtils.hasText(route.getPattern())
                    && pathMatcher.match(route.getPattern(), path)) {
                return route.getRealm();
            }
        }
        return null;
    }

    private Mono<Void> reject(ServerWebExchange exchange, HttpStatus status, String message) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(status);
        response.getHeaders().setContentType(
                new MediaType(MediaType.APPLICATION_JSON, StandardCharsets.UTF_8));
        byte[] body = ("{\"code\":" + status.value() + ",\"message\":\"" + message + "\"}")
                .getBytes(StandardCharsets.UTF_8);
        DataBuffer buffer = response.bufferFactory().wrap(body);
        return response.writeWith(Mono.just(buffer));
    }
}
