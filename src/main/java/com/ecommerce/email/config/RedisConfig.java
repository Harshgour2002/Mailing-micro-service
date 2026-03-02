package com.ecommerce.email.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.StringRedisTemplate;

@Configuration
public class RedisConfig {

    @Bean
    public RateLimiter rateLimiter(StringRedisTemplate redisTemplate) {
        return new RateLimiter(redisTemplate);
    }
}
