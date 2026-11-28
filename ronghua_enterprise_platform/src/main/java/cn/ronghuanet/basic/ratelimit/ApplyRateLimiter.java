package cn.ronghuanet.basic.ratelimit;

import cn.ronghuanet.basic.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 自助入驻申请防刷。
 *
 * <p>优先使用 Redis 的 SETNX + TTL；Redis 不可用时退回单机内存计数，避免防刷失效或
 * 因缓存故障阻断正常申请。</p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ApplyRateLimiter {

    /** 同一 IP 提交间隔（秒） */
    private static final long IP_INTERVAL_SECONDS = 60;
    /** 同一租户编码提交间隔（秒） */
    private static final long CODE_INTERVAL_SECONDS = 600;
    /** 同一联系电话提交间隔（秒） */
    private static final long PHONE_INTERVAL_SECONDS = 600;

    private final StringRedisTemplate redisTemplate;
    private final Map<String, Long> localFallback = new ConcurrentHashMap<>();

    public void check(String ip, String tenantCode, String phone) {
        checkKey("rate:tenant-apply:ip:" + ip, IP_INTERVAL_SECONDS, "提交过于频繁，请 60 秒后再试");
        if (StringUtils.hasText(tenantCode)) {
            checkKey("rate:tenant-apply:code:" + tenantCode.trim(),
                    CODE_INTERVAL_SECONDS, "该企业编码的申请刚提交过，请勿重复提交");
        }
        if (StringUtils.hasText(phone)) {
            checkKey("rate:tenant-apply:phone:" + phone.trim(),
                    PHONE_INTERVAL_SECONDS, "该联系手机号的申请刚提交过，请勿重复提交");
        }
    }

    private void checkKey(String key, long ttlSeconds, String message) {
        try {
            Boolean acquired = redisTemplate.opsForValue()
                    .setIfAbsent(key, "1", Duration.ofSeconds(ttlSeconds));
            if (Boolean.FALSE.equals(acquired)) {
                throw new BusinessException(message);
            }
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.warn("Redis 防刷不可用，回退内存计数：{}", e.getMessage());
            if (!acquireLocal(key, ttlSeconds)) {
                throw new BusinessException(message);
            }
        }
    }

    private boolean acquireLocal(String key, long ttlSeconds) {
        long now = System.currentTimeMillis();
        localFallback.entrySet().removeIf(entry -> entry.getValue() < now);
        Long expireAt = localFallback.putIfAbsent(key, now + ttlSeconds * 1000);
        return expireAt == null || expireAt < now;
    }
}
