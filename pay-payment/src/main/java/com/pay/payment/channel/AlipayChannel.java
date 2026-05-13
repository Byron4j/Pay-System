package com.pay.payment.channel;

import com.pay.payment.domain.ChannelConfig;
import com.pay.payment.domain.PaymentOrder;
import com.pay.payment.service.ChannelConfigService;
import com.pay.payment.service.ChannelService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service("alipayChannel")
public class AlipayChannel implements ChannelService {
    private static final Logger log = LoggerFactory.getLogger(AlipayChannel.class);
    
    private final ChannelConfigService channelConfigService;
    
    public AlipayChannel(ChannelConfigService channelConfigService) {
        this.channelConfigService = channelConfigService;
    }
    
    @Override
    public String pay(PaymentOrder payment) {
        ChannelConfig config = channelConfigService.getChannelConfig("alipay");
        
        if (config != null && config.getAppId() != null) {
            // 真实支付宝调用
            log.info("调用真实支付宝: paymentNo={}, appId={}", payment.getPaymentNo(), config.getAppId());
            try {
                // TODO: 实现支付宝统一下单
                // 使用alipay-sdk-java
                // AlipayClient alipayClient = new DefaultAlipayClient(...);
                // AlipayTradePrecreateRequest request = new AlipayTradePrecreateRequest();
                // ...
                // AlipayTradePrecreateResponse response = alipayClient.execute(request);
                // return response.getTradeNo();
                
                // 暂时返回模拟值，等待真实配置
                return "ALI" + System.currentTimeMillis();
            } catch (Exception e) {
                log.error("支付宝调用失败: paymentNo={}", payment.getPaymentNo(), e);
                throw new RuntimeException("支付宝支付失败: " + e.getMessage());
            }
        } else {
            // 模拟模式
            log.info("调用模拟支付宝: paymentNo={}, amount={}", payment.getPaymentNo(), payment.getAmount());
            return "ALI" + System.currentTimeMillis();
        }
    }
    
    @Override
    public boolean refund(String channelTradeNo, BigDecimal amount) {
        log.info("调用支付宝退款: channelTradeNo={}, amount={}", channelTradeNo, amount);
        // TODO: 实现支付宝退款
        return true;
    }
    
    @Override
    public String query(String channelTradeNo) {
        log.info("查询支付宝订单: channelTradeNo={}", channelTradeNo);
        // TODO: 实现支付宝订单查询
        return "TRADE_SUCCESS";
    }
}
