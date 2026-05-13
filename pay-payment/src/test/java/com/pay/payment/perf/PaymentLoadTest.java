package com.pay.payment.perf;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class PaymentLoadTest {
    private static final Logger log = LoggerFactory.getLogger(PaymentLoadTest.class);
    
    private static final String BASE_URL = "http://localhost:8083";
    private static final RestTemplate restTemplate = new RestTemplate();
    
    public static void main(String[] args) throws InterruptedException {
        int threads = 100;
        int requestsPerThread = 100;
        int totalRequests = threads * requestsPerThread;
        
        log.info("开始压测: threads={}, requestsPerThread={}, total={}", 
            threads, requestsPerThread, totalRequests);
        
        ExecutorService executor = Executors.newFixedThreadPool(threads);
        CountDownLatch latch = new CountDownLatch(threads);
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failCount = new AtomicInteger(0);
        AtomicLong totalTime = new AtomicLong(0);
        
        long startTime = System.currentTimeMillis();
        
        for (int i = 0; i < threads; i++) {
            final int threadId = i;
            executor.submit(() -> {
                try {
                    for (int j = 0; j < requestsPerThread; j++) {
                        long reqStart = System.currentTimeMillis();
                        try {
                            // 创建支付
                            String url = BASE_URL + "/api/payment/create?merchantNo=MCH_TEST" + threadId + 
                                "&orderNo=ORD" + threadId + "_" + j +
                                "&amount=100.00&channelCode=wechat&subject=压测订单&notifyUrl=http://localhost/notify";
                            
                            ResponseEntity<String> response = restTemplate.postForEntity(url, null, String.class);
                            
                            if (response.getStatusCode().is2xxSuccessful()) {
                                successCount.incrementAndGet();
                            } else {
                                failCount.incrementAndGet();
                            }
                        } catch (Exception e) {
                            failCount.incrementAndGet();
                        }
                        totalTime.addAndGet(System.currentTimeMillis() - reqStart);
                    }
                } finally {
                    latch.countDown();
                }
            });
        }
        
        latch.await();
        executor.shutdown();
        
        long endTime = System.currentTimeMillis();
        long duration = endTime - startTime;
        
        log.info("压测完成");
        log.info("总请求数: {}", totalRequests);
        log.info("成功: {}", successCount.get());
        log.info("失败: {}", failCount.get());
        log.info("总耗时: {}ms", duration);
        log.info("平均响应时间: {}ms", totalTime.get() / totalRequests);
        log.info("TPS: {}", (totalRequests * 1000L) / duration);
        log.info("成功率: {}%", (successCount.get() * 100.0) / totalRequests);
    }
}
