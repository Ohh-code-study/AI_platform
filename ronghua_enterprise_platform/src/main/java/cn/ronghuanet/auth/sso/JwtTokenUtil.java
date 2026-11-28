package cn.ronghuanet.auth.sso;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * 自研 SSO 的 JWT 签发与解析。
 *
 * <p>使用对称密钥 auth.jwt.secret，必须与网关 gateway.auth.jwt-secret 完全一致；
 * payload 含 userId、tenantId、username、sid、realm、aud(=clientId)。</p>
 */
@Component
public class JwtTokenUtil {

    private final SecretKey key;

    public JwtTokenUtil(@Value("${auth.jwt.secret}") String secret) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    public String createAccessToken(Long userId, Long tenantId, String username,
                                    String sid, String realm, String clientId, long ttlSeconds) {
        Date now = new Date();
        return Jwts.builder()
                .setSubject(username)
                .claim("userId", userId)
                .claim("tenantId", tenantId)
                .claim("username", username)
                .claim("sid", sid)
                .claim("realm", realm)
                .claim("aud", clientId)
                .setIssuedAt(now)
                .setExpiration(new Date(now.getTime() + ttlSeconds * 1000))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    public Claims parse(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
}
