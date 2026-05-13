package com.pay.settlement.service;

import com.pay.common.utils.IdGenerator;
import com.pay.settlement.domain.SettlementRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Service
public class SettlementService {
    private static final Logger log = LoggerFactory.getLogger(SettlementService.class);
    
    @Scheduled(cron = "0 0 10 * * ?")
    public void dailySettlement() {
        String yesterday = LocalDate.now().minusDays(1).format(DateTimeFormatter.ISO_DATE);
        log.info("开始结算: date={}", yesterday);
        
        // 1. 查询已对账成功的交易
        // 2. 按商户汇总
        // 3. 计算手续费
        // 4. 生成结算单
        
        log.info("结算完成: date={}", yesterday);
    }
    
    public SettlementRecord createSettlement(String merchantNo, String settlementDate, BigDecimal totalAmount) {
        String settlementNo = IdGenerator.generatePaymentNo().replace("PAY", "SET");
        
        BigDecimal feeRate = new BigDecimal("0.006");
        BigDecimal feeAmount = totalAmount.multiply(feeRate).setScale(2, BigDecimal.ROUND_HALF_UP);
        BigDecimal settlementAmount = totalAmount.subtract(feeAmount);
        
        SettlementRecord record = new SettlementRecord();
        record.setSettlementNo(settlementNo);
        record.setMerchantNo(merchantNo);
        record.setSettlementDate(settlementDate);
        record.setTotalAmount(totalAmount);
        record.setFeeAmount(feeAmount);
        record.setSettlementAmount(settlementAmount);
        record.setStatus(0);
        
        log.info("结算单生成: settlementNo={}, merchantNo={}, amount={}, fee={}, settlement={}",
            settlementNo, merchantNo, totalAmount, feeAmount, settlementAmount);
        
        return record;
    }
}
