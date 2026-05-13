package com.pay.common.utils;

import cn.hutool.core.util.IdUtil;

public class IdGenerator {
    
    public static String generatePaymentNo() {
        return "PAY" + IdUtil.getSnowflakeNextIdStr();
    }
    
    public static String generateOrderNo() {
        return "ORD" + IdUtil.getSnowflakeNextIdStr();
    }
    
    public static String generateMerchantNo() {
        return "MCH" + IdUtil.getSnowflakeNextIdStr();
    }
    
    public static String generateRequestId() {
        return IdUtil.fastSimpleUUID();
    }
}
