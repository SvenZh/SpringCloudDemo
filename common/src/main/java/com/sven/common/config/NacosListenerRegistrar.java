package com.sven.common.config;

import java.io.StringReader;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import com.alibaba.cloud.nacos.NacosConfigManager;
import com.alibaba.nacos.api.config.ConfigService;
import com.alibaba.nacos.api.config.listener.AbstractListener;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sven.common.utils.TextUtil;
import com.sven.common.utils.TextUtil.TranslationItem;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class NacosListenerRegistrar implements ApplicationRunner {
    private final NacosConfigManager nacosConfigManager;
    private final ObjectMapper mapper;
    
    @Value("${spring.profiles.active}")
    private String group;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        ConfigService configService = nacosConfigManager.getConfigService();
        // 启动时获取配置
        String initialContent = configService.getConfig("localization.properties", group, 5000);
        if (initialContent != null) {
            refreshCache(initialContent);
        }

        // 注册监听器
        configService.addListener("localization.properties", group, new AbstractListener() {
            @Override
            public void receiveConfigInfo(String configInfo) {
                try {
                    refreshCache(configInfo);
                } catch (Exception ex) {
                    log.error("获取localization.properties配置失败", ex);
                }
            }
        });
    }

    public void refreshCache(String configContent) throws Exception {
        Properties props = new Properties();
        Map<String, TranslationItem> localization = new ConcurrentHashMap<>();
        props.load(new StringReader(configContent));
        for (String key : props.stringPropertyNames()) {
            localization.put(key, mapper.readValue(props.getProperty(key), TranslationItem.class));
        }

        TextUtil.setLocalization(localization);
    }

}
