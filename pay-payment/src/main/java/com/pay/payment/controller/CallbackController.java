package com.pay.payment.controller;

import com.pay.common.security.ApiKeyUtil;
import com.pay.payment.domain.ChannelConfig;
import com.pay.payment.domain.PaymentOrder;
import com.pay.payment.enums.PaymentStatus;
import com.pay.payment.mapper.PaymentMapper;
import com.pay.payment.service.ChannelConfigService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/callback")
public class CallbackController {
    private static final Logger log = LoggerFactory.getLogger(CallbackController.class);
    
    private final PaymentMapper paymentMapper;
    private final ChannelConfigService channelConfigService;
    
    public CallbackController(PaymentMapper paymentMapper, ChannelConfigService channelConfigService) {
        this.paymentMapper = paymentMapper;
        this.channelConfigService = channelConfigService;
    }
    
    @PostMapping("/wechat")
    public String wechatCallback(@RequestBody String body,
                                  @RequestHeader Map<String, String> headers) {
        log.info("微信支付回调 received");
        
        ChannelConfig config = channelConfigService.getChannelConfig("wechat");
        if (config == null) {
            log.error("微信渠道配置不存在");
            return failXml("CONFIG_NOT_FOUND");
        }
        
        boolean valid = verifyWechatSignature(body, headers, config);
        if (!valid) {
            log.error("微信回调验签失败");
            return failXml("SIGN_ERROR");
        }
        
        String paymentNo = extractWechatPaymentNo(body);
        if (paymentNo == null) {
            log.error("无法解析微信回调中的支付单号");
            return failXml("PARSE_ERROR");
        }
        
        PaymentOrder payment = paymentMapper.selectByPaymentNo(paymentNo);
        if (payment == null) {
            log.error("支付订单不存在: paymentNo={}", paymentNo);
            return failXml("ORDER_NOT_FOUND");
        }
        
        if (PaymentStatus.SUCCESS.getCode().equals(payment.getStatus())) {
            return successXml();
        }
        
        payment.setStatus(PaymentStatus.SUCCESS.getCode());
        payment.setPayTime(LocalDateTime.now());
        payment.setUpdateTime(LocalDateTime.now());
        paymentMapper.updateById(payment);
        
        log.info("微信回调处理成功 paymentNo={}", paymentNo);
        return successXml();
    }
    
    @PostMapping("/alipay")
    public String alipayCallback(@RequestParam Map<String, String> params) {
        log.info("支付宝回调 received");
        
        ChannelConfig config = channelConfigService.getChannelConfig("alipay");
        if (config == null) {
            return "fail";
        }
        
        boolean valid = verifyAlipaySignature(params, config);
        if (!valid) {
            log.error("支付宝回调验签失败");
            return "fail";
        }
        
        String outTradeNo = params.get("out_trade_no");
        String tradeStatus = params.get("trade_status");
        
        if (!"TRADE_SUCCESS".equals(tradeStatus)) {
            log.info("支付宝交易状态非成功: {}", tradeStatus);
            return "success";
        }
        
        PaymentOrder payment = paymentMapper.selectByPaymentNo(outTradeNo);
        if (payment == null) {
            log.error("支付订单不存在: paymentNo={}", outTradeNo);
            return "fail";
        }
        
        if (!PaymentStatus.SUCCESS.getCode().equals(payment.getStatus())) {
            payment.setStatus(PaymentStatus.SUCCESS.getCode());
            payment.setChannelTradeNo(params.get("trade_no"));
            payment.setPayTime(LocalDateTime.now());
            payment.setUpdateTime(LocalDateTime.now());
            paymentMapper.updateById(payment);
        }
        
        log.info("支付宝回调处理成功 paymentNo={}", outTradeNo);
        return "success";
    }
    
    private boolean verifyWechatSignature(String body, Map<String, String> headers, ChannelConfig config) {
        String timestamp = headers.get("wechatpay-timestamp");
        String nonce = headers.get("wechatpay-nonce");
        String signature = headers.get("wechatpay-signature");
        if (timestamp == null || nonce == null || signature == null) {
            return false;
        }
        String message = timestamp + "\n" + nonce + "\n" + body + "\n";
        String expected = ApiKeyUtil.hmacSha256Sign(message, config.getApiV3Key());
        return expected.equalsIgnoreCase(signature);
    }
    
    private boolean verifyAlipaySignature(Map<String, String> params, ChannelConfig config) {
        String sign = params.get("sign");
        if (sign == null) return false;
        String signType = params.get("sign_type");
        String content = buildAlipaySignContent(params);
        String data = content + config.getPrivateKey();
        String expected = ApiKeyUtil.hmacSha256Sign(data, config.getPrivateKey());
        return expected.equalsIgnoreCase(sign);
    }
    
    private String buildAlipaySignContent(Map<String, String> params) {
        StringBuilder sb = new StringBuilder();
        params.keySet().stream().filter(k -> !"sign".equals(k) && !"sign_type".equals(k))
            .sorted().forEach(k -> {
                String v = params.get(k);
                if (v != null && !v.isEmpty()) {
                    if (sb.length() > 0) sb.append("&");
                    sb.append(k).append("=").append(v);
                }
            });
        return sb.toString();
    }
    
    private String extractWechatPaymentNo(String xmlBody) {
        int start = xmlBody.indexOf("<out_trade_no><![CDATA[");
        if (start < 0) return null;
        start += "<out_trade_no><![CDATA[".length();
        int end = xmlBody.indexOf("]]></out_trade_no>", start);
        if (end < 0) return null;
        return xmlBody.substring(start, end);
    }
    
    private String successXml() {
        return "<xml><return_code><![CDATA[SUCCESS]]></return_code><return_msg><![CDATA[OK]]></return_msg></xml>";
    }
    
    private String failXml(String msg) {
        return "<xml><return_code><![CDATA[FAIL]]></return_code><return_msg><![CDATA[" + msg + "]]></return_msg></xml>";
    }
}
