package com.locallife.platform.coupon.kafka;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * 秒杀领取事件：由 API 同步写入 Kafka，消费者异步落 MySQL。
 */
public record SeckillClaimEvent(
        @JsonProperty("userId") Long userId,
        @JsonProperty("templateId") Long templateId,
        @JsonProperty("occurredAtEpochMs") long occurredAtEpochMs
) {
}
