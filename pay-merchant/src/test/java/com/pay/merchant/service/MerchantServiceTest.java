package com.pay.merchant.service;

import com.pay.common.exception.PayException;
import com.pay.merchant.domain.Merchant;
import com.pay.merchant.mapper.MerchantMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MerchantServiceTest {

    @Mock
    private MerchantMapper merchantMapper;

    @InjectMocks
    private MerchantService merchantService;

    @Test
    void testRegister() {
        Merchant merchant = merchantService.register(
            "测试商户", "张三", "13800138000", "test@example.com"
        );

        assertNotNull(merchant);
        assertNotNull(merchant.getMerchantNo());
        assertTrue(merchant.getMerchantNo().startsWith("MCH"));
        assertNotNull(merchant.getApiKey());
        assertEquals(1, merchant.getStatus());

        verify(merchantMapper).insert(any(Merchant.class));
    }

    @Test
    void testValidateApiKeySuccess() {
        String rawKey = "test-api-key-raw";
        String hashedKey = new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder().encode(rawKey);
        
        Merchant merchant = new Merchant();
        merchant.setMerchantNo("MCH123");
        merchant.setApiKey(hashedKey);
        when(merchantMapper.selectByMerchantNo("MCH123")).thenReturn(merchant);

        boolean valid = merchantService.validateApiKey("MCH123", rawKey);
        assertTrue(valid);
    }

    @Test
    void testValidateApiKeyFail() {
        String hashedKey = new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder().encode("correct");
        
        Merchant merchant = new Merchant();
        merchant.setMerchantNo("MCH123");
        merchant.setApiKey(hashedKey);
        when(merchantMapper.selectByMerchantNo("MCH123")).thenReturn(merchant);

        boolean valid = merchantService.validateApiKey("MCH123", "wrong_key");
        assertFalse(valid);
    }

    @Test
    void testGetMerchantNotFound() {
        when(merchantMapper.selectByMerchantNo("MCH999")).thenReturn(null);
        assertThrows(PayException.class, () -> merchantService.getMerchant("MCH999"));
    }
}
