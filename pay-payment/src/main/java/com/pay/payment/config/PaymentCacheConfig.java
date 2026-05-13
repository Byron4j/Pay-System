package com.pay.payment.config;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

@Configuration
public class PaymentCacheConfig {
    
    @Bean("paymentCache")
    public Cache<String, Object> paymentCache() {
        return Caffeine.newBuilder()
            .initialCapacity(1000)
            .maximumSize(50000)
            .expireAfterWrite(5, TimeUnit.MINUTES)
            .recordStats()
            .build();
    }
    
    @Bean("merchantCache")
    public Cache<String, Object> merchantCache() {
        return Caffeine.newBuilder()
            .initialCapacity(500)
            .maximumSize(10000)
            .expireAfterWrite(30, TimeUnit.MINUTES)
            .recordStats()
            .build();
    }
}
