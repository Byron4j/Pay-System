package com.pay.payment.service;

import com.github.benmanes.caffeine.cache.Cache;
import com.pay.common.exception.PayException;
import com.pay.common.lock.DistributedLock;
import com.pay.common.utils.IdGenerator;
import com.pay.payment.domain.PaymentOrder;
import com.pay.payment.enums.PaymentStatus;
import com.pay.payment.mapper.PaymentMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

@Service
public class PaymentService {
    private static final Logger log = LoggerFactory.getLogger(PaymentService.class);
    
    private final PaymentMapper paymentMapper;
    private final StringRedisTemplate redisTemplate;
    private final ChannelRouter channelRouter;
    private final NotifyService notifyService;
    private final IdempotencyService idempotencyService;
    private final Cache<String, Object> paymentCache;
    private final DistributedLock distributedLock;
    
    public PaymentService(PaymentMapper paymentMapper, StringRedisTemplate redisTemplate, 
                         ChannelRouter channelRouter, NotifyService notifyService,
                         IdempotencyService idempotencyService,
                         Cache<String, Object> paymentCache, DistributedLock distributedLock) {
        this.paymentMapper = paymentMapper;
        this.redisTemplate = redisTemplate;
        this.channelRouter = channelRouter;
        this.notifyService = notifyService;
        this.idempotencyService = idempotencyService;
        this.paymentCache = paymentCache;
        this.distributedLock = distributedLock;
    }
    
    @Transactional(rollbackFor = Exception.class)
    public PaymentOrder createPayment(String merchantNo, String orderNo, BigDecimal amount, 
                                      String channelCode, String subject, String notifyUrl,
                                      String idempotencyKey, String clientIp) {
        if (idempotencyKey != null && !idempotencyKey.isEmpty()) {
            if (!idempotencyService.checkAndMark(idempotencyKey, 3600)) {
                throw new PayException(409, "重复请求，请勿重复提交");
            }
        }
        
        String paymentNo = IdGenerator.generatePaymentNo();
        
        PaymentOrder payment = new PaymentOrder();
        payment.setPaymentNo(paymentNo);
        payment.setOrderNo(orderNo);
        payment.setMerchantNo(merchantNo);
        payment.setChannelCode(channelCode);
        payment.setAmount(amount);
        payment.setCurrency("CNY");
        payment.setStatus(PaymentStatus.PENDING.getCode());
        payment.setSubject(subject);
        payment.setNotifyUrl(notifyUrl);
        payment.setClientIp(clientIp);
        payment.setExpireTime(LocalDateTime.now().plusMinutes(30));
        payment.setCreateTime(LocalDateTime.now());
        payment.setUpdateTime(LocalDateTime.now());
        payment.setVersion(0);
        
        paymentMapper.insert(payment);
        
        redisTemplate.opsForValue().set(
            "pay:payment:" + paymentNo, 
            String.valueOf(PaymentStatus.PENDING.getCode()), 
            30, TimeUnit.MINUTES
        );
        
        log.info("支付订单创建成功 paymentNo={} orderNo={} merchantNo={} amount={} channel={}",
            paymentNo, orderNo, merchantNo, amount, channelCode);
        return payment;
    }
    
    @Transactional(rollbackFor = Exception.class)
    public void processPayment(String paymentNo) {
        String lockKey = "pay:lock:" + paymentNo;
        boolean locked = distributedLock.tryLock(lockKey, 30);
        if (!locked) {
            throw new PayException(409, "支付处理中，请勿重复操作");
        }
        
        try {
            PaymentOrder payment = paymentMapper.selectByPaymentNo(paymentNo);
            if (payment == null) {
                throw new PayException("支付订单不存在");
            }
            
            if (!PaymentStatus.PENDING.getCode().equals(payment.getStatus())) {
                throw new PayException("支付订单状态异常: current=" + payment.getStatus());
            }
            
            payment.setStatus(PaymentStatus.PROCESSING.getCode());
            payment.setUpdateTime(LocalDateTime.now());
            int updated = paymentMapper.updateById(payment);
            if (updated != 1) {
                throw new PayException("支付订单并发冲突，请重试");
            }
            
            ChannelService channel;
            try {
                channel = channelRouter.route(payment.getChannelCode());
            } catch (Exception e) {
                payment.setStatus(PaymentStatus.FAILED.getCode());
                payment.setUpdateTime(LocalDateTime.now());
                paymentMapper.updateById(payment);
                throw new PayException("渠道路由失败: " + e.getMessage());
            }
            
            String channelTradeNo;
            try {
                channelTradeNo = channel.pay(payment);
            } catch (Exception e) {
                payment.setStatus(PaymentStatus.FAILED.getCode());
                payment.setUpdateTime(LocalDateTime.now());
                paymentMapper.updateById(payment);
                redisTemplate.delete("pay:payment:" + paymentNo);
                log.error("渠道支付失败 paymentNo={} channel={}", paymentNo, payment.getChannelCode(), e);
                throw new PayException("支付失败: " + e.getMessage());
            }
            
            payment.setStatus(PaymentStatus.SUCCESS.getCode());
            payment.setChannelTradeNo(channelTradeNo);
            payment.setPayTime(LocalDateTime.now());
            payment.setUpdateTime(LocalDateTime.now());
            paymentMapper.updateById(payment);
            
            redisTemplate.opsForValue().set(
                "pay:payment:" + paymentNo,
                String.valueOf(PaymentStatus.SUCCESS.getCode()),
                7, TimeUnit.DAYS
            );
            paymentCache.invalidate(paymentNo);
            
            log.info("支付成功 paymentNo={} channelTradeNo={} amount={}",
                paymentNo, channelTradeNo, payment.getAmount());
            
            notifyService.notifyMerchant(payment);
        } finally {
            distributedLock.unlock(lockKey);
        }
    }
    
    public PaymentOrder queryPayment(String paymentNo) {
        Object cached = paymentCache.getIfPresent(paymentNo);
        if (cached != null) {
            return (PaymentOrder) cached;
        }
        
        String status = redisTemplate.opsForValue().get("pay:payment:" + paymentNo);
        if (status != null) {
            PaymentOrder payment = new PaymentOrder();
            payment.setPaymentNo(paymentNo);
            payment.setStatus(Integer.valueOf(status));
            paymentCache.put(paymentNo, payment);
            return payment;
        }
        
        PaymentOrder payment = paymentMapper.selectByPaymentNo(paymentNo);
        if (payment != null) {
            paymentCache.put(paymentNo, payment);
            redisTemplate.opsForValue().set(
                "pay:payment:" + paymentNo,
                String.valueOf(payment.getStatus()),
                30, TimeUnit.MINUTES
            );
        }
        return payment;
    }
}
