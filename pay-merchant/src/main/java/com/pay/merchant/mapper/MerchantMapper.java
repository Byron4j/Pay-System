package com.pay.merchant.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.pay.merchant.domain.Merchant;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface MerchantMapper extends BaseMapper<Merchant> {
    
    @Select("SELECT * FROM merchant WHERE merchant_no = #{merchantNo}")
    Merchant selectByMerchantNo(@Param("merchantNo") String merchantNo);
}
