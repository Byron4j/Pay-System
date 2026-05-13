package com.pay.admin.controller;

import com.pay.common.response.Result;
import com.pay.recon.domain.ReconciliationRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/recon")
public class AdminReconController {
    private static final Logger log = LoggerFactory.getLogger(AdminReconController.class);
    
    @GetMapping("/list")
    public Result<List<ReconciliationRecord>> listReconRecords(
            @RequestParam(required = false) String reconDate,
            @RequestParam(required = false) String channelCode,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        log.info("查询对账记录: date={}, channel={}, page={}, size={}", reconDate, channelCode, page, size);
        return Result.success(java.util.Collections.emptyList());
    }
    
    @PostMapping("/{id}/retry")
    public Result<Void> retryRecon(@PathVariable Long id) {
        log.info("重新对账: id={}", id);
        return Result.success();
    }
}
