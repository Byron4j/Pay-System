package com.pay.order.service;

import com.pay.common.exception.PayException;
import com.pay.common.utils.IdGenerator;
import com.pay.order.domain.Order;
import com.pay.order.mapper.OrderMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class OrderService {
    
    private final OrderMapper orderMapper;
    
    public OrderService(OrderMapper orderMapper) {
        this.orderMapper = orderMapper;
    }
    
    @Transactional(rollbackFor = Exception.class)
    public Order createOrder(String merchantNo, String userId, BigDecimal amount, String subject) {
        String orderNo = IdGenerator.generateOrderNo();
        
        Order order = new Order();
        order.setOrderNo(orderNo);
        order.setMerchantNo(merchantNo);
        order.setUserId(userId);
        order.setAmount(amount);
        order.setCurrency("CNY");
        order.setStatus(0);
        order.setSubject(subject);
        order.setExpireTime(LocalDateTime.now().plusMinutes(30));
        order.setCreateTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        
        orderMapper.insert(order);
        return order;
    }
    
    public Order getOrder(String orderNo) {
        Order order = orderMapper.selectByOrderNo(orderNo);
        if (order == null) {
            throw new PayException("订单不存在");
        }
        return order;
    }
}
