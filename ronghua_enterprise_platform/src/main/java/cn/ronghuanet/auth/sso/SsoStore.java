package cn.ronghuanet.auth.sso;

import cn.ronghuanet.auth.sso.model.SsoCode;
import cn.ronghuanet.auth.sso.model.SsoRefresh;
import cn.ronghuanet.auth.sso.model.SsoSession;
import cn.ronghuanet.basic.BusinessException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;

/**
 * SSO 会话存储：SID / code / refreshToken 全部按 realm 隔离。
 *
 * <p>键名：auth:{realm}:sid:{sid}、auth:{realm}:code:{code}、auth:{realm}:refresh:{token}。</p>
 */
@Component
@RequiredArgsConstructor
public class SsoStore {

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;
    private final SsoProperties properties;

    public void saveSession(SsoSession session) {
        set(key(session.getRealm(), "sid", session.getSid()), session, properties.getSidTtl());
    }

    public SsoSession getSession(String realm, String sid) {
        return get(key(realm, "sid", sid), SsoSession.class);
    }

    public void touchSession(String realm, String sid) {
        redisTemplate.expire(key(realm, "sid", sid), Duration.ofSeconds(properties.getSidTtl()));
    }

    public void deleteSession(String realm, String sid) {
        redisTemplate.delete(key(realm, "sid", sid));
    }

    public void saveCode(String realm, String code, SsoCode value) {
        set(key(realm, "code", code), value, properties.getCodeTtl());
    }

    public SsoCode consumeCode(String realm, String code) {
        String key = key(realm, "code", code);
        SsoCode value = get(key, SsoCode.class);
        if (value != null) {
            redisTemplate.delete(key);
        }
        return value;
    }

    public void saveRefresh(String realm, String refreshToken, SsoRefresh value) {
        set(key(realm, "refresh", refreshToken), value, properties.getRefreshTokenTtl());
    }

    public SsoRefresh getRefresh(String realm, String refreshToken) {
        return get(key(realm, "refresh", refreshToken), SsoRefresh.class);
    }

    public void deleteRefresh(String realm, String refreshToken) {
        redisTemplate.delete(key(realm, "refresh", refreshToken));
    }

    private void set(String key, Object value, long ttlSeconds) {
        try {
            redisTemplate.opsForValue()
                    .set(key, objectMapper.writeValueAsString(value), Duration.ofSeconds(ttlSeconds));
        } catch (Exception e) {
            throw new BusinessException("认证会话写入失败，请确认 Redis 已启动");
        }
    }

    private <T> T get(String key, Class<T> type) {
        String json = redisTemplate.opsForValue().get(key);
        if (json == null) {
            return null;
        }
        try {
            return objectMapper.readValue(json, type);
        } catch (Exception e) {
            throw new BusinessException("认证会话解析失败");
        }
    }

    private String key(String realm, String type, String id) {
        return "auth:" + realm + ":" + type + ":" + id;
    }
}
