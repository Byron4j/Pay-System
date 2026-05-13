package com.pay.payment.service;

import com.pay.common.lock.DistributedLock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class IdempotencyService {
    private static final Logger log = LoggerFactory.getLogger(IdempotencyService.class);
    
    private final DistributedLock distributedLock;
    
    public IdempotencyService(DistributedLock distributedLock) {
        this.distributedLock = distributedLock;
    }
    
    public boolean checkAndMark(String idempotencyKey, long expireSeconds) {
        String lockKey = "idempotency:" + idempotencyKey;
        boolean locked = distributedLock.tryLock(lockKey, expireSeconds);
        if (!locked) {
            log.warn("幂等性校验失败，请求重复: {}", idempotencyKey);
        }
        return locked;
    }
    
    public void release(String idempotencyKey) {
        distributedLock.unlock("idempotency:" + idempotencyKey);
    }
}
