package cn.ronghuanet.auth.security;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.List;
import java.util.Set;

/**
 * 用户权限码缓存：auth:perm:codes:{userId}:{appId}。
 *
 * <p>角色/菜单/权限/用户角色变更后调用 {@link #evictAll()}，避免改了授权仍旧码。</p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PermissionCache {

    private static final String PREFIX = "auth:perm:codes:";

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    @Value("${auth.permission.cache-ttl:300}")
    private long ttlSeconds;

    public List<String> get(Long userId, Long appId) {
        try {
            String json = redisTemplate.opsForValue().get(key(userId, appId));
            if (json == null) {
                return null;
            }
            return objectMapper.readValue(json, new TypeReference<List<String>>() {
            });
        } catch (Exception e) {
            log.warn("读取权限缓存失败：{}", e.getMessage());
            return null;
        }
    }

    public void put(Long userId, Long appId, List<String> codes) {
        try {
            redisTemplate.opsForValue().set(
                    key(userId, appId),
                    objectMapper.writeValueAsString(codes),
                    Duration.ofSeconds(ttlSeconds));
        } catch (Exception e) {
            log.warn("写入权限缓存失败：{}", e.getMessage());
        }
    }

    public void evictAll() {
        try {
            Set<String> keys = redisTemplate.keys(PREFIX + "*");
            if (keys != null && !keys.isEmpty()) {
                redisTemplate.delete(keys);
            }
        } catch (Exception e) {
            log.warn("清理权限缓存失败：{}", e.getMessage());
        }
    }

    public void evictUser(Long userId) {
        if (userId == null) {
            return;
        }
        try {
            Set<String> keys = redisTemplate.keys(PREFIX + userId + ":*");
            if (keys != null && !keys.isEmpty()) {
                redisTemplate.delete(keys);
            }
        } catch (Exception e) {
            log.warn("清理用户权限缓存失败：{}", e.getMessage());
        }
    }

    private String key(Long userId, Long appId) {
        return PREFIX + userId + ":" + appId;
    }
}
