package com.pay.common.constants;

public interface PayConstants {
    String PAYMENT_PREFIX = "PAY";
    String ORDER_PREFIX = "ORD";
    String MERCHANT_PREFIX = "MCH";
    
    int PAYMENT_EXPIRE_MINUTES = 30;
    int ORDER_EXPIRE_MINUTES = 30;
    
    String REDIS_KEY_PAYMENT = "pay:payment:";
    String REDIS_KEY_ORDER = "pay:order:";
    String REDIS_KEY_MERCHANT = "pay:merchant:";
    String REDIS_KEY_RATE_LIMIT = "pay:rate_limit:";
    
    int MAX_RETRY_COUNT = 3;
    long RETRY_INTERVAL_MS = 5000;
}
