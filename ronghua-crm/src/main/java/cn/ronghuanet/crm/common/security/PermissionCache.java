package cn.ronghuanet.crm.common.security;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.List;

/**
 * 与平台共用同一 Redis key：auth:perm:codes:{userId}:{appId}。
 * 平台侧改角色时 evictAll，CRM 侧直接复用；读取失败降级查库。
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

    private String key(Long userId, Long appId) {
        return PREFIX + userId + ":" + appId;
    }
}
