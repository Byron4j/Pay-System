package com.pay.payment.service;

import com.pay.payment.domain.PaymentOrder;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ChannelRouterTest {

    @Mock
    private ChannelService wechatChannel;

    @Mock
    private ChannelService alipayChannel;

    @Test
    void testRouteWechat() {
        java.util.Map<String, ChannelService> channelMap = new java.util.HashMap<>();
        channelMap.put("wechatChannel", wechatChannel);
        channelMap.put("alipayChannel", alipayChannel);

        ChannelRouter router = new ChannelRouter(channelMap);
        ChannelService channel = router.route("wechat");

        assertEquals(wechatChannel, channel);
    }

    @Test
    void testRouteAlipay() {
        java.util.Map<String, ChannelService> channelMap = new java.util.HashMap<>();
        channelMap.put("wechatChannel", wechatChannel);
        channelMap.put("alipayChannel", alipayChannel);

        ChannelRouter router = new ChannelRouter(channelMap);
        ChannelService channel = router.route("alipay");

        assertEquals(alipayChannel, channel);
    }

    @Test
    void testRouteNotFound() {
        java.util.Map<String, ChannelService> channelMap = new java.util.HashMap<>();
        ChannelRouter router = new ChannelRouter(channelMap);

        assertThrows(com.pay.common.exception.PayException.class, () -> router.route("unknown"));
    }
}
