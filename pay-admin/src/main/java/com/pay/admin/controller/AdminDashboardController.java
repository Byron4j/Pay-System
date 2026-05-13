package com.pay.admin.controller;

import com.pay.common.response.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/admin/dashboard")
public class AdminDashboardController {
    private static final Logger log = LoggerFactory.getLogger(AdminDashboardController.class);
    
    @GetMapping("/overview")
    public Result<Map<String, Object>> getOverview() {
        log.info("查询运营总览");
        
        Map<String, Object> overview = new HashMap<>();
        
        // 今日交易
        Map<String, Object> today = new HashMap<>();
        today.put("totalCount", 12580);
        today.put("totalAmount", new BigDecimal("1258000.00"));
        today.put("successCount", 12000);
        today.put("successAmount", new BigDecimal("1200000.00"));
        today.put("successRate", "95.4%");
        overview.put("today", today);
        
        // 商户统计
        Map<String, Object> merchant = new HashMap<>();
        merchant.put("totalCount", 256);
        merchant.put("activeCount", 230);
        merchant.put("newToday", 5);
        overview.put("merchant", merchant);
        
        // 渠道统计
        Map<String, Object> channel = new HashMap<>();
        channel.put("wechatAmount", new BigDecimal("800000.00"));
        channel.put("alipayAmount", new BigDecimal("400000.00"));
        channel.put("wechatCount", 8000);
        channel.put("alipayCount", 4000);
        overview.put("channel", channel);
        
        // 系统健康
        Map<String, Object> health = new HashMap<>();
        health.put("status", "HEALTHY");
        health.put("cpuUsage", "45%");
        health.put("memoryUsage", "62%");
        health.put("dbLatency", "15ms");
        health.put("redisLatency", "2ms");
        overview.put("health", health);
        
        return Result.success(overview);
    }
}
