package com.pay.payment.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.pay.payment.domain.ChannelConfig;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface ChannelConfigMapper extends BaseMapper<ChannelConfig> {
    
    @Select("SELECT * FROM channel_config WHERE channel_code = #{channelCode} AND status = 1 LIMIT 1")
    ChannelConfig selectByChannelCode(@Param("channelCode") String channelCode);
}
