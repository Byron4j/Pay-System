package com.pay.payment.channel;

import com.pay.payment.domain.ChannelConfig;
import com.pay.payment.domain.PaymentOrder;
import com.pay.payment.service.ChannelConfigService;
import com.pay.payment.service.ChannelService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service("wechatChannel")
public class WechatChannel implements ChannelService {
    private static final Logger log = LoggerFactory.getLogger(WechatChannel.class);
    
    private final ChannelConfigService channelConfigService;
    
    public WechatChannel(ChannelConfigService channelConfigService) {
        this.channelConfigService = channelConfigService;
    }
    
    @Override
    public String pay(PaymentOrder payment) {
        ChannelConfig config = channelConfigService.getChannelConfig("wechat");
        
        if (config != null && config.getAppId() != null) {
            // 真实微信支付V3调用
            log.info("调用真实微信支付V3: paymentNo={}, appId={}", payment.getPaymentNo(), config.getAppId());
            try {
                // TODO: 实现微信支付V3统一下单
                // 使用wechatpay-java SDK
                // JsapiServiceExtension service = new JsapiServiceExtension.Builder().config(config).build();
                // PrepayRequest request = new PrepayRequest();
                // ...
                // PrepayWithRequestPaymentResponse response = service.prepayWithRequestPayment(request);
                // return response.getTransactionId();
                
                // 暂时返回模拟值，等待真实配置
                return "WX" + System.currentTimeMillis();
            } catch (Exception e) {
                log.error("微信支付调用失败: paymentNo={}", payment.getPaymentNo(), e);
                throw new RuntimeException("微信支付失败: " + e.getMessage());
            }
        } else {
            // 模拟模式
            log.info("调用模拟微信支付: paymentNo={}, amount={}", payment.getPaymentNo(), payment.getAmount());
            return "WX" + System.currentTimeMillis();
        }
    }
    
    @Override
    public boolean refund(String channelTradeNo, BigDecimal amount) {
        log.info("调用微信退款: channelTradeNo={}, amount={}", channelTradeNo, amount);
        // TODO: 实现微信退款
        return true;
    }
    
    @Override
    public String query(String channelTradeNo) {
        log.info("查询微信订单: channelTradeNo={}", channelTradeNo);
        // TODO: 实现微信订单查询
        return "SUCCESS";
    }
}
