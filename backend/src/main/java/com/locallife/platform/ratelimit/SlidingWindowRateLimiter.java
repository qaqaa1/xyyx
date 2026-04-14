package com.locallife.platform.ratelimit;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.UUID;

/**
 * 基于 Redis ZSET 的滑动窗口计数：score 为时间戳，窗口外成员先删除再判断是否超限。
 */
@Component
@RequiredArgsConstructor
public class SlidingWindowRateLimiter {

    private static final String KEY_PREFIX = "ratelimit:sw:";

    private final StringRedisTemplate redis;

    /**
     * @return true 允许请求；false 应拒绝（429）
     */
    public boolean tryAcquire(String logicalKey, int maxRequests, int windowSeconds) {
        if (maxRequests <= 0 || windowSeconds <= 0) {
            return true;
        }
        String key = KEY_PREFIX + logicalKey;
        long now = System.currentTimeMillis();
        long windowMs = windowSeconds * 1000L;
        double windowStart = now - windowMs;

        redis.opsForZSet().removeRangeByScore(key, 0, windowStart);
        Long current = redis.opsForZSet().size(key);
        if (current != null && current >= maxRequests) {
            return false;
        }
        String member = UUID.randomUUID().toString();
        redis.opsForZSet().add(key, member, now);
        redis.expire(key, Duration.ofSeconds(windowSeconds + 5L));
        return true;
    }
}
