package com.pay.order.service;

import com.pay.common.exception.PayException;
import com.pay.order.domain.Order;
import com.pay.order.mapper.OrderMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderMapper orderMapper;

    @InjectMocks
    private OrderService orderService;

    @Test
    void testCreateOrder() {
        Order order = orderService.createOrder(
            "MCH123", "USER456", new BigDecimal("99.99"), "测试订单"
        );

        assertNotNull(order);
        assertNotNull(order.getOrderNo());
        assertTrue(order.getOrderNo().startsWith("ORD"));
        assertEquals("MCH123", order.getMerchantNo());
        assertEquals(0, order.getStatus());
        assertNotNull(order.getExpireTime());

        verify(orderMapper).insert(any(Order.class));
    }

    @Test
    void testGetOrderSuccess() {
        Order dbOrder = new Order();
        dbOrder.setOrderNo("ORD123");
        dbOrder.setStatus(0);
        when(orderMapper.selectByOrderNo("ORD123")).thenReturn(dbOrder);

        Order order = orderService.getOrder("ORD123");

        assertNotNull(order);
        assertEquals("ORD123", order.getOrderNo());
    }

    @Test
    void testGetOrderNotFound() {
        when(orderMapper.selectByOrderNo("ORD999")).thenReturn(null);

        assertThrows(PayException.class, () -> orderService.getOrder("ORD999"));
    }
}
