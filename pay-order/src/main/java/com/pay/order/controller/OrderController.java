package com.pay.order.controller;

import com.pay.common.response.Result;
import com.pay.order.domain.Order;
import com.pay.order.service.OrderService;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/order")
public class OrderController {
    
    private final OrderService orderService;
    
    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }
    
    @PostMapping("/create")
    public Result<Order> createOrder(
            @RequestParam String merchantNo,
            @RequestParam String userId,
            @RequestParam BigDecimal amount,
            @RequestParam String subject) {
        Order order = orderService.createOrder(merchantNo, userId, amount, subject);
        return Result.success(order);
    }
    
    @GetMapping("/{orderNo}")
    public Result<Order> getOrder(@PathVariable String orderNo) {
        Order order = orderService.getOrder(orderNo);
        return Result.success(order);
    }
}
