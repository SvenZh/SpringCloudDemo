package com.sven.system.conf;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.sven.common.filter.DemoFilter;

@Configuration
public class FilterConfig {

    @Bean
    public FilterRegistrationBean<DemoFilter> demoFilter() {
        FilterRegistrationBean<DemoFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(new DemoFilter());
        registration.setName("demoFilter");
        registration.addUrlPatterns("/*");
        registration.setOrder(1);
        
        return registration;
    }
}
