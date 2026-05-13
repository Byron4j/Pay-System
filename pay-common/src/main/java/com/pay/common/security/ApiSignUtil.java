package com.pay.common.security;

import com.pay.common.exception.PayException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;

import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

public final class ApiSignUtil {
    private static final Logger log = LoggerFactory.getLogger(ApiSignUtil.class);
    private static final String SIGN_HEADER = "X-Pay-Sign";
    private static final String TIMESTAMP_HEADER = "X-Pay-Timestamp";
    private static final String NONCE_HEADER = "X-Pay-Nonce";
    private static final String API_KEY_HEADER = "X-Pay-ApiKey";
    private static final long TIMESTAMP_WINDOW_MS = 5 * 60 * 1000;

    private ApiSignUtil() {}

    public static String generateSign(String body, String apiKey, long timestamp, String nonce) {
        String plain = body + apiKey + timestamp + nonce;
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(plain.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 not available", e);
        }
    }

    public static void verifySign(String body, String apiKey, HttpServletRequest request) {
        String clientSign = request.getHeader(SIGN_HEADER);
        String timestampStr = request.getHeader(TIMESTAMP_HEADER);
        String nonce = request.getHeader(NONCE_HEADER);

        if (clientSign == null || timestampStr == null || nonce == null) {
            throw new PayException(401, "缺少签名参数 X-Pay-Sign / X-Pay-Timestamp / X-Pay-Nonce");
        }

        long timestamp;
        try {
            timestamp = Long.parseLong(timestampStr);
        } catch (NumberFormatException e) {
            throw new PayException(401, "时间戳格式错误");
        }

        if (Math.abs(System.currentTimeMillis() - timestamp) > TIMESTAMP_WINDOW_MS) {
            throw new PayException(401, "请求已过期（5分钟有效期）");
        }

        String expectedSign = generateSign(body != null ? body : "", apiKey, timestamp, nonce);
        if (!MessageDigest.isEqual(expectedSign.getBytes(java.nio.charset.StandardCharsets.UTF_8),
                                    clientSign.getBytes(java.nio.charset.StandardCharsets.UTF_8))) {
            throw new PayException(401, "签名验证失败");
        }
    }

    public static String extractApiKey(HttpServletRequest request) {
        String apiKey = request.getHeader(API_KEY_HEADER);
        if (apiKey == null || apiKey.isEmpty()) {
            throw new PayException(401, "缺少API密钥 X-Pay-ApiKey");
        }
        return apiKey;
    }

    public static String extractTraceId(HttpServletRequest request) {
        String traceId = request.getHeader("X-Trace-Id");
        if (traceId == null || traceId.isEmpty()) {
            traceId = java.util.UUID.randomUUID().toString().replace("-", "");
        }
        return traceId;
    }

    public static void setTraceId(String traceId) {
        MDC.put("traceId", traceId);
    }

    public static void clearTraceId() {
        MDC.remove("traceId");
    }

    public static boolean isPublicEndpoint(HttpServletRequest request) {
        String path = request.getRequestURI();
        return path.startsWith("/api/callback/") 
            || path.startsWith("/actuator/")
            || path.startsWith("/admin/");
    }
}
