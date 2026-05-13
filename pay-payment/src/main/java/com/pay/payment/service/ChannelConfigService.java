package com.pay.payment.service;

import com.pay.common.security.CryptoUtils;
import com.pay.payment.domain.ChannelConfig;
import com.pay.payment.mapper.ChannelConfigMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class ChannelConfigService {
    private static final Logger log = LoggerFactory.getLogger(ChannelConfigService.class);
    
    private final ChannelConfigMapper channelConfigMapper;
    
    public ChannelConfigService(ChannelConfigMapper channelConfigMapper) {
        this.channelConfigMapper = channelConfigMapper;
    }
    
    public ChannelConfig getChannelConfig(String channelCode) {
        ChannelConfig config = channelConfigMapper.selectByChannelCode(channelCode);
        if (config == null) {
            log.warn("渠道配置不存在: channelCode={}", channelCode);
            return null;
        }
        decryptSensitiveFields(config);
        return config;
    }
    
    public void saveChannelConfig(ChannelConfig config) {
        encryptSensitiveFields(config);
        if (config.getId() == null) {
            channelConfigMapper.insert(config);
        } else {
            channelConfigMapper.updateById(config);
        }
    }
    
    private void encryptSensitiveFields(ChannelConfig config) {
        if (config.getPrivateKey() != null) {
            config.setPrivateKey(CryptoUtils.encrypt(config.getPrivateKey()));
        }
        if (config.getPublicKey() != null) {
            config.setPublicKey(CryptoUtils.encrypt(config.getPublicKey()));
        }
        if (config.getApiV3Key() != null) {
            config.setApiV3Key(CryptoUtils.encrypt(config.getApiV3Key()));
        }
    }
    
    private void decryptSensitiveFields(ChannelConfig config) {
        if (config.getPrivateKey() != null) {
            config.setPrivateKey(CryptoUtils.decrypt(config.getPrivateKey()));
        }
        if (config.getPublicKey() != null) {
            config.setPublicKey(CryptoUtils.decrypt(config.getPublicKey()));
        }
        if (config.getApiV3Key() != null) {
            config.setApiV3Key(CryptoUtils.decrypt(config.getApiV3Key()));
        }
    }
}
