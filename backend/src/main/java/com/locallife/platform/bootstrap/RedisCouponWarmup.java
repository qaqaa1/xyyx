package com.locallife.platform.bootstrap;

import com.locallife.platform.coupon.CouponTemplateRepository;
import com.locallife.platform.coupon.SeckillService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

@Component
@Order(2)
@RequiredArgsConstructor
public class RedisCouponWarmup implements ApplicationRunner {

    private final CouponTemplateRepository couponTemplateRepository;
    private final StringRedisTemplate redis;

    @Override
    public void run(ApplicationArguments args) {
        couponTemplateRepository.findAll().forEach(t ->
                redis.opsForValue().set(SeckillService.stockKey(t.getId()), String.valueOf(t.getRemainingStock()))
        );
    }
}
