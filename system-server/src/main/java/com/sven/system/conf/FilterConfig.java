package com.sven.system.conf;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.sven.common.filter.MdcFilter;

@Configuration
public class FilterConfig {

    @Bean
    public FilterRegistrationBean<MdcFilter> demoFilter() {
        FilterRegistrationBean<MdcFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(new MdcFilter());
        registration.setName("mdcFilter");
        registration.addUrlPatterns("/*");
        
        return registration;
    }
}
