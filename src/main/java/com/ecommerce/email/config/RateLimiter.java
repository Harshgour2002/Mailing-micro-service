package com.ecommerce.email.config;

import com.ecommerce.email.exception.RateLimitExceededException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.time.Duration;

@RequiredArgsConstructor
public class RateLimiter {
    private final StringRedisTemplate redisTemplate;

    public void enforceRateLimit(String key, int maxRequests, Duration window) {
        Long count = redisTemplate.opsForValue().increment(key);
        if (count != null && count == 1) {
            redisTemplate.expire(key, window);
        }
        if (count != null && count > maxRequests) {
            throw new RateLimitExceededException("Rate limit exceeded for dispatched email endpoint");
        }
    }
}
