package com.pay.merchant.controller;

import com.pay.common.response.Result;
import com.pay.merchant.domain.Merchant;
import com.pay.merchant.service.MerchantService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/merchant")
public class MerchantController {
    
    private final MerchantService merchantService;
    
    public MerchantController(MerchantService merchantService) {
        this.merchantService = merchantService;
    }
    
    @PostMapping("/register")
    public Result<Merchant> register(
            @RequestParam String merchantName,
            @RequestParam String contactName,
            @RequestParam String contactPhone,
            @RequestParam String contactEmail) {
        Merchant merchant = merchantService.register(merchantName, contactName, contactPhone, contactEmail);
        return Result.success(merchant);
    }
    
    @GetMapping("/{merchantNo}")
    public Result<Merchant> getMerchant(@PathVariable String merchantNo) {
        Merchant merchant = merchantService.getMerchant(merchantNo);
        return Result.success(merchant);
    }
    
    @PostMapping("/validate")
    public Result<Boolean> validateApiKey(
            @RequestParam String merchantNo,
            @RequestParam String apiKey) {
        boolean valid = merchantService.validateApiKey(merchantNo, apiKey);
        return Result.success(valid);
    }
}
