package com.pay.risk.service;

import com.pay.common.exception.PayException;
import com.pay.common.lock.DistributedLock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.concurrent.TimeUnit;

@Service
public class RiskService {
    private static final Logger log = LoggerFactory.getLogger(RiskService.class);
    
    private final StringRedisTemplate redisTemplate;
    private final DistributedLock distributedLock;
    
    public RiskService(StringRedisTemplate redisTemplate, DistributedLock distributedLock) {
        this.redisTemplate = redisTemplate;
        this.distributedLock = distributedLock;
    }
    
    public void checkRisk(String merchantNo, String userId, BigDecimal amount, String clientIp) {
        // 1. 金额限制检查
        if (amount.compareTo(new BigDecimal("50000")) > 0) {
            log.warn("风控拦截 - 单笔超限: merchantNo={}, amount={}", merchantNo, amount);
            throw new PayException("单笔支付金额超过限制");
        }
        
        // 2. 频率限制检查
        String freqKey = "risk:freq:" + userId + ":" + merchantNo;
        Long count = redisTemplate.opsForValue().increment(freqKey);
        if (count != null && count == 1) {
            redisTemplate.expire(freqKey, 1, TimeUnit.MINUTES);
        }
        if (count != null && count > 10) {
            log.warn("风控拦截 - 频率超限: merchantNo={}, userId={}, count={}", merchantNo, userId, count);
            throw new PayException("支付频率过高，请稍后再试");
        }
        
        // 3. IP黑名单检查
        String blackIpKey = "risk:blackip:" + clientIp;
        if (Boolean.TRUE.equals(redisTemplate.hasKey(blackIpKey))) {
            log.warn("风控拦截 - IP黑名单: merchantNo={}, ip={}", merchantNo, clientIp);
            throw new PayException("当前IP存在风险");
        }
        
        log.info("风控检查通过: merchantNo={}, userId={}, amount={}", merchantNo, userId, amount);
    }
    
    public void addBlackIp(String ip, long expireHours) {
        redisTemplate.opsForValue().set("risk:blackip:" + ip, "1", expireHours, TimeUnit.HOURS);
        log.info("IP加入黑名单: ip={}, expireHours={}", ip, expireHours);
    }
}
