package com.locallife.platform.coupon.kafka;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
@EnableKafka
public class SeckillKafkaConfig {

    @Bean
    public NewTopic seckillClaimTopic() {
        return TopicBuilder.name(SeckillKafkaTopics.SECKILL_CLAIM)
                .partitions(3)
                .replicas(1)
                .build();
    }
}
