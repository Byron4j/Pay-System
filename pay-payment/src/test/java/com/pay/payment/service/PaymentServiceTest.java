package com.pay.payment.service;

import com.github.benmanes.caffeine.cache.Cache;
import com.pay.common.lock.DistributedLock;
import com.pay.payment.domain.PaymentOrder;
import com.pay.payment.enums.PaymentStatus;
import com.pay.payment.mapper.PaymentMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentServiceTest {

    @Mock private PaymentMapper paymentMapper;
    @Mock private StringRedisTemplate redisTemplate;
    @Mock private ChannelRouter channelRouter;
    @Mock private NotifyService notifyService;
    @Mock private IdempotencyService idempotencyService;
    @Mock private DistributedLock distributedLock;
    @Mock private ValueOperations<String, String> valueOperations;
    @Mock private Cache<String, Object> paymentCache;

    @InjectMocks
    private PaymentService paymentService;

    @BeforeEach
    void setUp() {
        lenient().when(redisTemplate.opsForValue()).thenReturn(valueOperations);
    }

    @Test
    void testCreatePayment() {
        PaymentOrder payment = paymentService.createPayment(
            "MCH123", "ORD456", new BigDecimal("100.00"), 
            "wechat", "测试支付", "http://example.com/notify", null, "127.0.0.1"
        );

        assertNotNull(payment);
        assertNotNull(payment.getPaymentNo());
        assertTrue(payment.getPaymentNo().startsWith("PAY"));
        assertEquals("MCH123", payment.getMerchantNo());
        assertEquals(0, payment.getStatus());

        verify(paymentMapper).insert(any(PaymentOrder.class));
        verify(valueOperations).set(anyString(), eq("0"), eq(30L), any());
    }

    @Test
    void testCreatePaymentWithIdempotency() {
        when(idempotencyService.checkAndMark("key-123", 3600)).thenReturn(true);

        PaymentOrder payment = paymentService.createPayment(
            "MCH123", "ORD456", new BigDecimal("100.00"),
            "wechat", "测试", "http://x.com/notify", "key-123", "127.0.0.1"
        );

        assertNotNull(payment);
        verify(idempotencyService).checkAndMark("key-123", 3600);
    }

    @Test
    void testQueryPaymentFromLocalCache() {
        PaymentOrder cachedPayment = new PaymentOrder();
        cachedPayment.setPaymentNo("PAY123");
        cachedPayment.setStatus(2);
        when(paymentCache.getIfPresent("PAY123")).thenReturn(cachedPayment);

        PaymentOrder payment = paymentService.queryPayment("PAY123");

        assertNotNull(payment);
        assertEquals(2, payment.getStatus());
    }

    @Test
    void testQueryPaymentFromRedis() {
        when(paymentCache.getIfPresent("PAY123")).thenReturn(null);
        when(valueOperations.get("pay:payment:PAY123")).thenReturn("2");

        PaymentOrder payment = paymentService.queryPayment("PAY123");

        assertNotNull(payment);
        assertEquals(2, payment.getStatus());
    }

    @Test
    void testQueryPaymentFromDb() {
        when(paymentCache.getIfPresent("PAY123")).thenReturn(null);
        when(valueOperations.get("pay:payment:PAY123")).thenReturn(null);
        PaymentOrder dbPayment = new PaymentOrder();
        dbPayment.setPaymentNo("PAY123");
        dbPayment.setStatus(0);
        when(paymentMapper.selectByPaymentNo("PAY123")).thenReturn(dbPayment);

        PaymentOrder payment = paymentService.queryPayment("PAY123");

        assertNotNull(payment);
        assertEquals(0, payment.getStatus());
    }
}
