package com.pay.common.health;

import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.stereotype.Component;

@Component
public class RedisHealthIndicator implements HealthIndicator {
    
    private final RedisConnectionFactory redisConnectionFactory;
    
    public RedisHealthIndicator(RedisConnectionFactory redisConnectionFactory) {
        this.redisConnectionFactory = redisConnectionFactory;
    }
    
    @Override
    public Health health() {
        try {
            redisConnectionFactory.getConnection().ping();
            return Health.up().withDetail("type", "Redis").build();
        } catch (Exception e) {
            return Health.down().withDetail("type", "Redis").withDetail("error", e.getMessage()).build();
        }
    }
}
