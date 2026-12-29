package com.sven.common.config;

import org.apache.dubbo.config.ApplicationConfig;
import org.apache.dubbo.config.RegistryConfig;
import org.apache.dubbo.rpc.model.ApplicationModel;
import org.apache.dubbo.rpc.model.FrameworkModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.sven.common.utils.DubboUtils;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class DubboConfigInitializer {

    private final RegistryConfig registryConfig;

    @Value("${spring.application.name}")
    private String applicationName;

    @PostConstruct
    public void init() {
        FrameworkModel frameworkModel = new FrameworkModel();
        ApplicationModel applicationModel = frameworkModel.newApplication();
        applicationModel.getApplicationConfigManager().setApplication(new ApplicationConfig(applicationName));
        applicationModel.getApplicationConfigManager().addRegistry(registryConfig);

        DubboUtils.init(registryConfig, applicationModel);
    }
}
