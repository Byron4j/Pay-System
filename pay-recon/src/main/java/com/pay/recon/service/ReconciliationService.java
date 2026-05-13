package com.pay.recon.service;

import com.pay.recon.domain.ReconciliationRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Service
public class ReconciliationService {
    private static final Logger log = LoggerFactory.getLogger(ReconciliationService.class);
    
    @Scheduled(cron = "0 30 2 * * ?")
    public void dailyReconciliation() {
        String yesterday = LocalDate.now().minusDays(1).format(DateTimeFormatter.ISO_DATE);
        log.info("开始对账: date={}", yesterday);
        
        String[] channels = {"wechat", "alipay"};
        for (String channel : channels) {
            try {
                reconcileChannel(yesterday, channel);
            } catch (Exception e) {
                log.error("渠道对账失败: channel={}, date={}", channel, yesterday, e);
            }
        }
        
        log.info("对账完成: date={}", yesterday);
    }
    
    public void reconcileChannel(String date, String channelCode) {
        log.info("渠道对账: channel={}, date={}", channelCode, date);
        
        // 1. 下载渠道账单
        // 2. 查询本地交易记录
        // 3. 逐笔核对
        // 4. 生成差异记录
        
        ReconciliationRecord record = new ReconciliationRecord();
        record.setReconDate(date);
        record.setChannelCode(channelCode);
        record.setTotalCount(100);
        record.setTotalAmount(new BigDecimal("10000.00"));
        record.setMatchCount(98);
        record.setMatchAmount(new BigDecimal("9800.00"));
        record.setDiffCount(2);
        record.setDiffAmount(new BigDecimal("200.00"));
        record.setStatus(1);
        
        log.info("对账结果: channel={}, total={}, match={}, diff={}", 
            channelCode, record.getTotalCount(), record.getMatchCount(), record.getDiffCount());
    }
}
