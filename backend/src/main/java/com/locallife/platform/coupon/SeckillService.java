package com.locallife.platform.coupon;

import com.locallife.platform.common.ApiException;
import com.locallife.platform.coupon.kafka.SeckillClaimEvent;
import com.locallife.platform.coupon.kafka.SeckillKafkaTopics;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Service
@RequiredArgsConstructor
@Slf4j
public class SeckillService {

    private final CouponTemplateRepository couponTemplateRepository;
    private final UserCouponRepository userCouponRepository;
    private final StringRedisTemplate redis;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    private static final Duration DEDUP_TTL = Duration.ofMinutes(15);

    public static String stockKey(Long templateId) {
        return "seckill:stock:" + templateId;
    }

    /** 防重复提交（异步落库窗口内同一用户同一券仅允许一条在途） */
    public static String dedupRedisKey(Long userId, Long templateId) {
        return "seckill:dedup:" + userId + ":" + templateId;
    }

    /**
     * 同步：校验 + Redis 扣减 + 写入 Kafka；异步：消费者写入 user_coupons / 更新 remaining_stock。
     */
    public void claim(Long userId, Long templateId) {
        CouponTemplate t = couponTemplateRepository.findById(templateId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Coupon not found"));
        Instant now = Instant.now();
        if (now.isBefore(t.getStartsAt()) || now.isAfter(t.getEndsAt())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Activity not in valid time window");
        }
        if (userCouponRepository.existsByUserIdAndCouponTemplateId(userId, templateId)) {
            throw new ApiException(HttpStatus.CONFLICT, "Already claimed");
        }

        String dedup = dedupRedisKey(userId, templateId);
        Boolean locked = redis.opsForValue().setIfAbsent(dedup, "1", DEDUP_TTL);
        if (Boolean.FALSE.equals(locked)) {
            throw new ApiException(HttpStatus.CONFLICT, "领取处理中或已提交，请稍后再试");
        }

        ensureRedis(t);
        Long after = redis.opsForValue().decrement(stockKey(templateId));
        if (after == null) {
            redis.delete(dedup);
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "Seckill unavailable");
        }
        if (after < 0) {
            redis.opsForValue().increment(stockKey(templateId));
            redis.delete(dedup);
            throw new ApiException(HttpStatus.CONFLICT, "Out of stock");
        }

        try {
            SeckillClaimEvent event = new SeckillClaimEvent(userId, templateId, System.currentTimeMillis());
            SendResult<String, Object> sendResult = kafkaTemplate
                    .send(SeckillKafkaTopics.SECKILL_CLAIM, String.valueOf(templateId), event)
                    .get(10, TimeUnit.SECONDS);
            log.debug("秒杀消息已入 Kafka partition={} offset={}",
                    sendResult.getRecordMetadata().partition(),
                    sendResult.getRecordMetadata().offset());
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            log.error("Kafka 发送被中断，回滚 Redis 库存", ex);
            redis.opsForValue().increment(stockKey(templateId));
            redis.delete(dedup);
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "领取队列不可用，请稍后重试");
        } catch (ExecutionException | TimeoutException ex) {
            log.error("Kafka 发送失败，回滚 Redis 库存", ex);
            redis.opsForValue().increment(stockKey(templateId));
            redis.delete(dedup);
            throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "领取队列不可用，请稍后重试: " + shortErr(ex));
        }
    }

    private static String shortErr(Exception ex) {
        Throwable c = ex instanceof ExecutionException && ex.getCause() != null ? ex.getCause() : ex;
        String m = c.getMessage();
        if (m == null || m.isBlank()) {
            m = c.getClass().getSimpleName();
        }
        return m.length() > 180 ? m.substring(0, 180) + "…" : m;
    }

    public void ensureRedis(CouponTemplate t) {
        String k = stockKey(t.getId());
        if (Boolean.FALSE.equals(redis.hasKey(k))) {
            redis.opsForValue().set(k, String.valueOf(t.getRemainingStock()));
        }
    }
}
