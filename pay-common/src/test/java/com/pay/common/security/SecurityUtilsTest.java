package com.pay.common.security;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SecurityUtilsTest {
    
    @Test
    void testSqlInjectionDetection() {
        assertTrue(SecurityUtils.containsSqlInjection("' OR '1'='1"));
        assertTrue(SecurityUtils.containsSqlInjection("1; DROP TABLE users"));
        assertTrue(SecurityUtils.containsSqlInjection("1 UNION SELECT * FROM users"));
        assertFalse(SecurityUtils.containsSqlInjection("normal input"));
        assertFalse(SecurityUtils.containsSqlInjection("12345"));
    }
    
    @Test
    void testXssDetection() {
        assertTrue(SecurityUtils.containsXss("<script>alert('xss')</script>"));
        assertTrue(SecurityUtils.containsXss("javascript:alert('xss')"));
        assertFalse(SecurityUtils.containsXss("normal text"));
    }
    
    @Test
    void testPhoneMasking() {
        assertEquals("138****8888", SecurityUtils.maskPhone("13812348888"));
        assertNull(SecurityUtils.maskPhone(null));
    }
    
    @Test
    void testIdCardMasking() {
        assertEquals("110***********1234", SecurityUtils.maskIdCard("110101199001011234"));
        assertNull(SecurityUtils.maskIdCard(null));
    }
    
    @Test
    void testBankCardMasking() {
        assertEquals("622202 **** **** 8888", SecurityUtils.maskBankCard("622202123456788888"));
        assertNull(SecurityUtils.maskBankCard(null));
    }
}
