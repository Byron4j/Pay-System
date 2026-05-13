package com.pay.admin;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = {"com.pay.admin", "com.pay.common", "com.pay.merchant", "com.pay.payment", "com.pay.recon", "com.pay.settlement", "com.pay.risk"})
@MapperScan({"com.pay.payment.mapper", "com.pay.merchant.mapper"})
public class AdminApplication {
    public static void main(String[] args) {
        SpringApplication.run(AdminApplication.class, args);
    }
}
