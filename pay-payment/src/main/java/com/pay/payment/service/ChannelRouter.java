package com.pay.payment.service;

import com.pay.common.exception.PayException;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class ChannelRouter {
    
    private final Map<String, ChannelService> channelMap;
    
    public ChannelRouter(Map<String, ChannelService> channelMap) {
        this.channelMap = channelMap;
    }
    
    public ChannelService route(String channelCode) {
        ChannelService channel = channelMap.get(channelCode + "Channel");
        if (channel == null) {
            throw new PayException("不支持的支付渠道: " + channelCode);
        }
        return channel;
    }
}
