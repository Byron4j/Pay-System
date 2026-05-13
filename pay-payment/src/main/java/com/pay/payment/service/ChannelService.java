package com.pay.payment.service;

import com.pay.payment.domain.PaymentOrder;

public interface ChannelService {
    String pay(PaymentOrder payment);
    boolean refund(String channelTradeNo, java.math.BigDecimal amount);
    String query(String channelTradeNo);
}
