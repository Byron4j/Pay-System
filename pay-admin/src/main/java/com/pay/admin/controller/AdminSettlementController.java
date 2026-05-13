package com.pay.admin.controller;

import com.pay.common.response.Result;
import com.pay.settlement.domain.SettlementRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/settlement")
public class AdminSettlementController {
    private static final Logger log = LoggerFactory.getLogger(AdminSettlementController.class);
    
    @GetMapping("/list")
    public Result<List<SettlementRecord>> listSettlements(
            @RequestParam(required = false) String settlementDate,
            @RequestParam(required = false) String merchantNo,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        log.info("查询结算记录: date={}, merchant={}", settlementDate, merchantNo);
        return Result.success(java.util.Collections.emptyList());
    }
    
    @PostMapping("/{settlementNo}/confirm")
    public Result<Void> confirmSettlement(@PathVariable String settlementNo) {
        log.info("确认结算: settlementNo={}", settlementNo);
        return Result.success();
    }
}
