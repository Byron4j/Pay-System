package com.pay.payment.controller;

import com.pay.common.response.Result;
import com.pay.payment.domain.PaymentOrder;
import com.pay.payment.service.PaymentService;
import jakarta.validation.constraints.*;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/v1/payment")
@Validated
public class PaymentController {
    
    private final PaymentService paymentService;
    
    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }
    
    @PostMapping("/create")
    public Result<PaymentOrder> createPayment(
            @RequestHeader(value = "X-Pay-MerchantNo", required = false) String headerMerchantNo,
            @RequestParam @NotBlank String merchantNo,
            @RequestParam @NotBlank String orderNo,
            @RequestParam @NotNull @DecimalMin("0.01") @DecimalMax("50000.00") BigDecimal amount,
            @RequestParam @NotBlank String channelCode,
            @RequestParam @NotBlank @Size(max = 200) String subject,
            @RequestParam @NotBlank String notifyUrl,
            @RequestHeader(value = "X-Idempotency-Key", required = false) String idempotencyKey,
            @RequestHeader(value = "X-Forwarded-For", required = false) String clientIp) {
        String mchNo = headerMerchantNo != null ? headerMerchantNo : merchantNo;
        PaymentOrder payment = paymentService.createPayment(
            mchNo, orderNo, amount, channelCode, subject, notifyUrl, idempotencyKey, clientIp);
        return Result.success(payment);
    }
    
    @PostMapping("/pay/{paymentNo}")
    public Result<Void> pay(@PathVariable @NotBlank String paymentNo) {
        paymentService.processPayment(paymentNo);
        return Result.success();
    }
    
    @GetMapping("/query/{paymentNo}")
    public Result<PaymentOrder> query(@PathVariable @NotBlank String paymentNo) {
        PaymentOrder payment = paymentService.queryPayment(paymentNo);
        return Result.success(payment);
    }
}
