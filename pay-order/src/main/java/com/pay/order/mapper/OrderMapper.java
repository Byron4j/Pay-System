package com.pay.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.pay.order.domain.Order;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface OrderMapper extends BaseMapper<Order> {
    
    @Select("SELECT * FROM biz_order WHERE order_no = #{orderNo}")
    Order selectByOrderNo(@Param("orderNo") String orderNo);
}
