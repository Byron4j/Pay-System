package com.pay.payment.service;

import com.pay.payment.domain.PaymentOrder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
public class NotifyService {
    private static final Logger log = LoggerFactory.getLogger(NotifyService.class);
    
    private final RestTemplate restTemplate;
    
    public NotifyService() {
        this.restTemplate = new RestTemplate();
    }
    
    @Async("notifyExecutor")
    public void notifyMerchant(PaymentOrder payment) {
        String notifyUrl = payment.getNotifyUrl();
        if (notifyUrl == null || notifyUrl.isEmpty()) {
            log.warn("支付订单未配置通知地址: paymentNo={}", payment.getPaymentNo());
            return;
        }
        
        Map<String, Object> params = new HashMap<>();
        params.put("paymentNo", payment.getPaymentNo());
        params.put("orderNo", payment.getOrderNo());
        params.put("merchantNo", payment.getMerchantNo());
        params.put("channelCode", payment.getChannelCode());
        params.put("amount", payment.getAmount());
        params.put("status", payment.getStatus());
        params.put("channelTradeNo", payment.getChannelTradeNo());
        params.put("payTime", payment.getPayTime());
        
        int retryCount = 0;
        boolean success = false;
        while (retryCount < 3 && !success) {
            try {
                String response = restTemplate.postForObject(notifyUrl, params, String.class);
                if ("SUCCESS".equals(response) || "success".equals(response)) {
                    success = true;
                    log.info("通知商户成功: paymentNo={}, url={}", payment.getPaymentNo(), notifyUrl);
                } else {
                    log.warn("通知商户返回非成功状态: paymentNo={}, response={}", payment.getPaymentNo(), response);
                }
            } catch (Exception e) {
                log.error("通知商户失败: paymentNo={}, retry={}", payment.getPaymentNo(), retryCount, e);
            }
            
            if (!success) {
                retryCount++;
                if (retryCount < 3) {
                    try {
                        Thread.sleep((long) Math.pow(2, retryCount) * 1000);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            }
        }
        
        if (!success) {
            log.error("通知商户最终失败: paymentNo={}, 已重试3次", payment.getPaymentNo());
        }
    }
}
