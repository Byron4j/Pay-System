package com.pay.common.aspect;

import com.pay.common.exception.PayException;
import com.pay.common.security.SecurityUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Aspect
@Component
public class SecurityAspect {
    private static final Logger log = LoggerFactory.getLogger(SecurityAspect.class);
    
    @Around("execution(* com.pay..controller.*.*(..))")
    public Object aroundController(ProceedingJoinPoint point) throws Throwable {
        Object[] args = point.getArgs();
        
        for (Object arg : args) {
            if (arg instanceof String) {
                String str = (String) arg;
                
                // SQL注入检测
                if (SecurityUtils.containsSqlInjection(str)) {
                    log.error("请求参数存在SQL注入风险: method={}, arg={}", 
                        point.getSignature().getName(), str);
                    throw new PayException("非法请求参数");
                }
                
                // XSS检测
                if (SecurityUtils.containsXss(str)) {
                    log.error("请求参数存在XSS攻击风险: method={}, arg={}", 
                        point.getSignature().getName(), str);
                    throw new PayException("非法请求参数");
                }
            }
        }
        
        return point.proceed();
    }
}
