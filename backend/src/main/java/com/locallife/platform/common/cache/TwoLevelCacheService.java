package com.locallife.platform.common.cache;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.locallife.platform.coupon.dto.CouponTemplateResponse;
import com.locallife.platform.store.dto.StoreResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;
import java.util.function.Supplier;

/**
 * L1：Caffeine（进程内短 TTL）；L2：Redis（JSON，多实例共享）。
 * 券模板列表、店铺列表等读多写少场景适合；写路径需显式 {@link #evictCouponTemplates()} / {@link #evictStoreList()}。
 */
@Service
@Slf4j
public class TwoLevelCacheService {

    private static final String K_COUPON = "coupon:templates:v1";
    private static final String K_STORES = "stores:list:v1";
    private static final String L2_PREFIX = "l2:";

    private static final TypeReference<List<CouponTemplateResponse>> COUPON_TYPE = new TypeReference<>() {};
    private static final TypeReference<List<StoreResponse>> STORE_TYPE = new TypeReference<>() {};

    private final Cache<String, List<CouponTemplateResponse>> couponL1;
    private final Cache<String, List<StoreResponse>> storeL1;
    private final StringRedisTemplate redis;
    private final ObjectMapper objectMapper;

    private final Duration redisTtl;

    public TwoLevelCacheService(
            StringRedisTemplate redis,
            ObjectMapper objectMapper,
            @Value("${app.cache.caffeine-expire-seconds:30}") int caffeineExpireSeconds,
            @Value("${app.cache.caffeine-max-size:500}") int caffeineMaxSize,
            @Value("${app.cache.redis-ttl-seconds:600}") int redisTtlSeconds
    ) {
        this.redis = redis;
        this.objectMapper = objectMapper;
        this.redisTtl = Duration.ofSeconds(redisTtlSeconds);

        this.couponL1 = Caffeine.newBuilder()
                .maximumSize(caffeineMaxSize)
                .expireAfterWrite(Duration.ofSeconds(caffeineExpireSeconds))
                .build();
        this.storeL1 = Caffeine.newBuilder()
                .maximumSize(caffeineMaxSize)
                .expireAfterWrite(Duration.ofSeconds(caffeineExpireSeconds))
                .build();
    }

    public List<CouponTemplateResponse> getCouponTemplates(Supplier<List<CouponTemplateResponse>> dbLoader) {
        return getFromTwoLevels(K_COUPON, couponL1, COUPON_TYPE, dbLoader);
    }

    public List<StoreResponse> getStoreList(Supplier<List<StoreResponse>> dbLoader) {
        return getFromTwoLevels(K_STORES, storeL1, STORE_TYPE, dbLoader);
    }

    private <T> List<T> getFromTwoLevels(
            String cacheKey,
            Cache<String, List<T>> l1,
            TypeReference<List<T>> typeRef,
            Supplier<List<T>> dbLoader
    ) {
        List<T> fromL1 = l1.getIfPresent(cacheKey);
        if (fromL1 != null) {
            return fromL1;
        }
        String l2Key = L2_PREFIX + cacheKey;
        String json = redis.opsForValue().get(l2Key);
        if (json != null && !json.isBlank()) {
            try {
                List<T> fromL2 = objectMapper.readValue(json, typeRef);
                l1.put(cacheKey, fromL2);
                return fromL2;
            } catch (Exception e) {
                log.warn("L2 反序列化失败，回源 DB: {}", e.getMessage());
            }
        }
        List<T> fresh = dbLoader.get();
        try {
            redis.opsForValue().set(l2Key, objectMapper.writeValueAsString(fresh), redisTtl);
        } catch (Exception e) {
            log.warn("写入 Redis L2 失败: {}", e.getMessage());
        }
        l1.put(cacheKey, fresh);
        return fresh;
    }

    public void evictCouponTemplates() {
        couponL1.invalidate(K_COUPON);
        redis.delete(L2_PREFIX + K_COUPON);
    }

    public void evictStoreList() {
        storeL1.invalidate(K_STORES);
        redis.delete(L2_PREFIX + K_STORES);
    }
}
