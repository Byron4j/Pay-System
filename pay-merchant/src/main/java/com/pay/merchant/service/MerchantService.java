package com.pay.merchant.service;

import com.pay.common.exception.PayException;
import com.pay.common.security.ApiKeyUtil;
import com.pay.common.utils.IdGenerator;
import com.pay.merchant.domain.Merchant;
import com.pay.merchant.mapper.MerchantMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class MerchantService {
    private static final Logger log = LoggerFactory.getLogger(MerchantService.class);
    
    private final MerchantMapper merchantMapper;
    
    public MerchantService(MerchantMapper merchantMapper) {
        this.merchantMapper = merchantMapper;
    }
    
    @Transactional(rollbackFor = Exception.class)
    public Merchant register(String merchantName, String contactName, String contactPhone, String contactEmail) {
        String merchantNo = IdGenerator.generateMerchantNo();
        String rawApiKey = ApiKeyUtil.generateRawApiKey();
        String hashedKey = ApiKeyUtil.hashApiKey(rawApiKey);
        
        Merchant merchant = new Merchant();
        merchant.setMerchantNo(merchantNo);
        merchant.setMerchantName(merchantName);
        merchant.setContactName(contactName);
        merchant.setContactPhone(contactPhone);
        merchant.setContactEmail(contactEmail);
        merchant.setStatus(1);
        merchant.setBalance(new BigDecimal("0.00"));
        merchant.setApiKey(hashedKey);
        merchant.setCreateTime(LocalDateTime.now());
        merchant.setUpdateTime(LocalDateTime.now());
        
        merchantMapper.insert(merchant);
        log.info("商户注册成功: merchantNo={}, name={}", merchantNo, merchantName);
        
        merchant.setApiKey(rawApiKey);
        return merchant;
    }
    
    public Merchant getMerchant(String merchantNo) {
        Merchant merchant = merchantMapper.selectByMerchantNo(merchantNo);
        if (merchant == null) {
            throw new PayException("商户不存在");
        }
        merchant.setApiKey(null);
        return merchant;
    }
    
    public boolean validateApiKey(String merchantNo, String rawApiKey) {
        Merchant merchant = merchantMapper.selectByMerchantNo(merchantNo);
        if (merchant == null) {
            return false;
        }
        return ApiKeyUtil.verifyApiKey(rawApiKey, merchant.getApiKey());
    }

    public Merchant getMerchantByApiKey(String rawApiKey) {
        java.util.List<Merchant> merchants = merchantMapper.selectList(null);
        for (Merchant m : merchants) {
            if (ApiKeyUtil.verifyApiKey(rawApiKey, m.getApiKey())) {
                m.setApiKey(null);
                return m;
            }
        }
        return null;
    }
}
