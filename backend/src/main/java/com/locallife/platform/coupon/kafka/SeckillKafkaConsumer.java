package com.locallife.platform.coupon.kafka;

import com.locallife.platform.common.cache.TwoLevelCacheService;
import com.locallife.platform.coupon.CouponTemplate;
import com.locallife.platform.coupon.CouponTemplateRepository;
import com.locallife.platform.coupon.SeckillService;
import com.locallife.platform.coupon.UserCoupon;
import com.locallife.platform.coupon.UserCouponRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class SeckillKafkaConsumer {

    private final UserCouponRepository userCouponRepository;
    private final CouponTemplateRepository couponTemplateRepository;
    private final StringRedisTemplate redis;
    private final TwoLevelCacheService twoLevelCacheService;

    @KafkaListener(
            topics = SeckillKafkaTopics.SECKILL_CLAIM,
            groupId = "${spring.kafka.consumer.group-id:seckill-workers}"
    )
    @Transactional(transactionManager = "mysqlTransactionManager")
    public void onClaim(SeckillClaimEvent event) {
        if (userCouponRepository.existsByUserIdAndCouponTemplateId(event.userId(), event.templateId())) {
            redis.delete(SeckillService.dedupRedisKey(event.userId(), event.templateId()));
            return;
        }

        CouponTemplate t = couponTemplateRepository.findById(event.templateId()).orElse(null);
        if (t == null) {
            log.warn("秒杀消息模板不存在，跳过: templateId={}", event.templateId());
            redis.delete(SeckillService.dedupRedisKey(event.userId(), event.templateId()));
            return;
        }

        try {
            userCouponRepository.save(UserCoupon.builder()
                    .userId(event.userId())
                    .couponTemplateId(event.templateId())
                    .build());
            if (t.getRemainingStock() > 0) {
                t.setRemainingStock(t.getRemainingStock() - 1);
                couponTemplateRepository.save(t);
            }
        } catch (DataIntegrityViolationException e) {
            log.debug("幂等：用户券已存在 userId={} templateId={}", event.userId(), event.templateId());
        }

        twoLevelCacheService.evictCouponTemplates();
        redis.delete(SeckillService.dedupRedisKey(event.userId(), event.templateId()));
    }
}
