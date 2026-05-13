package com.pay.admin.controller;

import com.pay.common.response.Result;
import com.pay.merchant.domain.Merchant;
import com.pay.merchant.service.MerchantService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/merchant")
public class AdminMerchantController {
    private static final Logger log = LoggerFactory.getLogger(AdminMerchantController.class);
    
    private final MerchantService merchantService;
    
    public AdminMerchantController(MerchantService merchantService) {
        this.merchantService = merchantService;
    }
    
    @GetMapping("/list")
    public Result<List<Merchant>> listMerchants(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) String merchantName,
            @RequestParam(required = false) Integer status) {
        log.info("查询商户列表: page={}, size={}, name={}, status={}", page, size, merchantName, status);
        // TODO: 实现分页查询
        return Result.success(java.util.Collections.emptyList());
    }
    
    @PostMapping("/{merchantNo}/status")
    public Result<Void> updateStatus(
            @PathVariable String merchantNo,
            @RequestParam Integer status) {
        log.info("更新商户状态: merchantNo={}, status={}", merchantNo, status);
        // TODO: 实现状态更新
        return Result.success();
    }
    
    @GetMapping("/{merchantNo}/detail")
    public Result<Merchant> getMerchantDetail(@PathVariable String merchantNo) {
        log.info("查询商户详情: merchantNo={}", merchantNo);
        Merchant merchant = merchantService.getMerchant(merchantNo);
        return Result.success(merchant);
    }
}
