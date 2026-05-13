package com.pay.common.security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.regex.Pattern;

public class SecurityUtils {
    private static final Logger log = LoggerFactory.getLogger(SecurityUtils.class);
    
    private static final Pattern SQL_INJECTION_PATTERN = Pattern.compile(
        ".*((\\bOR\\b|\\bAND\\b)\\s+['\"0-9].*=.*|\\b(SELECT|INSERT|UPDATE|DELETE|DROP|UNION|EXEC|EXECUTE)\\b.*" +
        "|--\\s|/\\*.*\\*/|;.*\\b(DROP|DELETE|TRUNCATE)\\b).*",
        Pattern.CASE_INSENSITIVE
    );
    
    private static final Pattern XSS_PATTERN = Pattern.compile(
        ".*(<\\s*script[^>]*>|<\\s*/\\s*script\\s*>|javascript\\s*:|onerror\\s*=|onload\\s*=|" +
        "<\\s*iframe|onmouseover\\s*=).*",
        Pattern.CASE_INSENSITIVE
    );
    
    public static boolean containsSqlInjection(String input) {
        if (input == null || input.length() < 3) return false;
        boolean result = SQL_INJECTION_PATTERN.matcher(input).matches();
        if (result) log.warn("检测到SQL注入风险 input[len={}]", input.length());
        return result;
    }
    
    public static boolean containsXss(String input) {
        if (input == null || input.length() < 3) return false;
        boolean result = XSS_PATTERN.matcher(input).matches();
        if (result) log.warn("检测到XSS攻击风险 input[len={}]", input.length());
        return result;
    }
    
    public static String cleanXss(String input) {
        if (input == null || input.isEmpty()) return input;
        return input
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&#x27;");
    }
    
    public static String maskPhone(String phone) {
        if (phone == null || phone.length() != 11) return phone;
        return phone.substring(0, 3) + "****" + phone.substring(7);
    }
    
    public static String maskIdCard(String idCard) {
        if (idCard == null || idCard.length() != 18) return idCard;
        return idCard.substring(0, 3) + "***********" + idCard.substring(14);
    }
    
    public static String maskBankCard(String bankCard) {
        if (bankCard == null || bankCard.length() < 8) return bankCard;
        return bankCard.substring(0, 6) + " **** **** " + bankCard.substring(bankCard.length() - 4);
    }
}
