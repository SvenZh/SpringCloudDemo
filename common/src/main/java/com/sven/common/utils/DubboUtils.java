package com.sven.common.utils;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

import org.apache.dubbo.config.ReferenceConfig;
import org.apache.dubbo.config.RegistryConfig;
import org.apache.dubbo.rpc.model.ApplicationModel;

/**
 * 手动构建一个dubbo代理做rpc调用
 */
public class DubboUtils {
    private static RegistryConfig registryConfig = new RegistryConfig();
    private static ApplicationModel application = ApplicationModel.defaultModel();

    private static final ConcurrentMap<String, ReferenceConfig<?>> cacheHolder = new ConcurrentHashMap<>();

    public static void init(RegistryConfig registry, ApplicationModel applicationModel) {
        registryConfig = registry;
        application = applicationModel;
    }

    @SuppressWarnings("unchecked")
    public static <T> T getDubboProxy(Class<T> clazz, String group, String version, Integer timeout, String filter) {
        String key = clazz.getName() + "-" + group + "-" + version + "-" + timeout;
        ReferenceConfig<?> referenceConfig = cacheHolder.get(key);
        if (referenceConfig == null) {
            referenceConfig = new ReferenceConfig<>();
            referenceConfig.setScopeModel(application.newModule());
            referenceConfig.setRegistry(registryConfig);
            referenceConfig.setInterface(clazz);
            referenceConfig.setGroup(group);
            referenceConfig.setVersion(version);
            referenceConfig.setTimeout(timeout);
            referenceConfig.setScope("remote");
            referenceConfig.setFilter(filter);
            cacheHolder.put(key, referenceConfig);
        }
        T t = null;
        try {
            t = (T) referenceConfig.get();
        } catch (Exception e) {
        }
        if (t == null) {
            cacheHolder.remove(key);
        }
        return t;
    }
}
