package com.pay.payment.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.pay.payment.domain.PaymentOrder;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface PaymentMapper extends BaseMapper<PaymentOrder> {
    
    @Select("SELECT * FROM payment_order WHERE payment_no = #{paymentNo}")
    PaymentOrder selectByPaymentNo(@Param("paymentNo") String paymentNo);
}
